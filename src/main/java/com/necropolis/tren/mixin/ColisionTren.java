package com.necropolis.tren.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.necropolis.tren.Vagon;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Hace sólidas las paredes, el piso y las puertas del tren. */
@Mixin(Entity.class)
public abstract class ColisionTren {
    @ModifyExpressionValue(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> necropolis$tren(List<VoxelShape> original, Vec3 movimiento) {
        Entity yo = (Entity) (Object) this;
        // El movimiento del jugador lo decide su propio juego; así no hay rebotes por el retraso.
        if (Vagon.ACTIVOS.isEmpty() || yo instanceof ServerPlayer) return original;
        AABB zona = yo.getBoundingBox().expandTowards(movimiento).inflate(0.1);
        List<VoxelShape> lista = null;
        for (Vagon tren : Vagon.ACTIVOS) {
            if (tren.isRemoved()) { Vagon.ACTIVOS.removeIf(v -> v == tren); continue; }
            if (tren.level() != yo.level()) continue;
            if (lista == null) lista = new ArrayList<>(original);
            tren.formas(zona, lista);
        }
        return lista == null ? original : lista;
    }
}
