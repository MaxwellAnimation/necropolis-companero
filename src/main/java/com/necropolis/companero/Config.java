package com.necropolis.companero;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public String proveedor = "groq";
    public String api_key = "";
    public String modelo = "";
    public String nombre = "Compa";

    public static Config leer() {
        Path archivo = FabricLoader.getInstance().getConfigDir().resolve("necropolis_companero.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (!Files.exists(archivo)) {
                Files.writeString(archivo, gson.toJson(new Config()));
            }
            Config leida = gson.fromJson(Files.readString(archivo), Config.class);
            return leida != null ? leida : new Config();
        } catch (IOException | RuntimeException error) {
            return new Config();
        }
    }
}
