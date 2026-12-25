package com.necropolis.mundo;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import org.slf4j.LoggerFactory;

/** Mete armas y munición del mod JEG en los cofres, solo si el mod está instalado. */
final class Armas {
    private static final List<String> COFRES = List.of("necropolis:botin", "minecraft:chests/abandoned_mineshaft",
            "minecraft:chests/village/village_weaponsmith", "minecraft:chests/village/village_plains_house");

    static void registrar() {
        LootTableEvents.MODIFY.register((clave, tabla, origen, registros) -> {
            if (!COFRES.contains(clave.identifier().toString())) return;
            var contexto = registros.createSerializationContext(JsonOps.INSTANCE);
            for (String json : new String[]{ grupo(1.0, 2, 2, "minecraft", "nether_star:1"), grupo(0.0, 1, 1, "minecraft", "dragon_egg:1"),
                    // Munición: en 6 de cada 10 cofres.
                    grupo(0.6, 12, 30, "jeg", "pistol_ammo:6", "rifle_ammo:4", "shotgun_shell:4", "handmade_shell:3", "small_shell:2"),
                    // Cargadores y apoyo: 3 de cada 10.
                    grupo(0.3, 1, 1, "jeg", "pistol_magazine:4", "rifle_magazine:3", "smg_magazine:3", "shotgun_magazine:2",
                            "repair_kit:2", "grenade:2", "bulletproof_vest_i:1", "bulletproof_helmet_i:1"),
                    // Un arma: 1 de cada 4.
                    grupo(0.25, 1, 1, "jeg", "semi_auto_pistol:6", "revolver:5", "combat_pistol:4", "waterpipe_shotgun:4",
                            "double_barrel_shotgun:3", "pump_shotgun:2", "custom_smg:3", "semi_auto_rifle:2", "assault_rifle:1", "bolt_action_rifle:1")}) {
                if (json == null) continue;
                LootPool.CODEC.parse(contexto, JsonParser.parseString(json))
                        .resultOrPartial(error -> LoggerFactory.getLogger("necropolis").error("Botín de armas: {}", error))
                        .ifPresent(tabla::pool);
            }
        });
    }

    static String grupo(double probabilidad, int min, int max, String mod, String... cosas) {
        List<String> entradas = new ArrayList<>();
        for (String cosa : cosas) {
            String[] partes = cosa.split(":");
            if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(mod, partes[0])).isEmpty()) continue;
            String cantidad = max > 1 ? ",\"modifier\":{\"type\":\"minecraft:set_count\",\"count\":{\"type\":\"minecraft:uniform\",\"min\":" + min + ",\"max\":" + max + "}}" : "";
            entradas.add("{\"type\":\"minecraft:item\",\"name\":\"" + mod + ":" + partes[0] + "\",\"weight\":" + partes[1] + cantidad + "}");
        }
        if (entradas.isEmpty()) return null;
        return "{\"rolls\":1,\"condition\":{\"type\":\"minecraft:random_chance\",\"chance\":" + probabilidad + "},\"entries\":[" + String.join(",", entradas) + "]}";
    }
}
