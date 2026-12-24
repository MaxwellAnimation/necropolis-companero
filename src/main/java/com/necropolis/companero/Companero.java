package com.necropolis.companero;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class Companero implements ModInitializer {
    public static final String ID = "necropolis_companero";
    public static final EntityType<Superviviente> SUPERVIVIENTE = registrar();

    private static EntityType<Superviviente> registrar() {
        ResourceKey<EntityType<?>> clave = ResourceKey.create(Registries.ENTITY_TYPE,
                Identifier.fromNamespaceAndPath(ID, "superviviente"));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, clave,
                EntityType.Builder.of(Superviviente::new, MobCategory.CREATURE)
                        .sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(10).build(clave));
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(SUPERVIVIENTE, Superviviente.atributos());
        CommandRegistrationCallback.EVENT.register((dispatcher, acceso, entorno) ->
                dispatcher.register(Commands.literal("companero").executes(contexto -> {
                    ServerPlayer jugador = contexto.getSource().getPlayerOrException();
                    ServerLevel mundo = jugador.level();
                    Superviviente nuevo = SUPERVIVIENTE.create(mundo, EntitySpawnReason.COMMAND);
                    if (nuevo == null) return 0;
                    nuevo.snapTo(jugador.blockPosition(), jugador.getYRot(), 0f);
                    nuevo.setOwnerId(jugador.getUUID());
                    mundo.addFreshEntity(nuevo);
                    contexto.getSource().sendSuccess(() -> Component.literal("Tu compañero llegó."), false);
                    return 1;
                })));
    }
}
