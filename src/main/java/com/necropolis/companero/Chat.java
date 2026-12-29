package com.necropolis.companero;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class Chat {
    private Chat() {}

    static final String[] SKINS = {
        "superviviente con polera azul", "chica rubia con mochila", "soldado", "médica pelirroja", "obrero con chaleco",
        "señor de corbata", "persona con capucha morada", "policía", "viajero con bufanda roja", "rebelde de pelo rosado con mascarilla"
    };

    /** Contesta aunque no digan su nombre: a todo lo que se diga cerca de él. */
    static void oir(ServerPlayer jugador, String texto) {
        Config config = Config.leer();
        if (!config.activado) return;
        List<Superviviente> cerca = jugador.level().getEntitiesOfClass(Superviviente.class, jugador.getBoundingBox().inflate(48.0));
        if (cerca.isEmpty()) return;
        boolean nombrado = texto.toLowerCase().contains(config.nombreLimpio().toLowerCase());
        // Si nombran a uno, contesta ese; si no, el primero que sea tuyo.
        Superviviente compa = cerca.stream().filter(s -> texto.toLowerCase().contains(s.apodo().toLowerCase())).findFirst()
                .orElse(cerca.stream().filter(s -> s.esDe(jugador.getUUID())).findFirst().orElse(nombrado ? cerca.get(0) : null));
        if (compa != null) compa.cerebro.responder(config, jugador, texto);
    }

    static void elegirSkin(ServerPlayer jugador, Superviviente compa) {
        Config config = Config.leer();
        if (config.api_key == null || config.api_key.isBlank()) return;
        StringBuilder lista = new StringBuilder("Elige tu apariencia. Responde solo con el número. ");
        for (int i = 0; i < SKINS.length; i++) lista.append(i + 1).append(": ").append(SKINS[i]).append(". ");
        IA.preguntar(config, "Eres un superviviente de un apocalipsis zombie.", lista.toString()).whenComplete((respuesta, error) ->
                jugador.level().getServer().execute(() -> {
                    if (error != null) {
                        decir(jugador, causa(error));
                        return;
                    }
                    Matcher numero = Pattern.compile("\\d+").matcher(respuesta);
                    if (numero.find() && numero.group().length() < 3) {
                        compa.setSkin(Integer.parseInt(numero.group()) - 1);
                    }
                }));
    }

    private static String causa(Throwable error) {
        Throwable fondo = error.getCause() != null ? error.getCause() : error;
        return "No pude usar la IA: " + fondo.getMessage();
    }

    private static void decir(ServerPlayer jugador, String texto) {
        jugador.sendSystemMessage(Component.literal(texto));
    }
}
