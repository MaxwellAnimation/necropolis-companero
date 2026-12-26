package com.necropolis.mundo;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Kit inicial (solo con el mod de armas): pistola de combate, 2 cargadores llenos, 1 vacío y munición suelta.
 * Los objetos se crean directamente y se entregan cuando el jugador ya está dentro del mundo.
 */
final class Inicio {
    private Inicio() {}

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(servidor -> {
            for (ServerPlayer jugador : servidor.getPlayerList().getPlayers()) {
                if (jugador.tickCount < 40 || !jugador.isAlive()) continue;
                Item pistola = objeto("combat_pistol"), cargador = objeto("pistol_magazine"), balas = objeto("pistol_ammo");
                if (pistola == null || cargador == null || balas == null) return;
                if (!jugador.addTag("nz_kit_armas")) continue;
                if (!jugador.getInventory().hasAnyMatching(pila -> pila.getItem() == pistola)) dar(jugador, new ItemStack(pistola));
                for (int i = 0; i < 2; i++) {
                    ItemStack lleno = new ItemStack(cargador);
                    poner(lleno, "magazine_ammo_item", "jeg:pistol_ammo");
                    poner(lleno, "magazine_ammo_count", 12);
                    dar(jugador, lleno);
                }
                dar(jugador, new ItemStack(cargador));
                dar(jugador, new ItemStack(balas, 26 + ThreadLocalRandom.current().nextInt(27)));
            }
        });
    }

    private static Item objeto(String nombre) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("jeg", nombre)).orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static <T> void poner(ItemStack pila, String componente, T valor) {
        BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(Identifier.fromNamespaceAndPath("jeg", componente))
                .ifPresent(tipo -> pila.set((DataComponentType<T>) tipo, valor));
    }

    private static void dar(ServerPlayer jugador, ItemStack pila) {
        if (!jugador.getInventory().add(pila)) jugador.spawnAtLocation((net.minecraft.server.level.ServerLevel) jugador.level(), pila);
    }
}
