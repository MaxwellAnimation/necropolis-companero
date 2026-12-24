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

    static void oir(ServerPlayer jugador, String texto) {
        Config config = Config.leer();
        String nombre = config.nombreLimpio();
        if (!config.activado) return;
        if (!texto.toLowerCase().contains(nombre.toLowerCase())) return;

        List<Superviviente> cerca = jugador.level().getEntitiesOfClass(Superviviente.class,
                jugador.getBoundingBox().inflate(32.0), s -> s.esDe(jugador.getUUID()));
        if (cerca.isEmpty()) return;
        Superviviente compa = cerca.get(0);

        if (config.api_key == null || config.api_key.isBlank()) {
            decir(jugador, "Falta la API key en config/necropolis_companero.json");
            return;
        }
        String sistema = "Eres " + nombre + ", un superviviente en un apocalipsis zombie dentro de Minecraft. "
                + "Acompañas al jugador. Responde en español, en menos de 30 palabras. "
                + "Puedes actuar escribiendo al final una o varias etiquetas, solo si el jugador lo pide: "
                + "[QUEDARSE] esperar; [SEGUIR] seguirlo; [TALAR] cortar un árbol cercano; [ROMPER] romper el bloque que él mira; "
                + "[PONER] poner un bloque de tu mochila donde él mira; [DAR] entregarle lo que llevas. "
                + "En tu mochila tienes: " + compa.inventario();

        IA.preguntar(config, sistema, texto).whenComplete((respuesta, error) ->
                jugador.level().getServer().execute(() -> {
                    if (error != null) {
                        decir(jugador, causa(error));
                        return;
                    }
                    if (respuesta.contains("[QUEDARSE]")) compa.setQuieto(true);
                    if (respuesta.contains("[SEGUIR]")) {
                        compa.setQuieto(false);
                        compa.terminarTarea();
                    }
                    if (respuesta.contains("[TALAR]")) compa.talar();
                    if (respuesta.contains("[DAR]")) compa.entregar();
                    HitResult mira = jugador.pick(6.0, 1.0f, false);
                    if (mira instanceof BlockHitResult bloque && mira.getType() == HitResult.Type.BLOCK) {
                        if (respuesta.contains("[ROMPER]")) compa.ordenarRomper(bloque.getBlockPos());
                        if (respuesta.contains("[PONER]")) compa.ordenarPoner(bloque.getBlockPos().relative(bloque.getDirection()));
                    }
                    String limpio = respuesta.replaceAll("\\[[A-ZÁÉÍÓÚ]+\\]", "").trim();
                    if (limpio.length() > 250) limpio = limpio.substring(0, 250);
                    decir(jugador, "<" + nombre + "> " + limpio);
                    if (config.voz) Voz.hablar(config, jugador, compa, limpio);
                }));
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
