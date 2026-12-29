package com.necropolis.companero;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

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
    private int fallos;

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
        Config ajustes = Config.leer();
        boolean manda = ajustes.control_ia && ajustes.api_key != null && !ajustes.api_key.isBlank() && fallos < 3;
        // Con el control total decide cada pocos segundos; si no, solo comenta de vez en cuando.
        proximo = compa.tickCount + (manda ? Math.max(6, ajustes.segundos_ia) * 20 : 900 + compa.getRandom().nextInt(900));
        if (fallos >= 3) {
            // La IA no responde: vuelve a moverse solo y prueba de nuevo más tarde.
            compa.ordenar(Superviviente.Modo.LIBRE);
            fallos = 0;
            proximo = compa.tickCount + 1200;
            return;
        }
        Player dueno = compa.buscarDueno();
        if (!(dueno instanceof ServerPlayer jugador) || compa.distanceToSqr(jugador) > 48 * 48) return;
        Config config = Config.leer();
        if (!config.activado) return;
        String suceso = pendiente;
        pendiente = "";
        if (config.api_key == null || config.api_key.isBlank()) {
            decir(config, jugador, compa.animo < 30 ? "No sé si vamos a salir de esta..." : FRASES[compa.getRandom().nextInt(FRASES.length)]);
            return;
        }
        consultar(config, jugador, "(Nadie te habló. Decide tú qué hacer ahora. Habla solo si aporta algo, sin repetirte.) " + suceso, false);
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
        String sistema = "Eres " + compa.apodo() + ", un superviviente " + Persona.TIPOS[compa.personalidad] + " en un apocalipsis zombie de Minecraft. "
                + "Tu ánimo es " + compa.animo + " de 100. Recuerdas: " + String.join(", ", compa.recuerdos) + ". "
                + "Hablas como una persona, en español, en menos de 25 palabras. Eres prudente: no peleas si vas perdiendo. "
                + (manda && (config.control_ia || pedido) ? Mando.ACCIONES : "No puedes usar etiquetas ni recibir órdenes de este jugador. ")
                + " " + Mando.percibir(compa, jugador)
                + " Conversación y acciones recientes: " + String.join(" | ", memoria);
        IA.preguntar(config, sistema, texto).whenComplete((respuesta, error) ->
                jugador.level().getServer().execute(() -> {
                    ocupado = false;
                    if (!compa.isAlive()) return;
                    if (error != null) {
                        fallos++;
                        // Si habla por su cuenta, no llena el chat de errores.
                        Throwable fondo = error.getCause() != null ? error.getCause() : error;
                        if (pedido) jugador.sendSystemMessage(Component.literal("No pude usar la IA: " + fondo.getMessage()));
                        return;
                    }
                    fallos = 0;
                    String limpio = manda && (config.control_ia || pedido) ? Mando.cumplir(compa, jugador, respuesta) : respuesta.replaceAll("\\[[^\\]]*\\]", "").trim();
                    if (!config.control_ia) compa.soltar();
                    if (limpio.length() > 250) limpio = limpio.substring(0, 250);
                    if (pedido) recordar(texto);
                    recordar("tú: " + respuesta.substring(0, Math.min(160, respuesta.length())));
                    if (!limpio.isEmpty()) decir(config, jugador, limpio);
                }));
    }

    private void recordar(String linea) {
        memoria.add(linea);
        while (memoria.size() > 8) memoria.poll();
    }

    /** Lo oyen todos los jugadores cercanos, sea un jugador, LAN o servidor. */
    private void decir(Config config, ServerPlayer jugador, String texto) {
        compa.gesto(Superviviente.HABLAR);
        compa.getLookControl().setLookAt(jugador, 40.0f, 40.0f);
        Component linea = Component.literal("<" + compa.apodo() + "> " + texto);
        for (ServerPlayer otro : jugador.level().players()) {
            if (otro == jugador || otro.distanceToSqr(compa) < 48 * 48) otro.sendSystemMessage(linea);
        }
        if (config.voz) Voz.hablar(config, jugador, compa, texto);
    }
}
