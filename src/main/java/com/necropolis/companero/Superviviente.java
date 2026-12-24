package com.necropolis.companero;

import java.util.EnumSet;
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
    private UUID dueno;
    private boolean quieto;
    final SimpleContainer mochila = new SimpleContainer(36);
    BlockPos destino;
    boolean colocando;

    public Superviviente(EntityType<? extends Superviviente> tipo, Level mundo) {
        super(tipo, mundo);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation camino) camino.setCanOpenDoors(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    public void setOwnerId(UUID id) {
        dueno = id;
    }

    public boolean esDe(UUID id) {
        return id.equals(dueno);
    }

    public void setQuieto(boolean valor) {
        quieto = valor;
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
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput salida) {
        super.addAdditionalSaveData(salida);
        salida.putInt("Skin", getSkin());
        mochila.storeAsItemList(salida.list("Mochila", ItemStack.CODEC));
        if (dueno != null) salida.putString("Dueno", dueno.toString());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput entrada) {
        super.readAdditionalSaveData(entrada);
        setSkin(entrada.getIntOr("Skin", 0));
        mochila.fromItemList(entrada.listOrEmpty("Mochila", ItemStack.CODEC));
        String id = entrada.getStringOr("Dueno", "");
        if (!id.isEmpty()) dueno = UUID.fromString(id);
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
        updateSwingTime();
        super.aiStep();
        if (!(level() instanceof ServerLevel mundo) || !isAlive()) return;
        if (pausaRecoger > 0) pausaRecoger--;
        else if (tickCount % 10 == 0) recoger(mundo);
        if (tickCount % 40 == 0) {
            equiparse();
            comer();
        }
    }

    private void recoger(ServerLevel mundo) {
        for (ItemEntity objeto : mundo.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(2.0, 1.0, 2.0))) {
            if (!objeto.isAlive() || objeto.hasPickUpDelay()) continue;
            ItemStack sobra = mochila.addItem(objeto.getItem().copy());
            if (sobra.isEmpty()) objeto.discard();
            else objeto.setItem(sobra);
        }
    }

    private void equiparse() {
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.getItem(i);
            if (pila.isEmpty()) continue;
            Equippable equipo = pila.get(DataComponents.EQUIPPABLE);
            EquipmentSlot hueco = null;
            if (equipo != null) hueco = equipo.slot();
            else if (pila.is(ItemTags.SWORDS) || pila.is(ItemTags.AXES)) hueco = EquipmentSlot.MAINHAND;
            if (hueco != null && getItemBySlot(hueco).isEmpty()) {
                setItemSlot(hueco, mochila.removeItemNoUpdate(i));
            }
        }
    }

    private void comer() {
        if (getHealth() > getMaxHealth() - 6) return;
        for (int i = 0; i < mochila.getContainerSize(); i++) {
            ItemStack pila = mochila.getItem(i);
            if (pila.has(DataComponents.FOOD)) {
                pila.shrink(1);
                heal(5.0f);
                playSound(SoundEvents.PLAYER_BURP, 0.7f, 1.0f);
                return;
            }
        }
    }

    @Override
    public void die(DamageSource causa) {
        if (level() instanceof ServerLevel) {
            entregar();
            for (EquipmentSlot hueco : EquipmentSlot.values()) {
                ItemStack pila = getItemBySlot(hueco);
                if (!pila.isEmpty()) {
                    mochila.addItem(pila.copy());
                    setItemSlot(hueco, ItemStack.EMPTY);
                }
            }
            entregar();
        }
        super.die(causa);
    }

    private Player buscarDueno() {
        Player cercano = level().getNearestPlayer(this, 64.0);
        if (dueno == null) return cercano;
        Player jugador = level().getPlayerByUUID(dueno);
        return jugador != null ? jugador : cercano;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new Tareas(this));
        goalSelector.addGoal(4, new Seguir());
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, true));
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
            return !quieto && objetivo != null && distanceToSqr(objetivo) > 12.0;
        }

        @Override
        public boolean canContinueToUse() {
            return !quieto && objetivo != null && objetivo.isAlive() && distanceToSqr(objetivo) > 6.0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
            setSprinting(false);
        }

        @Override
        public void tick() {
            getLookControl().setLookAt(objetivo, 30.0f, 30.0f);
            if (--espera > 0) return;
            espera = adjustedTickDelay(10);
            boolean lejos = distanceToSqr(objetivo) > 64.0;
            setSprinting(lejos);
            getNavigation().moveTo(objetivo, lejos ? 1.35 : 1.0);
        }
    }
}
