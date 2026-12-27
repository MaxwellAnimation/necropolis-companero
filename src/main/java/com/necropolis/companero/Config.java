package com.necropolis.companero;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public boolean activado = true;
    public boolean eventos = true;
    public boolean infeccion = true;
    public boolean gusano = true;
    public boolean trenes = true;
    public boolean aldeanos = true;
    public String proveedor = "groq";
    public String api_key = "";
    public String modelo = "";
    public boolean control_ia = true;
    public int segundos_ia = 10;
    public String nombre = "Compa";
    public boolean voz = true;
    public String api_key_voz = "";

    private static Path archivo() {
        return FabricLoader.getInstance().getConfigDir().resolve("necropolis_companero.json");
    }

    public static Config leer() {
        try {
            if (!Files.exists(archivo())) new Config().guardar();
            Config leida = new Gson().fromJson(Files.readString(archivo()), Config.class);
            return leida != null ? leida : new Config();
        } catch (IOException | RuntimeException error) {
            return new Config();
        }
    }

    public void guardar() {
        try {
            Files.writeString(archivo(), new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (IOException error) {
            System.err.println("[companero] No se pudo guardar la configuracion: " + error.getMessage());
        }
    }

    public String nombreLimpio() {
        return nombre == null || nombre.isBlank() ? "Compa" : nombre.trim();
    }
}
