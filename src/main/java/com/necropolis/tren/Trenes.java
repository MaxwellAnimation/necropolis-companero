package com.necropolis.tren;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.component.CustomData;

public class Trenes implements ModInitializer {
    public static final EntityType<Vagon> VAGON = registrar("vagon", EntityType.Builder.<Vagon>of(Vagon::new, MobCategory.MISC)
            .sized(1f, 1f).clientTrackingRange(16).updateInterval(20));
    public static final EntityType<Asiento> ASIENTO = registrar("asiento", EntityType.Builder.<Asiento>of(Asiento::new, MobCategory.MISC)
            .sized(0.7f, 0.5f).clientTrackingRange(16).updateInterval(20));

    private static <T extends Entity> EntityType<T> registrar(String nombre, EntityType.Builder<T> tipo) {
        ResourceKey<EntityType<?>> clave = ResourceKey.create(Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath("ciudad_infinita", nombre));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, clave, tipo.build(clave));
    }

    static void comando(ServerLevel mundo, String texto) {
        mundo.getServer().getCommands().performPrefixedCommand(
                mundo.getServer().createCommandSourceStack().withSuppressedOutput(), texto);
    }

    private static final String[] MARCHAS = {"Detenido", "Lento", "Medio", "Rápido"};

    private static void conducir(ServerPlayer j) {
        Vagon tren = Vagon.ACTIVOS.stream().filter(v -> !v.isRemoved() && v.level() == j.level() && !v.fantasma
                && Math.abs(j.getX() - v.getX()) < 16 && Math.abs(j.getZ() - v.getZ()) < 2.5 && Math.abs(j.getY() - v.getY()) < 4)
                .findFirst().orElse(null);
        String texto;
        if (tren == null) {
            texto = "Sube a un tren para conducirlo.";
        } else {
            tren.manual = tren.manual >= 3 ? -1 : tren.manual + 1;
            texto = tren.manual < 0 ? "Piloto automático" : "Maquinista: " + MARCHAS[tren.manual];
        }
        j.sendSystemMessage(net.minecraft.network.chat.Component.literal(texto));
    }

    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(Lineas::vigilar);
        // Palanca de maquinista: dentro de un tren, cada clic derecho cambia la velocidad.
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            CustomData datos = jugador.getItemInHand(mano).get(DataComponents.CUSTOM_DATA);
            if (datos == null || !datos.copyTag().contains("nz_palanca")) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) conducir(j);
            return InteractionResult.SUCCESS;
        });
        // Linterna: clic derecho enciende o apaga.
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            CustomData datos = jugador.getItemInHand(mano).get(DataComponents.CUSTOM_DATA);
            if (datos == null || !datos.copyTag().contains("nz_linterna")) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer servidor) {
                comando(servidor.level(), "execute as " + servidor.getStringUUID() + " at @s run function necropolis:luz/alternar");
            }
            return InteractionResult.SUCCESS;
        });
    }
}
