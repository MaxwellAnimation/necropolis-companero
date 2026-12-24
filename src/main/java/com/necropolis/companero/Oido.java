package com.necropolis.companero;

import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.TargetDataLine;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Graba el micrófono mientras se mantiene la tecla y lo convierte en texto. */
final class Oido {
    private static final AudioFormat FORMATO = new AudioFormat(16000f, 16, 1, true, false);
    private static volatile boolean grabando;

    private Oido() {}

    static void tecla(Minecraft juego, boolean presionada) {
        if (presionada && !grabando) empezar(juego);
        else if (!presionada) grabando = false;
    }

    private static void empezar(Minecraft juego) {
        Config config = Config.leer();
        if (!config.activado || juego.player == null) return;
        grabando = true;
        aviso(juego, "Grabando... suelta la tecla para enviar");
        Thread hilo = new Thread(() -> {
            try (TargetDataLine micro = AudioSystem.getTargetDataLine(FORMATO)) {
                micro.open(FORMATO);
                micro.start();
                ByteArrayOutputStream datos = new ByteArrayOutputStream();
                byte[] bloque = new byte[3200];
                while (grabando && datos.size() < 16000 * 2 * 20) {
                    int leidos = micro.read(bloque, 0, bloque.length);
                    datos.write(bloque, 0, leidos);
                }
                micro.stop();
                if (datos.size() > 8000) enviar(juego, config, datos.toByteArray());
            } catch (Exception error) {
                grabando = false;
                juego.execute(() -> aviso(juego, "No pude usar el micrófono: " + error.getMessage()));
            }
        }, "companero-microfono");
        hilo.setDaemon(true);
        hilo.start();
    }

    private static void enviar(Minecraft juego, Config config, byte[] pcm) throws Exception {
        boolean openai = "openai".equalsIgnoreCase(String.valueOf(config.proveedor).trim());
        boolean groq = "groq".equalsIgnoreCase(String.valueOf(config.proveedor).trim());
        String clave = config.api_key_voz != null && !config.api_key_voz.isBlank() ? config.api_key_voz
                : (openai || groq ? config.api_key : "");
        if (clave.isBlank()) {
            juego.execute(() -> aviso(juego, "Para hablar necesitas una clave de Groq en 'Clave de voz'"));
            return;
        }
        boolean usarOpenai = openai && (config.api_key_voz == null || config.api_key_voz.isBlank());
        String url = usarOpenai ? "https://api.openai.com/v1/audio/transcriptions"
                : "https://api.groq.com/openai/v1/audio/transcriptions";
        String modelo = usarOpenai ? "whisper-1" : "whisper-large-v3-turbo";

        ByteArrayOutputStream wav = new ByteArrayOutputStream();
        AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(pcm), FORMATO, pcm.length / 2),
                AudioFileFormat.Type.WAVE, wav);
        String limite = "----companero" + System.nanoTime();
        String inicio = "--" + limite + "\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\n" + modelo
                + "\r\n--" + limite + "\r\nContent-Disposition: form-data; name=\"language\"\r\n\r\nes"
                + "\r\n--" + limite + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"voz.wav\""
                + "\r\nContent-Type: audio/wav\r\n\r\n";
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + clave.trim())
                .header("Content-Type", "multipart/form-data; boundary=" + limite)
                .POST(HttpRequest.BodyPublishers.ofByteArrays(List.of(
                        inicio.getBytes(StandardCharsets.UTF_8), wav.toByteArray(),
                        ("\r\n--" + limite + "--\r\n").getBytes(StandardCharsets.UTF_8))))
                .build();
        HttpResponse<String> respuesta = HttpClient.newHttpClient().send(pedido, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() != 200) {
            juego.execute(() -> aviso(juego, "Error de voz " + respuesta.statusCode()));
            return;
        }
        String texto = JsonParser.parseString(respuesta.body()).getAsJsonObject().get("text").getAsString().trim();
        if (texto.isEmpty()) return;
        String mensaje = config.nombreLimpio() + ", " + texto;
        String corto = mensaje.length() > 250 ? mensaje.substring(0, 250) : mensaje;
        juego.execute(() -> {
            if (juego.player != null) juego.player.connection.sendChat(corto);
        });
    }

    private static void aviso(Minecraft juego, String texto) {
        if (juego.player != null) juego.player.sendOverlayMessage(Component.literal(texto));
    }
}
