package com.necropolis.companero;

import net.fabricmc.api.ModInitializer;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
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

    private static String aplicado = "";
    private static int reloj;

    /** Pasa los ajustes del menú de Mod Menu a la ciudad. */
    private static void aplicarAjustes(MinecraftServer servidor) {
        if (++reloj % 40 != 0) return;
        Config c = Config.leer();
        String estado = "" + c.eventos + c.infeccion + c.gusano + c.trenes + c.aldeanos;
        if (estado.equals(aplicado)) return;
        aplicado = estado;
        String[] nombres = {"eventos", "infeccion", "gusano", "trenes", "super"};
        boolean[] valores = {c.eventos, c.infeccion, c.gusano, c.trenes, c.aldeanos};
        for (int i = 0; i < nombres.length; i++) {
            servidor.getCommands().performPrefixedCommand(servidor.createCommandSourceStack().withSuppressedOutput(),
                    "scoreboard players set #" + nombres[i] + " nz_op " + (valores[i] ? 1 : 0));
        }
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(SUPERVIVIENTE, Superviviente.atributos());
        ServerLifecycleEvents.SERVER_STARTED.register(servidor -> aplicado = "");
        ServerTickEvents.END_SERVER_TICK.register(Companero::aplicarAjustes);
        ServerMessageEvents.CHAT_MESSAGE.register((mensaje, jugador, tipo) -> Chat.oir(jugador, mensaje.signedContent()));
        CommandRegistrationCallback.EVENT.register((dispatcher, acceso, entorno) ->
                dispatcher.register(Commands.literal("companero").executes(contexto -> {
                    ServerPlayer jugador = contexto.getSource().getPlayerOrException();
                    if (!Config.leer().activado) {
                        contexto.getSource().sendSuccess(() -> Component.literal("El compañero está desactivado en las opciones."), false);
                        return 0;
                    }
                    ServerLevel mundo = jugador.level();
                    var mios = mundo.getEntitiesOfClass(Superviviente.class, jugador.getBoundingBox().inflate(256.0), s -> s.esDe(jugador.getUUID()));
                    if (mios.size() >= Persona.NOMBRES.length) {
                        contexto.getSource().sendSuccess(() -> Component.literal("Ya tienes " + Persona.NOMBRES.length + " compañeros."), false);
                        return 0;
                    }
                    int libre = 0;
                    while (libre < Persona.NOMBRES.length - 1) {
                        int n = libre;
                        if (mios.stream().noneMatch(s -> s.numero == n)) break;
                        libre++;
                    }
                    Superviviente nuevo = SUPERVIVIENTE.create(mundo, EntitySpawnReason.COMMAND);
                    if (nuevo == null) return 0;
                    nuevo.snapTo(jugador.blockPosition(), jugador.getYRot(), 0f);
                    nuevo.setOwnerId(jugador.getUUID());
                    nuevo.setSkin(mundo.getRandom().nextInt(Superviviente.TOTAL_SKINS));
                    nuevo.numero = libre;
                    nuevo.personalidad = mundo.getRandom().nextInt(Persona.TIPOS.length);
                    mundo.addFreshEntity(nuevo);
                    Persona.preguntar(jugador);
                    Chat.elegirSkin(jugador, nuevo);
                    contexto.getSource().sendSuccess(() -> Component.literal("Tu compañero llegó."), false);
                    return 1;
                }).then(Commands.literal("personalidad").then(Commands.argument("tipo", IntegerArgumentType.integer(1, 4)).executes(contexto -> {
                    ServerPlayer jugador = contexto.getSource().getPlayerOrException();
                    int tipo = IntegerArgumentType.getInteger(contexto, "tipo") - 1;
                    // Cambia al que tengas más cerca.
                    jugador.level().getEntitiesOfClass(Superviviente.class, jugador.getBoundingBox().inflate(48.0), s -> s.esDe(jugador.getUUID()))
                            .stream().min(java.util.Comparator.comparingDouble(jugador::distanceToSqr)).ifPresent(s -> {
                                s.personalidad = tipo;
                                Persona.decir(s, "Entendido, seré " + Persona.TIPOS[tipo] + ".");
                            });
                    return 1;
                }))).then(Commands.literal("orden").then(Commands.argument("texto", StringArgumentType.greedyString()).executes(contexto -> {
                    ServerPlayer jugador = contexto.getSource().getPlayerOrException();
                    String texto = StringArgumentType.getString(contexto, "texto").toUpperCase(java.util.Locale.ROOT);
                    jugador.level().getEntitiesOfClass(Superviviente.class, jugador.getBoundingBox().inflate(48.0),
                            s -> s.esDe(jugador.getUUID())).forEach(s -> Mando.cumplir(s, jugador, texto));
                    return 1;
                }))).then(Commands.literal("skin").then(Commands.argument("numero", IntegerArgumentType.integer(1, 10)).executes(contexto -> {
                    ServerPlayer jugador = contexto.getSource().getPlayerOrException();
                    int numero = IntegerArgumentType.getInteger(contexto, "numero");
                    jugador.level().getEntitiesOfClass(Superviviente.class, jugador.getBoundingBox().inflate(32.0),
                            s -> s.esDe(jugador.getUUID())).forEach(s -> s.setSkin(numero - 1));
                    return 1;
                })))));
    }
}
