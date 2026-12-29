package com.necropolis.companero;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Superviviente extends PathfinderMob {
    public static final int TOTAL_SKINS = 10;
    private static final EntityDataAccessor<Integer> SKIN =
            SynchedEntityData.defineId(Superviviente.class, EntityDataSerializers.INT);
    static final int SALUDAR = 1, HABLAR = 2, COMER = 3, ESTIRAR = 4, RASCARSE = 5, CELEBRAR = 6;
    private static final int[] DURACION = {0, 36, 60, 32, 40, 36, 30};
    private static final EntityDataAccessor<Integer> GESTO =
            SynchedEntityData.defineId(Superviviente.class, EntityDataSerializers.INT);
    private int inicioGesto = -1000, numeroGesto;
    private int ocioso = 100, finVistazo, proximoVistazo = 60;
    private boolean saludado;
    private UUID dueno;
    private boolean quieto;
    enum Modo { LIBRE, SEGUIR, QUEDARSE, EXPLORAR, IR, HUIR }
    private Modo modo = Modo.LIBRE;
    private BlockPos meta;
    private int hastaHuida;
    private boolean agachadoPorIA, corriendoPorIA;
    final Cerebro cerebro = new Cerebro(this);
    private int ultimoCombate;
    final SimpleContainer mochila = new SimpleContainer(36);
    BlockPos destino;
    boolean colocando;
    int personalidad, animo = 60, numero, proximoAviso, proximoChiste = 200, proximoRecuerdo;
    final java.util.List<String> recuerdos = new java.util.ArrayList<>();

    String apodo() {
        return numero <= 0 || numero >= Persona.NOMBRES.length ? Config.leer().nombreLimpio() : Persona.NOMBRES[numero];
    }

    public Superviviente(EntityType<? extends Superviviente> tipo, Level mundo) {
        super(tipo, mundo);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation camino) camino.setCanOpenDoors(true);
        getNavigation().setMaxVisitedNodesMultiplier(4.0f);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.STEP_HEIGHT, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    public void setOwnerId(UUID id) {
        dueno = id;
    }

    public boolean esDe(UUID id) {
        return id.equals(dueno);
    }

    boolean estaQuieto() {
        return quieto;
    }

    public void setQuieto(boolean valor) {
        quieto = valor;
    }

    /** Mientras la IA manda, el compañero no decide nada por su cuenta salvo sus reflejos. */
    boolean dirigido() {
        return modo != Modo.LIBRE;
    }

    Modo modo() {
        return modo;
    }

    void ordenar(Modo nuevo) {
        modo = nuevo;
        quieto = nuevo == Modo.QUEDARSE;
        meta = null;
        terminarTarea();
        if (nuevo != Modo.LIBRE) setTarget(null);
        getNavigation().stop();
        if (nuevo == Modo.HUIR) hastaHuida = tickCount + 100;
    }

    /** Sin control total, lo pedido se cumple y después vuelve a decidir solo. */
    void soltar() {
        if (modo == Modo.SEGUIR || modo == Modo.EXPLORAR || modo == Modo.QUEDARSE) modo = Modo.LIBRE;
    }

    void irA(BlockPos punto) {
        ordenar(Modo.IR);
        meta = punto;
    }

    void atacarCercano() {
        Monster peor = null;
        for (Monster m : enemigos(16.0)) if (peor == null || m.distanceToSqr(this) < peor.distanceToSqr(this)) peor = m;
        if (peor == null) return;
        if (modo == Modo.QUEDARSE || modo == Modo.HUIR) ordenar(Modo.SEGUIR);
        setTarget(peor);
    }

    void correr(boolean si) {
        corriendoPorIA = si;
    }

    void agacharse(boolean si) {
        agachadoPorIA = si;
    }

    private void cumplirModo() {
        if (modo == Modo.IR && meta != null && getTarget() == null && tickCount % 10 == 0) {
            if (blockPosition().distSqr(meta) <= 3.0) ordenar(Modo.QUEDARSE);
            else getNavigation().moveTo(meta.getX() + 0.5, meta.getY(), meta.getZ() + 0.5, corriendoPorIA ? 1.35 : 1.0);
        }
        if (modo == Modo.HUIR) {
            var cerca = enemigos(14.0);
            if (tickCount > hastaHuida || cerca.isEmpty()) ordenar(Modo.SEGUIR);
            else if (tickCount % 15 == 0 || getNavigation().isDone()) {
                var lejos = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(this, 14, 6, cerca.get(0).position());
                if (lejos != null) getNavigation().moveTo(lejos.x, lejos.y, lejos.z, 1.4);
            }
        }
        if (dirigido()) setSprinting(corriendoPorIA || modo == Modo.HUIR || isSprinting() && modo == Modo.SEGUIR);
    }

    public void setSkin(int numero) {
        entityData.set(SKIN, Math.floorMod(numero, TOTAL_SKINS));
    }

    public int getSkin() {
        return entityData.get(SKIN);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SKIN, 0);
        datos.define(GESTO, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput salida) {
        super.addAdditionalSaveData(salida);
        salida.putInt("Skin", getSkin());
        salida.putInt("Personalidad", personalidad);
        salida.putInt("Animo", animo);
        salida.putInt("Numero", numero);
        salida.putString("Recuerdos", String.join("|", recuerdos));
        mochila.storeAsItemList(salida.list("Mochila", ItemStack.CODEC));
        if (dueno != null) salida.putString("Dueno", dueno.toString());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        setSkin(entrada.getIntOr("Skin", 0));
        personalidad = Math.floorMod(entrada.getIntOr("Personalidad", 0), Persona.TIPOS.length);
        animo = entrada.getIntOr("Animo", 60);
        numero = entrada.getIntOr("Numero", 0);
        recuerdos.clear();
        for (String r : entrada.getStringOr("Recuerdos", "").split("\\|")) if (!r.isEmpty()) recuerdos.add(r);
        mochila.fromItemList(entrada.listOrEmpty("Mochila", ItemStack.CODEC));
        String id = entrada.getStringOr("Dueno", "");
        if (!id.isEmpty()) dueno = UUID.fromString(id);
    }

    /** Empieza un gesto; no interrumpe las piernas, así que puede caminar o saltar mientras lo hace. */
    void gesto(int tipo) {
        entityData.set(GESTO, ++numeroGesto * 10 + tipo);
        inicioGesto = tickCount;
    }

    int gestoActual() {
        int tipo = entityData.get(GESTO) % 10;
        return tickCount - inicioGesto < DURACION[tipo] ? tipo : 0;
    }

    float avanceGesto(float parcial) {
        return tickCount - inicioGesto + parcial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (GESTO.equals(dato) && level().isClientSide() && entityData.get(GESTO) != 0) inicioGesto = tickCount;
    }

    /** Vistazos al caminar y pequeños gestos cuando no hay nada que hacer. */
    private void vida(Player jugador, boolean peligro) {
        if (peligro) {
            ocioso = 100;
            return;
        }
        if (!saludado && jugador != null && distanceToSqr(jugador) < 36.0 && hasLineOfSight(jugador)) {
            saludado = true;
            gesto(SALUDAR);
            getLookControl().setLookAt(jugador, 40.0f, 40.0f);
        }
        boolean caminando = !getNavigation().isDone();
        if (caminando && --proximoVistazo <= 0) {
            proximoVistazo = 50 + getRandom().nextInt(70);
            finVistazo = tickCount + 24;
            float angulo = (yBodyRot + (getRandom().nextBoolean() ? 65 : -65)) * ((float) Math.PI / 180.0f);
            ladoX = getX() - Math.sin(angulo) * 5;
            ladoY = getEyeY() - 1 + getRandom().nextDouble() * 2.5;
            ladoZ = getZ() + Math.cos(angulo) * 5;
        }
        if (mirandoAlLado()) getLookControl().setLookAt(ladoX, ladoY, ladoZ);
        if (!caminando && --ocioso <= 0) {
            ocioso = 140 + getRandom().nextInt(160);
            gesto(getRandom().nextBoolean() ? ESTIRAR : RASCARSE);
        }
    }

    private double ladoX, ladoY, ladoZ;

    private boolean mirandoAlLado() {
        return tickCount < finVistazo;
    }

    public void ordenarRomper(BlockPos pos) {
        destino = pos;
        colocando = false;
    }

    public void ordenarPoner(BlockPos pos) {
        destino = pos;
        colocando = true;
    }

    public void terminarTarea() {
        destino = null;
    }

    public void talar() {
        BlockPos centro = blockPosition();
        BlockPos mejor = null;
        for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-12, -2, -12), centro.offset(12, 4, 12))) {
            if (level().getBlockState(pos).is(BlockTags.LOGS)
                    && (mejor == null || pos.distSqr(centro) < mejor.distSqr(centro))) {
                mejor = pos.immutable();
            }
        }
        if (mejor != null) ordenarRomper(mejor);
    }

    public void entregar() {
        if (!(level() instanceof ServerLevel mundo)) return;
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.removeItemNoUpdate(i);
            if (!pila.isEmpty()) {
                ItemEntity objeto = new ItemEntity(mundo, getX(), getY() + 1.0, getZ(), pila);
                objeto.setPickUpDelay(20);
                objeto.addTag("regalo_" + tickCount);
                mundo.addFreshEntity(objeto);
            }
        }
        pausaRecoger = 200;
    }

    public String inventario() {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.getItem(i);
            if (!pila.isEmpty()) texto.append(pila.getCount()).append(" ").append(pila.getHoverName().getString()).append(", ");
        }
        return texto.isEmpty() ? "nada" : texto.toString();
    }

    private int pausaRecoger;

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel mundo) || !isAlive()) return;
        if (pausaRecoger > 0) pausaRecoger--;
        else if (tickCount % 10 == 0) recoger(mundo);
        if (tickCount % 20 == 0) {
            equiparse();
            comer();
        }
        if (getTarget() != null || hurtTime > 0) ultimoCombate = tickCount;
        // Sin peligro cerca se recupera poco a poco.
        else if (tickCount - ultimoCombate > 100 && tickCount % 40 == 0) heal(1.0f);
        // No pelea hasta morir: si está mal o rodeado, suelta la pelea.
        if (enPeligro()) setTarget(null);
        moverseComoJugador(mundo);
        if (tickCount % 20 == 0) Persona.vivir(this, mundo);
        cumplirModo();
        cerebro.pensar(mundo);
    }

    private int golpe, atascado, bajas;

    /** Cosas que hace a la vez que camina: golpear, mirar, agacharse y saltar. */
    private void moverseComoJugador(ServerLevel mundo) {
        List<Monster> cerca = enemigos(8.0);
        Monster peor = null;
        for (Monster m : cerca) if (peor == null || m.distanceToSqr(this) < peor.distanceToSqr(this)) peor = m;
        if (golpe > 0) golpe--;
        if (peor != null) {
            getLookControl().setLookAt(peor, 40.0f, 40.0f);
            if (golpe == 0 && distanceToSqr(peor) < 7.0 && hasLineOfSight(peor)) {
                golpe = 14;
                swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
                doHurtTarget(mundo, peor);
                if (!peor.isAlive()) {
                    Persona.animo(this, 2);
                    if (++bajas % 10 == 0) Persona.recordar(this, "cuando acabamos con " + bajas + " infectados");
                    if (cerca.size() == 1) gesto(CELEBRAR);
                }
            }
        }
        Player jugador = buscarDueno();
        boolean agachado = jugador != null && jugador.isShiftKeyDown() && distanceToSqr(jugador) < 64.0;
        setPose(agachado || agachadoPorIA ? Pose.CROUCHING : Pose.STANDING);
        boolean avanzando = !getNavigation().isDone();
        if (onGround() && avanzando && (horizontalCollision || (isSprinting() && tickCount % 12 == 0))) getJumpControl().jump();

        vida(jugador, peor != null);

        // Si de verdad no encuentra camino (escaleras largas, huecos), aparece junto al jugador.
        if (jugador == null || quieto || dirigido() && modo != Modo.SEGUIR || getTarget() != null || distanceToSqr(jugador) < 100.0) {
            atascado = 0;
            return;
        }
        var ruta = getNavigation().getPath();
        if (ruta == null || !ruta.canReach() || getDeltaMovement().horizontalDistanceSqr() < 0.001) atascado++;
        else atascado = Math.max(0, atascado - 2);
        if (atascado > 100 && jugador.onGround()) {
            atascado = 0;
            getNavigation().stop();
            teleportTo(jugador.getX(), jugador.getY(), jugador.getZ());
        }
    }

    boolean enPeligro() {
        float limite = personalidad == 0 ? 6.0f : personalidad == 1 ? 13.0f : 9.0f;
        return getHealth() < limite || (getHealth() < limite + 6.0f && enemigos(6.0).size() >= 4);
    }

    List<Monster> enemigos(double radio) {
        return level().getEntitiesOfClass(Monster.class, getBoundingBox().inflate(radio, 4.0, radio), Monster::isAlive);
    }

    @Override
    public boolean hurtServer(ServerLevel mundo, DamageSource fuente, float dano) {
        boolean herido = super.hurtServer(mundo, fuente, dano);
        if (herido) Persona.animo(this, -3);
        if (herido && getHealth() < 9.0f) cerebro.suceso("Estás muy herido y te retiras de la pelea.");
        return herido;
    }

    private void recoger(ServerLevel mundo) {
        for (ItemEntity objeto : mundo.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(2.0, 1.0, 2.0))) {
            if (!objeto.isAlive() || objeto.hasPickUpDelay()) continue;
            swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
            ItemStack sobra = mochila.addItem(objeto.getItem().copy());
            if (sobra.isEmpty()) objeto.discard();
            else objeto.setItem(sobra);
        }
    }

    /** Se pone lo mejor que lleve y guarda lo que reemplaza. */
    private void equiparse() {
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.getItem(i);
            if (pila.isEmpty()) continue;
            Equippable equipo = pila.get(DataComponents.EQUIPPABLE);
            EquipmentSlot hueco = equipo != null ? equipo.slot() : arma(pila) > 0 ? EquipmentSlot.MAINHAND : null;
            if (hueco == null) continue;
            ItemStack puesto = getItemBySlot(hueco);
            boolean mejor = puesto.isEmpty()
                    || (hueco == EquipmentSlot.MAINHAND ? arma(pila) > arma(puesto) : proteccion(pila) > proteccion(puesto));
            if (!mejor) continue;
            ItemStack nuevo = mochila.removeItemNoUpdate(i);
            mochila.setItem(i, puesto.copy());
            setItemSlot(hueco, nuevo);
        }
    }

    private static int arma(ItemStack pila) {
        String id = pila.getItem().toString();
        if (!pila.is(ItemTags.SWORDS) && !pila.is(ItemTags.AXES)) return 0;
        return material(id) + (pila.is(ItemTags.SWORDS) ? 1 : 0);
    }

    private static int proteccion(ItemStack pila) {
        return material(pila.getItem().toString());
    }

    private static int material(String id) {
        if (id.contains("netherite")) return 12;
        if (id.contains("diamond")) return 10;
        if (id.contains("iron")) return 8;
        if (id.contains("chainmail") || id.contains("copper")) return 6;
        if (id.contains("stone") || id.contains("golden")) return 4;
        return 2;
    }

    /** Saca lo que haya en un cofre cercano. */
    boolean saquear(BlockPos pos) {
        if (!(level().getBlockEntity(pos) instanceof RandomizableContainerBlockEntity cofre)) return false;
        cofre.unpackLootTable(null);
        boolean algo = false;
        for (int i = 0; i < cofre.getContainerSize(); i++) {
            ItemStack pila = cofre.getItem(i);
            if (pila.isEmpty()) continue;
            ItemStack sobra = mochila.addItem(pila.copy());
            algo |= sobra.getCount() < pila.getCount();
            cofre.setItem(i, sobra);
        }
        return algo;
    }

    void comer() {
        if (getHealth() > getMaxHealth() - 5) return;
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.getItem(i);
            if (pila.has(DataComponents.FOOD)) {
                pila.shrink(1);
                heal(5.0f);
                gesto(COMER);
                playSound(SoundEvents.PLAYER_BURP, 0.7f, 1.0f);
                return;
            }
        }
    }

    /** Darle comida le sube el ánimo y lo cura. */
    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player jugador, net.minecraft.world.InteractionHand mano) {
        ItemStack pila = jugador.getItemInHand(mano);
        if (!pila.has(DataComponents.FOOD)) return super.mobInteract(jugador, mano);
        if (!level().isClientSide()) {
            if (!jugador.isCreative()) pila.shrink(1);
            heal(6.0f);
            Persona.animo(this, 15);
            Persona.recordar(this, "cuando me diste comida");
            gesto(COMER);
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    public void die(DamageSource causa) {
        if (level() instanceof ServerLevel) {
            entregar();
            for (EquipmentSlot hueco : EquipmentSlot.values()) {
                ItemStack pila = getItemBySlot(hueco);
                if (!pila.isEmpty() && !Persona.esRopa(pila)) {
                    mochila.addItem(pila.copy());
                    setItemSlot(hueco, ItemStack.EMPTY);
                }
            }
            entregar();
        }
        super.die(causa);
    }

    Player buscarDueno() {
        Player cercano = level().getNearestPlayer(this, 64.0);
        if (dueno == null) return cercano;
        Player jugador = level().getPlayerByUUID(dueno);
        return jugador != null ? jugador : cercano;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        goalSelector.addGoal(2, new Huir(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        goalSelector.addGoal(3, new Tareas(this));
        goalSelector.addGoal(4, new Seguir());
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                (enemigo, mundo) -> !dirigido() && !enPeligro() && enemigo.distanceToSqr(this) < 100.0));
        goalSelector.addGoal(5, new Explorar(this));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0f));
    }

    private class Seguir extends Goal {
        private Player objetivo;
        private int espera;

        Seguir() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            objetivo = buscarDueno();
            return !quieto && (!dirigido() || modo == Modo.SEGUIR) && objetivo != null && distanceToSqr(objetivo) > 40.0;
        }

        @Override
        public boolean canContinueToUse() {
            return !quieto && (!dirigido() || modo == Modo.SEGUIR) && objetivo != null && objetivo.isAlive() && distanceToSqr(objetivo) > 6.0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void tick() {
            if (!mirandoAlLado()) getLookControl().setLookAt(objetivo, 30.0f, 30.0f);
            if (--espera > 0) return;
            espera = adjustedTickDelay(10);
            boolean lejos = distanceToSqr(objetivo) > 64.0;
            setSprinting(lejos);
            getNavigation().moveTo(objetivo, lejos ? 1.35 : 1.0);
        }
    }
}
