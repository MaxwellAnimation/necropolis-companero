package com.necropolis.mundo;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Al empezar un mundo, el jugador recibe una pistola de combate con munición (si el mod de armas está instalado). */
final class Inicio {
    private Inicio() {}

    static void registrar() {
        ServerPlayConnectionEvents.JOIN.register((manejador, emisor, servidor) -> {
            ServerPlayer jugador = manejador.getPlayer();
            if (jugador.getTags().contains("nz_arma_inicial")) return;
            if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("jeg", "combat_pistol")).isEmpty()) return;
            jugador.addTag("nz_arma_inicial");
            String yo = jugador.getStringUUID();
            var comandos = servidor.getCommands();
            var fuente = servidor.createCommandSourceStack().withSuppressedOutput();
            String llenos = "jeg:pistol_magazine[jeg:magazine_ammo_item=\"jeg:pistol_ammo\",jeg:magazine_ammo_count=12]";
            for (String orden : new String[]{
                    "give " + yo + " jeg:combat_pistol",
                    "give " + yo + " " + llenos + " 2",
                    "give " + yo + " jeg:pistol_magazine",
                    "give " + yo + " jeg:pistol_ammo " + (26 + ThreadLocalRandom.current().nextInt(27))}) {
                comandos.performPrefixedCommand(fuente, orden);
            }
        });
    }
}
