package com.necropolis.companero;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public final class IA {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    private IA() {}

    public static CompletableFuture<String> preguntar(Config config, String sistema, String texto) {
        String url;
        String modelo;
        switch (String.valueOf(config.proveedor).trim().toLowerCase()) {
            case "openai" -> { url = "https://api.openai.com/v1/chat/completions"; modelo = "gpt-5-mini"; }
            case "gemini" -> { url = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"; modelo = "gemini-3.8-flash"; }
            case "openrouter" -> { url = "https://openrouter.ai/api/v1/chat/completions"; modelo = "openrouter/free"; }
            case "groq" -> { url = "https://api.groq.com/openai/v1/chat/completions"; modelo = "openai/gpt-oss-20b"; }
            default -> { return CompletableFuture.failedFuture(new IllegalArgumentException("Proveedor desconocido: usa groq, gemini, openai u openrouter")); }
        }
        if (config.modelo != null && !config.modelo.isBlank()) modelo = config.modelo.trim();

        JsonArray mensajes = new JsonArray();
        mensajes.add(mensaje("system", sistema));
        mensajes.add(mensaje("user", texto));
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("model", modelo);
        cuerpo.add("messages", mensajes);

        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(40))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.api_key.trim())
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo.toString()))
                .build();

        return HTTP.sendAsync(pedido, HttpResponse.BodyHandlers.ofString()).thenApply(respuesta -> {
            if (respuesta.statusCode() != 200) {
                throw new IllegalStateException("La IA respondió con error " + respuesta.statusCode());
            }
            return JsonParser.parseString(respuesta.body()).getAsJsonObject()
                    .getAsJsonArray("choices").get(0).getAsJsonObject()
                    .getAsJsonObject("message").get("content").getAsString().trim();
        });
    }

    private static JsonObject mensaje(String rol, String contenido) {
        JsonObject objeto = new JsonObject();
        objeto.addProperty("role", rol);
        objeto.addProperty("content", contenido);
        return objeto;
    }
}
