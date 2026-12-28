package com.necropolis.mundo;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Objective;

/** Clases al empezar (kit y mejora permanente) y reputación con los refugiados. */
final class Gente {
    private Gente() {}

    private static final String[] CLASES = {"", "Médico", "Soldado", "Mecánico", "Bombero"};
    private static final String REFUGIADO = "nz_refugiado";

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Gente::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victima, fuente, dano) -> {
            if (victima.entityTags().contains(REFUGIADO) && fuente.getEntity() instanceof ServerPlayer j) {
                reputacion(j, -15);
            }
            return true;
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((muerto, causa) -> {
            if (!(causa.getEntity() instanceof ServerPlayer j)) return;
            if (muerto.entityTags().contains(REFUGIADO)) reputacion(j, -30);
            else if (muerto.entityTags().contains("nz_bandido")) reputacion(j, 5);
            else if (muerto instanceof Enemy) {
                if (ThreadLocalRandom.current().nextInt(5) == 0) reputacion(j, 1);
                // El soldado recupera balas de los infectados.
                if (puntos(j, "nz_clase") == 2 && ThreadLocalRandom.current().nextInt(3) == 0) {
                    como(j, "give @s jeg:pistol_ammo " + (2 + ThreadLocalRandom.current().nextInt(5)));
                }
            }
        });
        UseEntityCallback.EVENT.register((jugador, mundo, mano, quien, golpe) -> {
            if (!quien.entityTags().contains(REFUGIADO)) return InteractionResult.PASS;
            // Siempre se cancela el comercio normal de aldeano.
            if (mano == InteractionHand.MAIN_HAND && jugador instanceof ServerPlayer j) hablar(j, quien);
            return InteractionResult.SUCCESS;
        });
    }

    private static void hablar(ServerPlayer j, Entity quien) {
        int rep = puntos(j, "nz_rep");
        ItemStack mano = j.getMainHandItem();
        if (mano.is(Items.BREAD) || mano.is(Items.APPLE) || mano.is(Items.COOKED_BEEF) || mano.is(Items.GOLDEN_APPLE)) {
            if (!j.isCreative()) mano.shrink(1);
            decir(j, "¡Gracias por la comida! No lo vamos a olvidar.", "green");
            reputacion(j, 8);
            return;
        }
        if (rep <= -30) {
            decir(j, "Contigo no hacemos tratos. ¡Fuera!", "red");
            return;
        }
        boolean amigo = rep >= 40;
        decir(j, "Reputación " + rep + (amigo ? " (amigo: mitad de precio)" : "") + ". Regálame comida para subirla. Se paga con hierro:", "gold");
        oferta(j, 11, "Comida x8", precio(amigo, 2));
        oferta(j, 12, "Cura de la infección", precio(amigo, 6));
        oferta(j, 13, "Balas x24", precio(amigo, 4));
        if (amigo) oferta(j, 14, "Chaleco de hierro", 5);
    }

    private static int precio(boolean amigo, int normal) {
        return amigo ? normal / 2 : normal;
    }

    private static void oferta(ServerPlayer j, int numero, String nombre, int hierro) {
        como(j, "tellraw @s {text:\"  [" + nombre + " - " + hierro + " hierro]\",color:\"aqua\",click_event:{action:\"run_command\",command:\"/trigger nz_elegir set " + numero + "\"}}");
    }

    private static void comprar(ServerPlayer j, int numero) {
        // Solo se compra teniendo un refugiado al lado.
        boolean cerca = !j.level().getEntities(j, j.getBoundingBox().inflate(8), e -> e.entityTags().contains(REFUGIADO)).isEmpty();
        int rep = puntos(j, "nz_rep");
        if (!cerca || rep <= -30) {
            decir(j, "No hay ningún refugiado que te venda ahora.", "red");
            return;
        }
        boolean amigo = rep >= 40;
        if (numero == 14 && !amigo) return;
        int cuesta = numero == 11 ? precio(amigo, 2) : numero == 12 ? precio(amigo, 6) : numero == 13 ? precio(amigo, 4) : 5;
        var inventario = j.getInventory();
        int tiene = 0;
        for (int i = 0; i < inventario.getContainerSize(); i++) {
            if (inventario.getItem(i).is(Items.IRON_INGOT)) tiene += inventario.getItem(i).getCount();
        }
        if (tiene < cuesta) {
            decir(j, "Te falta hierro (" + tiene + "/" + cuesta + ").", "red");
            return;
        }
        como(j, "clear @s minecraft:iron_ingot " + cuesta);
        como(j, switch (numero) {
            case 11 -> "give @s minecraft:bread 8";
            case 12 -> "give @s " + cura(1);
            case 13 -> "give @s jeg:pistol_ammo 24";
            default -> "give @s minecraft:iron_chestplate";
        });
        decir(j, "Trato hecho.", "green");
    }

    private static String cura(int cuantas) {
        return "minecraft:ghast_tear[minecraft:item_name={text:\"Cura\",color:\"green\"},minecraft:custom_data={nz_cura:1b}] " + cuantas;
    }

    private static void reputacion(ServerPlayer j, int cambio) {
        int antes = puntos(j, "nz_rep");
        int ahora = Math.max(-100, Math.min(100, antes + cambio));
        if (antes == ahora) return;
        poner(j, "nz_rep", ahora);
        como(j, "title @s actionbar {text:\"Reputación " + (cambio > 0 ? "+" : "") + cambio + " (" + ahora + ")\",color:\"" + (cambio > 0 ? "green" : "red") + "\"}");
        if (antes > -30 && ahora <= -30) decir(j, "Los refugiados ya no confían en ti: ahora son bandidos.", "dark_red");
    }

    private static void preguntar(ServerPlayer j) {
        decir(j, "Elige tu clase (toca una). Solo se elige una vez:", "gold");
        String[] detalle = {"", "curas y te recuperas solo", "+vida, +golpe y recuperas balas", "rompes más rápido y la pila dura el doble", "no te quemas y corres más"};
        for (int i = 1; i <= 4; i++) {
            como(j, "tellraw @s {text:\"  [" + CLASES[i] + "] \",color:\"aqua\",click_event:{action:\"run_command\",command:\"/trigger nz_elegir set " + i
                    + "\"},extra:[{text:\"" + detalle[i] + "\",color:\"gray\"}]}");
        }
    }

    private static void elegir(ServerPlayer j, int clase) {
        if (puntos(j, "nz_clase") != 0) {
            decir(j, "Ya tienes clase: " + CLASES[puntos(j, "nz_clase")], "gray");
            return;
        }
        poner(j, "nz_clase", clase);
        String[] kit = switch (clase) {
            case 1 -> new String[]{cura(3), "minecraft:golden_apple 2", "minecraft:bread 8"};
            case 2 -> new String[]{"jeg:pistol_ammo 48", "minecraft:iron_chestplate", "minecraft:iron_sword[minecraft:item_model=\"necropolis:o_machete\",minecraft:item_name={text:\"Machete\"}]"};
            case 3 -> new String[]{"minecraft:iron_ingot 16", "minecraft:redstone 16", "minecraft:iron_pickaxe", "minecraft:crafting_table",
                    "minecraft:torch 16", "minecraft:iron_nugget 8[minecraft:item_name={text:\"Alambre de púas\"},minecraft:item_model=\"minecraft:cobweb\",minecraft:custom_data={nz_alambre:1b}]"};
            default -> new String[]{"minecraft:iron_axe[minecraft:item_model=\"necropolis:o_hacha\",minecraft:item_name={text:\"Hacha de bombero\"}]",
                    "minecraft:leather_helmet[minecraft:dyed_color=11546150]", "minecraft:leather_chestplate[minecraft:dyed_color=11546150]", "minecraft:water_bucket"};
        };
        for (String cosa : kit) {
            // La cantidad va después de los componentes en el comando give.
            como(j, "give @s " + cosa.replaceFirst("^(minecraft:iron_nugget) (\\d+)(\\[.*\\])$", "$1$3 $2"));
        }
        decir(j, "Ahora eres " + CLASES[clase] + ".", "green");
    }

    /** La mejora se repone cada segundo, así sigue después de morir. */
    private static void mejora(ServerPlayer j, int clase, int t) {
        switch (clase) {
            case 1 -> {
                if (t % 80 == 0 && j.getHealth() < j.getMaxHealth()) j.heal(1.0f);
                if (t % 100 == 0 && puntos(j, "nz_inf") > 0) poner(j, "nz_inf", puntos(j, "nz_inf") - 1);
                if (t % 80 == 0) for (LivingEntity amigo : j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(5),
                        e -> e != j && e.getType().toString().contains("superviviente"))) amigo.heal(1.0f);
            }
            case 2 -> {
                como(j, "attribute @s minecraft:max_health modifier add necropolis:clase 4 add_value");
                como(j, "attribute @s minecraft:attack_damage modifier add necropolis:clase 0.25 add_multiplied_base");
            }
            case 3 -> como(j, "attribute @s minecraft:block_break_speed modifier add necropolis:clase 0.4 add_multiplied_base");
            case 4 -> {
                como(j, "effect give @s minecraft:fire_resistance 3 0 true");
                como(j, "attribute @s minecraft:movement_speed modifier add necropolis:clase 0.12 add_multiplied_base");
            }
            default -> { }
        }
    }

    private static void tick(MinecraftServer s) {
        int t = s.getTickCount();
        if (t % 20 != 0) return;
        if (s.getScoreboard().getObjective("nz_elegir") == null) {
            cmd(s, "scoreboard objectives add nz_elegir trigger");
            cmd(s, "scoreboard objectives add nz_clase dummy");
            cmd(s, "scoreboard objectives add nz_rep dummy");
        }
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            int pedido = puntos(j, "nz_elegir");
            if (pedido != 0) {
                poner(j, "nz_elegir", 0);
                if (pedido >= 1 && pedido <= 4) elegir(j, pedido);
                else if (pedido >= 11 && pedido <= 14) comprar(j, pedido);
                else if (pedido == 21 || pedido == 22) Base.responder(j, pedido);
            }
            cmd(s, "scoreboard players enable " + j.getStringUUID() + " nz_elegir");
            int clase = puntos(j, "nz_clase");
            if (clase == 0) {
                if (t % 1200 == 100 || j.tickCount >= 100 && j.tickCount < 120) preguntar(j);
            } else mejora(j, clase, t);
            // Con mala fama, los refugiados cercanos se vuelven bandidos.
            if (puntos(j, "nz_rep") <= -30) {
                for (Entity r : j.level().getEntities(j, j.getBoundingBox().inflate(16), e -> e.entityTags().contains(REFUGIADO))) {
                    cmd(s, "execute at " + r.getStringUUID() + " run summon minecraft:pillager ~ ~ ~ {Tags:[\"nz_bandido\"],CustomName:\"Bandido\",equipment:{mainhand:{id:\"minecraft:crossbow\",count:1}}}");
                    r.discard();
                }
            }
        }
    }

    private static int puntos(ServerPlayer j, String objetivo) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o == null) return 0;
        var valor = tablero.getPlayerScoreInfo(j, o);
        return valor == null ? 0 : valor.value();
    }

    private static void poner(ServerPlayer j, String objetivo, int valor) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o != null) tablero.getOrCreatePlayerScore(j, o).set(valor);
    }

    private static void decir(ServerPlayer j, String texto, String color) {
        como(j, "tellraw @s {text:\"" + texto + "\",color:\"" + color + "\"}");
    }

    private static void como(ServerPlayer j, String orden) {
        cmd(j.level().getServer(), "execute as " + j.getStringUUID() + " at @s run " + orden);
    }

    private static void cmd(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
