package com.necropolis.companero;

import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

/** Voz de OpenAI. Con otros proveedores se usa el narrador del sistema (ver CompaneroCliente). */
final class Voz {
    private Voz() {}

    static void hablar(Config config, ServerPlayer jugador, Superviviente compa, String texto) {
        if (!"openai".equalsIgnoreCase(String.valueOf(config.proveedor).trim()) || texto.isBlank()) return;
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("model", "tts-1");
        cuerpo.addProperty("voice", "onyx");
        cuerpo.addProperty("input", texto);
        cuerpo.addProperty("response_format", "pcm");
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("https://api.openai.com/v1/audio/speech"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.api_key.trim())
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString()))
                .build();
        HttpClient.newHttpClient().sendAsync(pedido, HttpResponse.BodyHandlers.ofByteArray()).thenAccept(respuesta -> {
            if (respuesta.statusCode() != 200) return;
            byte[] audio = respuesta.body();
            jugador.level().getServer().execute(() -> {
                if (FabricLoader.getInstance().isModLoaded("voicechat") && PuenteVoz.hablar(compa, audio)) return;
                reproducir(audio);
            });
        });
    }

    private static void reproducir(byte[] audio) {
        try {
            AudioFormat formato = new AudioFormat(24000f, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(new AudioInputStream(new ByteArrayInputStream(audio), formato, audio.length / 2));
            clip.addLineListener(evento -> {
                if (evento.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.start();
        } catch (Exception error) {
            System.err.println("[companero] No se pudo reproducir la voz: " + error.getMessage());
        }
    }
}
