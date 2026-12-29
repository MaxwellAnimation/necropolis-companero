package com.necropolis.tren;

import com.necropolis.companero.Config;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un tren completo de tres vagones: sólido, con puertas automáticas y asientos. */
public class Vagon extends Entity {
    private static final EntityDataAccessor<Float> AVANCE = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> VEL = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ORIGEN = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PUERTAS = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> INTERIOR = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PUNTA = SynchedEntityData.defineId(Vagon.class, EntityDataSerializers.BOOLEAN);
    static final double[] UNION = {-4.8, 4.6};
    private static final double TRAMO = 384, VMAX = 0.9, ACELERA = 0.015;
    private static final double[] PUERTA = {-9.5, 0, 9.5};
    private static final double[] ASIENTOS = {-12.5, -6.7, -3.0, 2.8, 6.7, 12.5};

    /** Trenes cargados, para que las colisiones los encuentren rápido. */
    public static final List<Vagon> ACTIVOS = new java.util.concurrent.CopyOnWriteArrayList<>();

    private final List<Asiento> asientos = new ArrayList<>();
    private int espera, sentido = 1, atascado;
    private double recorrido, vel;
    private boolean activado = true, iniciado, antiguo;
    /** -1 = automático; 0 a 3 = velocidad elegida por el maquinista. */
    int manual = -1;
    boolean fantasma;
    /** Distancia mínima entre los centros de dos trenes de la misma línea. */
    private static final double SEPARACION = 44;

    public Vagon(net.minecraft.world.entity.EntityType<? extends Vagon> tipo, Level mundo) {
        super(tipo, mundo);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        datos.define(AVANCE, 0f);
        datos.define(VEL, 0f);
        datos.define(ORIGEN, Integer.MIN_VALUE);
        datos.define(PUERTAS, false);
        datos.define(INTERIOR, 0);
        datos.define(PUNTA, false);
    }

    /** Los trenes los pone el despachador: no se guardan, así nunca quedan trenes fantasma. */
    @Override public boolean shouldBeSaved() { return false; }

    int sentido() { return sentido; }
    int atascado() { return atascado; }

    void preparar(double recorrido, double vel) {
        this.recorrido = recorrido;
        this.vel = vel;
    }

    void retirar() {
        for (Entity pieza : List.copyOf(getPassengers())) pieza.discard();
        for (Asiento asiento : List.copyOf(asientos)) asiento.discard();
        discard();
        ACTIVOS.removeIf(v -> v == this);
    }

    @Override protected InterpolationHandler createInterpolationHandler() { return Fijo.UNICO; }
    @Override public boolean hurtServer(ServerLevel mundo, DamageSource fuente, float dano) { return false; }
    @Override public boolean isPickable() { return false; }
    @Override protected boolean canAddPassenger(Entity otro) { return !(otro instanceof LivingEntity); }

