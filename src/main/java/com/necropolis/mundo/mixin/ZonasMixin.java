package com.necropolis.mundo.mixin;

import com.necropolis.mundo.Paisaje;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fuera de las zonas de ciudad, construye el paisaje en vez de edificios. */
@Mixin(targets = "com.zapxcustomer.ciudad.Urbanismo")
public abstract class ZonasMixin {
    @Inject(method = "construir", at = @At("HEAD"), cancellable = true)
    private static void necropolis$zonas(ServerLevel mundo, LevelChunk trozo, CallbackInfo info) {
        if (Paisaje.zona(mundo.getSeed(), trozo.getPos().getMinBlockX(), trozo.getPos().getMinBlockZ()) == Paisaje.Zona.CIUDAD) return;
        Paisaje.construir(mundo, trozo);
        info.cancel();
    }
}
