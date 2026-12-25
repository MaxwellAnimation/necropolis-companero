package com.necropolis.mundo;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Mete armas y munición del mod JEG en los cofres, solo si el mod está instalado. */
final class Armas {
    private static final String[] COFRES = {"necropolis:botin", "minecraft:chests/abandoned_mineshaft",
            "minecraft:chests/village/village_weaponsmith", "minecraft:chests/village/village_plains_house"};

    static void registrar() {
        LootTableEvents.MODIFY.register((clave, tabla, origen, registros) -> {
            String id = clave.identifier().toString();
            for (String cofre : COFRES) {
                if (!cofre.equals(id)) continue;
                // Munición: en 6 de cada 10 cofres.
                tabla.withPool(grupo(0.6f, 12, 30, "pistol_ammo:6", "rifle_ammo:4", "shotgun_shell:4", "handmade_shell:3", "small_shell:2"));
                // Cargadores y apoyo: 3 de cada 10.
                tabla.withPool(grupo(0.3f, 1, 1, "pistol_magazine:4", "rifle_magazine:3", "smg_magazine:3", "shotgun_magazine:2",
                        "repair_kit:2", "grenade:2", "bulletproof_vest_i:1", "bulletproof_helmet_i:1"));
                // Un arma: 1 de cada 4.
                tabla.withPool(grupo(0.25f, 1, 1, "semi_auto_pistol:6", "revolver:5", "combat_pistol:4", "waterpipe_shotgun:4",
                        "double_barrel_shotgun:3", "pump_shotgun:2", "custom_smg:3", "semi_auto_rifle:2", "assault_rifle:1", "bolt_action_rifle:1"));
            }
        });
    }

    private static LootPool.Builder grupo(float probabilidad, int min, int max, String... cosas) {
        LootPool.Builder grupo = LootPool.lootPool().setRolls(UniformGenerator.between(1, 1))
                .when(LootItemRandomChanceCondition.randomChance(probabilidad));
        for (String cosa : cosas) {
            String[] partes = cosa.split(":");
            Item item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("jeg", partes[0])).orElse(null);
            if (item == null) continue;
            var entrada = LootItem.lootTableItem(item).setWeight(Integer.parseInt(partes[1]));
            if (max > 1) entrada.apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
            grupo.add(entrada);
        }
        return grupo;
    }
}
