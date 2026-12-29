package com.necropolis.mundo;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.slf4j.LoggerFactory;

public class Mundo implements ModInitializer {
    @Override
    public void onInitialize() {
        Armas.registrar();
        Inicio.registrar();
        Vias.registrar();
        Supervivencia.registrar();
        Contenido.registrar();
        Gente.registrar();
        Bestias.registrar();
        Base.registrar();
        Dias.registrar();
        Musica.registrar();
        CommandRegistrationCallback.EVENT.register((despacho, acceso, entorno) -> despacho.register(
                Commands.literal("nz_zona").then(Commands.argument("x", IntegerArgumentType.integer())
                        .then(Commands.argument("z", IntegerArgumentType.integer()).executes(c ->
                                zona(c.getSource(), IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")))))));
    }

    /** Lo usa la generación: anota la zona de la celda y le pone su bioma. */
    private static int zona(CommandSourceStack fuente, int x, int z) {
        Paisaje.Zona zona = Paisaje.zona(fuente.getServer().overworld().getSeed(), x, z);
        var comandos = fuente.getServer().getCommands();
        var servidor = fuente.withSuppressedOutput();
        comandos.performPrefixedCommand(servidor, "scoreboard players set #zona nz_var " + zona.ordinal());
        for (int y = 56; y < 112; y += 8) {
            comandos.performPrefixedCommand(servidor, "fillbiome " + x + " " + y + " " + z + " " + (x + 63) + " " + (y + 7) + " " + (z + 63) + " minecraft:" + zona.bioma);
        }
        LoggerFactory.getLogger("necropolis").info("Zona {} en {} {}", zona, x, z);
        return zona.ordinal();
    }
}
