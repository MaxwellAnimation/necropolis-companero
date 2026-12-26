package com.necropolis.companero;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Decide y habla: responde a quien esté cerca y también toma la iniciativa. */
class Cerebro {
    private static final String[] FRASES = {"Mantente cerca, esto está muy callado.", "Revisemos los cofres antes de seguir.",
            "Escuché algo... ojo.", "Ojalá quede comida por aquí.", "No me gusta nada este lugar."};

    private final Superviviente compa;
    private final Deque<String> memoria = new ArrayDeque<>();
    private String pendiente = "";
    private boolean ocupado;
    private int proximo = 200;
    private long ultimaPeticion;

    Cerebro(Superviviente compa) {
        this.compa = compa;
    }

    void suceso(String texto) {
        if (texto.equals(pendiente)) return;
        pendiente = texto;
        proximo = Math.min(proximo, compa.tickCount + 40);
    }

    /** Se llama cada tick en el servidor. */
    void pensar(ServerLevel mundo) {
        if (compa.tickCount < proximo || ocupado) return;
        proximo = compa.tickCount + 900 + compa.getRandom().nextInt(900);
        Player dueno = compa.buscarDueno();
        if (!(dueno instanceof ServerPlayer jugador) || compa.distanceToSqr(jugador) > 48 * 48) return;
        Config config = Config.leer();
        if (!config.activado) return;
        String suceso = pendiente;
        pendiente = "";
        if (config.api_key == null || config.api_key.isBlank()) {
            decir(config, jugador, FRASES[compa.getRandom().nextInt(FRASES.length)]);
            return;
        }
        consultar(config, jugador, "(Nadie te habló. Decide tú qué hacer ahora y comenta algo breve y natural, sin repetirte.) " + suceso, false);
    }

    void responder(Config config, ServerPlayer jugador, String texto) {
        if (config.api_key == null || config.api_key.isBlank()) {
            decir(config, jugador, "No tengo API key: ponla en la configuración del mod.");
            return;
        }
        if (ocupado || System.currentTimeMillis() - ultimaPeticion < 1500) return;
        consultar(config, jugador, jugador.getName().getString() + " dice: " + texto, true);
    }

    private void consultar(Config config, ServerPlayer jugador, String texto, boolean pedido) {
        ocupado = true;
        ultimaPeticion = System.currentTimeMillis();
        boolean manda = compa.esDe(jugador.getUUID());
        String sistema = "Eres " + config.nombreLimpio() + ", un superviviente con personalidad propia en un apocalipsis zombie de Minecraft. "
                + "Hablas como una persona, en español, en menos de 25 palabras. Eres prudente: no peleas si vas perdiendo. "
                + "Decides solo lo que haces; puedes añadir al final etiquetas: [SEGUIR] ir con el jugador; [QUEDARSE] esperar; "
                + "[EXPLORAR] moverte libre y revisar cofres; [TALAR] cortar un árbol; [ROMPER] romper el bloque que mira el jugador; "
                + "[PONER] poner un bloque donde él mira; [DAR] entregarle tu mochila (solo si lo pide). "
                + "Estado: vida " + (int) compa.getHealth() + "/20, enemigos cerca " + compa.enemigos(12.0).size()
                + ", " + (compa.level().isDarkOutside() ? "de noche" : "de día")
                + ", vida del jugador " + (int) jugador.getHealth() + "/20, mochila: " + compa.inventario()
                + ". Conversación reciente: " + String.join(" | ", memoria);
        IA.preguntar(config, sistema, texto).whenComplete((respuesta, error) ->
                jugador.level().getServer().execute(() -> {
                    ocupado = false;
                    if (!compa.isAlive()) return;
                    if (error != null) {
                        // Si habla por su cuenta, no llena el chat de errores.
                        Throwable fondo = error.getCause() != null ? error.getCause() : error;
                        if (pedido) jugador.sendSystemMessage(Component.literal("No pude usar la IA: " + fondo.getMessage()));
                        return;
                    }
                    if (manda) actuar(jugador, respuesta, pedido);
                    String limpio = respuesta.replaceAll("\\[[A-ZÁÉÍÓÚ]+\\]", "").trim();
                    if (limpio.length() > 250) limpio = limpio.substring(0, 250);
                    if (pedido) recordar(texto);
                    recordar("tú: " + limpio);
                    if (!limpio.isEmpty()) decir(config, jugador, limpio);
                }));
    }

    private void actuar(ServerPlayer jugador, String respuesta, boolean pedido) {
        if (respuesta.contains("[QUEDARSE]")) compa.setQuieto(true);
        if (respuesta.contains("[SEGUIR]") || respuesta.contains("[EXPLORAR]")) {
            compa.setQuieto(false);
            compa.terminarTarea();
        }
        if (respuesta.contains("[TALAR]")) compa.talar();
        if (!pedido) return;
        if (respuesta.contains("[DAR]")) compa.entregar();
        HitResult mira = jugador.pick(6.0, 1.0f, false);
        if (mira instanceof BlockHitResult bloque && mira.getType() == HitResult.Type.BLOCK) {
            if (respuesta.contains("[ROMPER]")) compa.ordenarRomper(bloque.getBlockPos());
            if (respuesta.contains("[PONER]")) compa.ordenarPoner(bloque.getBlockPos().relative(bloque.getDirection()));
        }
    }

    private void recordar(String linea) {
        memoria.add(linea);
        while (memoria.size() > 8) memoria.poll();
    }

    /** Lo oyen todos los jugadores cercanos, sea un jugador, LAN o servidor. */
    private void decir(Config config, ServerPlayer jugador, String texto) {
        compa.gesto(Superviviente.HABLAR);
        compa.getLookControl().setLookAt(jugador, 40.0f, 40.0f);
        Component linea = Component.literal("<" + config.nombreLimpio() + "> " + texto);
        for (ServerPlayer otro : jugador.level().players()) {
            if (otro == jugador || otro.distanceToSqr(compa) < 48 * 48) otro.sendSystemMessage(linea);
        }
        if (config.voz) Voz.hablar(config, jugador, compa, texto);
    }
}
