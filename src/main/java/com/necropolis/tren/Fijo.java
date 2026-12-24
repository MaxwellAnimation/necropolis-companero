package com.necropolis.tren;

import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.core.PositionAndRotation;
import net.minecraft.world.phys.Vec3;

/** Ignora las posiciones del servidor: el tren calcula la suya para moverse sin tirones. */
final class Fijo implements InterpolationHandler {
    static final Fijo UNICO = new Fijo();
    @Override public PositionAndRotation target() { return NO_OP.target(); }
    @Override public boolean interpolateTo(PositionPath camino, float y, float x, boolean suelo) { return true; }
    @Override public void interpolate() { }
    @Override public void applyPredictedMovement(Vec3 movimiento) { }
    @Override public boolean hasActiveInterpolation() { return false; }
    @Override public void cancel() { }
}