    @Override
    protected void positionRider(Entity pasajero, Entity.MoveFunction mover) {
        mover.accept(pasajero, getX(), getY(), getZ());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        // Los trenes ya no se guardan: si trae posición guardada es de una versión anterior y se retira.
        // (El comando summon también pasa por aquí, pero sin "origen".)
        antiguo = entrada.getInt("origen").isPresent();
        sentido = entrada.getIntOr("sentido", 1);
        espera = entrada.getIntOr("espera", 0);
        recorrido = entrada.getDoubleOr("recorrido", 0);
        vel = entrada.getDoubleOr("vel", 0);
        entityData.set(INTERIOR, entrada.getIntOr("interior", 0));
        entityData.set(ORIGEN, entrada.getIntOr("origen", Integer.MIN_VALUE));
        entityData.set(AVANCE, (float) entrada.getDoubleOr("avance", 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput salida) {
        salida.putInt("sentido", sentido);
        salida.putInt("espera", espera);
        salida.putDouble("recorrido", recorrido);
        salida.putDouble("vel", vel);
        salida.putInt("interior", entityData.get(INTERIOR));
        salida.putInt("origen", entityData.get(ORIGEN));
        salida.putDouble("avance", entityData.get(AVANCE));
    }

    @Override
    public void tick() {
        super.tick();
        if (antiguo && !level().isClientSide()) {
            retirar();
            return;
        }
        if (ACTIVOS.stream().noneMatch(v -> v == this)) ACTIVOS.add(this);
        double antes = getX();
        if (level() instanceof ServerLevel mundo) conducir(mundo);
        else seguir();
        double paso = getX() - antes;
        llevar(antes, paso);
        for (Entity pasajero : getPassengers()) pasajero.setPos(getX(), getY(), getZ());
        asientos.removeIf(a -> a.isRemoved());
        for (Asiento asiento : asientos) asiento.colocar(this);
    }

    private void conducir(ServerLevel mundo) {
        if (entityData.get(ORIGEN) == Integer.MIN_VALUE) entityData.set(ORIGEN, (int) Math.floor(getX()));
        if (!iniciado) {
            iniciado = true;
            entityData.set(PUNTA, sentido == 1);
            for (int i = 0; i < UNION.length; i++) moverInterior(mundo, i);
            boolean abiertas = vel == 0;
            entityData.set(PUERTAS, abiertas);
            moverPuertas(mundo, abiertas);
        }
        if (tickCount % 40 == 1) {
            activado = Config.leer().trenes;
            crearAsientos(mundo);
        }
        for (int d = 17; d <= 22; d++) {
            for (int lado = -1; lado <= 1; lado += 2) {
                com.necropolis.mundo.Vias.asegurarRiel(mundo, (int) Math.floor(getX()) + d * sentido,
                        (int) Math.floor(getY()), (int) Math.floor(getZ()) + lado);
            }
        }
        BlockPos frente = BlockPos.containing(getX() + 20 * sentido, getY(), getZ() - 1);
        // Nunca avanza si delante no hay riel.
        boolean libre = mundo.hasChunkAt(frente) && mundo.getBlockState(frente).is(net.minecraft.tags.BlockTags.RAILS)
                && mundo.hasChunkAt(BlockPos.containing(getX() - 20 * sentido, getY(), getZ()));
        atascado = libre ? 0 : atascado + 1;
        double paso = 0;
        double margen = huecoDelante() - SEPARACION;
        if (manual >= 0) {
            double quiere = libre && margen > 0 ? manual * 0.3 : 0;
            vel = vel < quiere ? Math.min(quiere, vel + ACELERA) : Math.max(quiere, vel - ACELERA * 3);
            paso = libre ? Math.max(0, Math.min(vel, margen)) : 0;
            recorrido = (recorrido + paso) % TRAMO;
            boolean abiertas = paso == 0;
            if (abiertas != entityData.get(PUERTAS)) puertas(mundo, abiertas);
        } else if (fantasma && libre && activado) {
            // El metro fantasma no para en ninguna estación.
            if (entityData.get(PUERTAS)) puertas(mundo, false);
            vel = Math.min(vel + ACELERA, VMAX);
            paso = Math.max(0, Math.min(vel, margen));
            embrujar(mundo);
        } else if (vel == 0 && espera < 160) {
            if (espera == 1) Trenes.comando(mundo, "execute as " + getStringUUID() + " at @s run function necropolis:tren/parada");
            espera++;
            if (espera == 140) puertas(mundo, false);
        } else if (activado && libre && margen <= 0) {
            // Hay otro tren delante: espera detrás sin contarlo como parada de estación.
            vel = 0.001;
        } else if (activado && libre) {
            double falta = TRAMO - recorrido;
            vel = Math.min(Math.min(vel + ACELERA, VMAX), Math.sqrt(2 * ACELERA * Math.min(falta, margen)) + 0.02);
            paso = Math.min(vel, Math.min(falta, margen));
            recorrido += paso;
            if (recorrido >= TRAMO - 0.001) {
                recorrido = 0;
                vel = 0;
                espera = 0;
                puertas(mundo, true);
            }
        }
        float avance = entityData.get(AVANCE) + (float) (paso * sentido);
        entityData.set(AVANCE, avance);
        entityData.set(VEL, (float) (paso * sentido));
        // La altura es siempre la de su vía: calle o subterráneo.
        setPos(entityData.get(ORIGEN) + avance, getY() > 45 ? 64 : 25, getZ());
        if (Math.abs(paso) > 0.08) atropellar(mundo);
    }

    private void embrujar(ServerLevel mundo) {
        if (tickCount % 10 != 0) return;
        for (int dx = -12; dx <= 12; dx += 8) {
            mundo.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, getX() + dx, getY() + 2.5, getZ(), 4, 1.5, 0.6, 1.2, 0.02);
        }
        if (tickCount % 80 == 0 || espera != -1) {
            espera = -1;
            Trenes.comando(mundo, "execute as " + getStringUUID() + " on passengers run data merge entity @s {Glowing:1b}");
            Trenes.comando(mundo, "execute at " + getStringUUID() + " run playsound minecraft:ambient.soul_sand_valley.mood ambient @a[distance=..40] ~ ~ ~ 3 0.6");
            Trenes.comando(mundo, "execute at " + getStringUUID() + " run effect give @a[distance=..20] minecraft:darkness 5 0 true");
        }
    }

    /** Distancia al tren de la misma línea que va delante. */
    private double huecoDelante() {
        double hueco = 1000;
        for (Vagon otro : ACTIVOS) {
            if (otro == this || otro.isRemoved() || otro.level() != level()) continue;
            if (Math.abs(otro.getZ() - getZ()) > 1 || Math.abs(otro.getY() - getY()) > 1) continue;
            double d = (otro.getX() - getX()) * sentido;
            if (d > 0 && d < hueco || d == 0 && otro.getId() < getId()) hueco = Math.max(d, 0);
        }
        return hueco;
    }

    private void seguir() {
        int origen = entityData.get(ORIGEN);
        if (origen == Integer.MIN_VALUE) return;
        double meta = origen + entityData.get(AVANCE);
        double x = getX() + entityData.get(VEL);
        double error = meta - x;
        if (Math.abs(error) > 8) x = meta;
        else if (Math.abs(error) > 0.05) x += error * 0.08;
        if (Math.abs(meta - x) < 0.01 && entityData.get(VEL) == 0f) x = meta;
        setPos(x, getY(), getZ());
    }

    void registrar(Asiento asiento) {
        if (asientos.stream().noneMatch(a -> a == asiento)) asientos.add(asiento);
    }

    /** Red de seguridad: quien va dentro no se hunde en el piso ni sale por una pared. */
    private void contener(Entity otro) {
        double x = otro.getX() - getX(), y = otro.getY() - getY(), z = otro.getZ() - getZ();
        if (Math.abs(x) > 14 || Math.abs(z) > 1.5 || y < -0.3 || y > 3.6) return;
        double ny = Math.max(y, 1.0), nz = z;
        boolean enPuerta = false;
        if (entityData.get(PUERTAS)) for (double p : PUERTA) enPuerta |= Math.abs(x - p) < 0.85;
        if (!enPuerta) nz = Math.max(-1.05, Math.min(1.05, z));
        double nx = Math.max(-13.5, Math.min(13.5, x));
        if (ny == y && nz == z && nx == x) return;
        otro.setPos(getX() + nx, getY() + ny, getZ() + nz);
        if (ny != y) {
            otro.setDeltaMovement(otro.getDeltaMovement().multiply(1, 0, 1));
            otro.setOnGround(true);
            otro.resetFallDistance();
        }
    }

    /** Lleva sin tirones a quien va de pie dentro (cada jugador se mueve en su propio juego). */
    private void llevar(double antes, double paso) {
        AABB dentro = new AABB(antes - 14, getY() - 0.3, getZ() - 1.4, antes + 14, getY() + 3.6, getZ() + 1.4);
        for (Entity otro : level().getEntities(this, dentro)) {
            // Solo se lleva a seres vivos y objetos tirados: nunca a otro tren ni a sus piezas.
            if (!(otro instanceof LivingEntity || otro instanceof net.minecraft.world.entity.item.ItemEntity)) continue;
            if (otro.isPassenger()) continue;
            boolean mio = otro instanceof Player jugador ? level().isClientSide() && jugador.isLocalPlayer() : !level().isClientSide();
            if (!mio) continue;
            if (paso != 0) otro.setPos(otro.getX() + paso, otro.getY(), otro.getZ());
            contener(otro);
        }
    }

    private void atropellar(ServerLevel mundo) {
        double frente = getX() + (entityData.get(PUNTA) ? 17.6 : 14) * sentido;
        AABB zona = new AABB(Math.min(frente, frente + 2.5 * sentido), getY() + 0.1, getZ() - 1.6,
                Math.max(frente, frente + 2.5 * sentido), getY() + 3.5, getZ() + 1.6);
        for (LivingEntity victima : mundo.getEntitiesOfClass(LivingEntity.class, zona)) {
            if (victima.isPassenger()) continue;
            victima.hurtServer(mundo, mundo.damageSources().generic(), 12f);
            victima.push(sentido * 1.2, 0.4, victima.getZ() >= getZ() ? 0.7 : -0.7);
            victima.needsSync = true;
        }
    }

    /** Puerta entre dos vagones: se desliza hacia el lado. */
    void alternarInterior(int cual) {
        if (!(level() instanceof ServerLevel mundo)) return;
        entityData.set(INTERIOR, entityData.get(INTERIOR) ^ (1 << cual));
        moverInterior(mundo, cual);
        mundo.playSound(null, getX() + UNION[cual], getY() + 2, getZ(), net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN,
                net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1f);
    }

    private void moverInterior(ServerLevel mundo, int cual) {
        String estado = (entityData.get(INTERIOR) & (1 << cual)) != 0 ? "abrir" : "cerrar";
        Trenes.comando(mundo, "execute as " + getStringUUID() + " run function necropolis:tren/interior_" + estado + cual);
    }

    private void puertas(ServerLevel mundo, boolean abiertas) {
        entityData.set(PUERTAS, abiertas);
        moverPuertas(mundo, abiertas);
    }

    private void moverPuertas(ServerLevel mundo, boolean abiertas) {
        Trenes.comando(mundo, "execute as " + getStringUUID() + " run function necropolis:tren/puertas_" + (abiertas ? "abrir" : "cerrar"));
    }

    private void crearAsientos(ServerLevel mundo) {
        AABB zona = new AABB(position(), position()).inflate(18, 4, 4);
        if (mundo.getEntitiesOfClass(Asiento.class, zona).stream().anyMatch(a -> a.tren() == getId())) return;
        for (int i = 0; i < UNION.length; i++) {
            Asiento puerta = Trenes.ASIENTO.create(mundo, EntitySpawnReason.TRIGGERED);
            if (puerta == null) continue;
            puerta.ponerPuerta(getId(), i, (float) (UNION[i] + 0.1));
            puerta.colocar(this);
            mundo.addFreshEntity(puerta);
        }
        for (double x : ASIENTOS) {
            for (double z : new double[]{-0.95, 0.95}) {
                Asiento asiento = Trenes.ASIENTO.create(mundo, EntitySpawnReason.TRIGGERED);
                if (asiento == null) continue;
                asiento.poner(getId(), (float) x, (float) z);
                asiento.colocar(this);
                mundo.addFreshEntity(asiento);
            }
        }
    }

    /** Partes sólidas del tren, en coordenadas del mundo. */
    public void formas(AABB zona, List<VoxelShape> lista) {
        if (isRemoved() || !zona.intersects(new AABB(getX() - 19, getY() - 1, getZ() - 2, getX() + 19, getY() + 5, getZ() + 2))) return;
        List<double[]> cajas = new ArrayList<>();
        cajas.add(new double[]{-14, 0, -1.6, 14, 1, 1.6});
        cajas.add(new double[]{-14, 3.6, -1.6, 14, 3.9, 1.6});
        for (double fin : new double[]{-14, 13.8}) cajas.add(new double[]{fin, 1, -1.5, fin + 0.2, 3.6, 1.5});
        if (entityData.get(PUNTA)) {
            double[][] nariz = {{0.1, 3.0, 1.45}, {0.15, 2.35, 1.25}, {0.2, 1.7, 0.95}, {0.25, 1.05, 0.6}};
            for (int i = 0; i < nariz.length; i++) {
                double[] n = nariz[i];
                cajas.add(new double[]{14 + i * 0.9, n[0], -n[2], 14.9 + i * 0.9, n[1], n[2]});
                cajas.add(new double[]{-14.9 - i * 0.9, n[0], -n[2], -14 - i * 0.9, n[1], n[2]});
            }
        }
        for (int i = 0; i < UNION.length; i++) {
            double union = UNION[i];
            if ((entityData.get(INTERIOR) & (1 << i)) == 0) cajas.add(new double[]{union, 1, -0.7, union + 0.2, 3.6, 0.7});
            cajas.add(new double[]{union, 1, -1.5, union + 0.2, 3.6, -0.7});
            cajas.add(new double[]{union, 1, 0.7, union + 0.2, 3.6, 1.5});
        }
        for (double z : new double[]{-1.5, 1.35}) {
            double desde = -14;
            for (double puerta : PUERTA) {
                cajas.add(new double[]{desde, 1, z, puerta - 0.85, 3.6, z + 0.15});
                if (!entityData.get(PUERTAS)) cajas.add(new double[]{puerta - 0.85, 1, z, puerta + 0.85, 3.6, z + 0.15});
                desde = puerta + 0.85;
            }
            cajas.add(new double[]{desde, 1, z, 14, 3.6, z + 0.15});
        }
        for (double[] c : cajas) {
            AABB caja = new AABB(getX() + c[0], getY() + c[1], getZ() + c[2], getX() + c[3], getY() + c[4], getZ() + c[5]);
            if (caja.intersects(zona)) lista.add(Shapes.create(caja));
        }
    }
}
