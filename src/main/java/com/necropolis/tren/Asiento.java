package com.necropolis.tren;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Asiento invisible que viaja con su tren; clic derecho para sentarse. */
public class Asiento extends Entity {
    private static final EntityDataAccessor<Integer> TREN = SynchedEntityData.defineId(Asiento.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DX = SynchedEntityData.defineId(Asiento.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DZ = SynchedEntityData.defineId(Asiento.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Integer> PUERTA = SynchedEntityData.defineId(Asiento.class, EntityDataSerializers.INT);

    public Asiento(net.minecraft.world.entity.EntityType<? extends Asiento> tipo, Level mundo) {
        super(tipo, mundo);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        datos.define(TREN, -1);
        datos.define(DX, 0f);
        datos.define(DZ, 0f);
        datos.define(PUERTA, -1);
    }

    void poner(int tren, float dx, float dz) {
        entityData.set(TREN, tren);
        entityData.set(DX, dx);
        entityData.set(DZ, dz);
    }

    /** El mismo objeto invisible sirve de zona de clic para una puerta entre vagones. */
    void ponerPuerta(int tren, int cual, float dx) {
        poner(tren, dx, 0f);
        entityData.set(PUERTA, cual);
    }

    @Override
    protected AABB makeBoundingBox(Vec3 p) {
        if (entityData != null && entityData.get(PUERTA) >= 0) {
            return new AABB(p.x - 0.15, p.y, p.z - 0.7, p.x + 0.15, p.y + 2.4, p.z + 0.7);
        }
        return super.makeBoundingBox(p);
    }

    int tren() { return entityData.get(TREN); }

    void colocar(Vagon vagon) {
        setPos(vagon.getX() + entityData.get(DX), vagon.getY() + 1.05, vagon.getZ() + entityData.get(DZ));
        for (Entity pasajero : getPassengers()) positionRider(pasajero);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().getEntity(tren()) instanceof Vagon vagon) {
            vagon.registrar(this);
            colocar(vagon);
        }
        // Si su tren ya no existe, desaparece.
        if (!level().isClientSide() && tickCount > 5 && !(level().getEntity(tren()) instanceof Vagon)) discard();
    }

    @Override
    public InteractionResult interact(Player jugador, InteractionHand mano, Vec3 punto) {
        int puerta = entityData.get(PUERTA);
        if (puerta >= 0) {
            if (!level().isClientSide() && level().getEntity(tren()) instanceof Vagon vagon) vagon.alternarInterior(puerta);
            return InteractionResult.SUCCESS;
        }
        if (jugador.isShiftKeyDown() || !getPassengers().isEmpty()) return InteractionResult.PASS;
        if (!level().isClientSide()) jugador.startRiding(this);
        return InteractionResult.SUCCESS;
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override protected InterpolationHandler createInterpolationHandler() { return Fijo.UNICO; }
    @Override public boolean isPickable() { return true; }
    @Override public boolean hurtServer(ServerLevel mundo, DamageSource fuente, float dano) { return false; }
    @Override protected void readAdditionalSaveData(ValueInput entrada) { }
    @Override protected void addAdditionalSaveData(ValueOutput salida) { }
}
