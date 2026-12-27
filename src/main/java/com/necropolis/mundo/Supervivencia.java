package com.necropolis.mundo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;

/** Sed, frío, comida que se pudre, máscara, pilas, cura, música de persecución, sangre y luces que parpadean. */
final class Supervivencia {
    private Supervivencia() {}

    private static final int PILA_LLENA = 600;
    private static final Map<UUID, Integer> musica = new HashMap<>();
    private static final Map<UUID, BlockPos> huella = new HashMap<>();

    private record Apagada(ServerLevel mundo, BlockPos donde, BlockState estado, int hasta) {}

    private static final List<Apagada> apagadas = new ArrayList<>();

    static void registrar() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(Sed.TIPO, Sed.CODEC);
        ServerTickEvents.END_SERVER_TICK.register(Supervivencia::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> encender(Integer.MAX_VALUE));
        ServerLivingEntityEvents.AFTER_DEATH.register((muerto, causa) -> {
            if (muerto instanceof Enemy && muerto.level() instanceof ServerLevel mundo) {
                mancha(mundo.getServer(), muerto, 1.1f);
            }
        });
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            ItemStack pila = jugador.getItemInHand(mano);
            boolean cura = marcado(pila, "nz_cura"), pilas = marcado(pila, "nz_pilas");
            if (!cura && !pilas) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer s) {
                MinecraftServer servidor = s.level().getServer();
                if (cura) {
                    poner(servidor, s, "nz_inf", 0);
                    como(s, "effect clear @s minecraft:wither");
                    como(s, "effect clear @s minecraft:nausea");
                    como(s, "playsound minecraft:entity.zombie_villager.converted player @s ~ ~ ~ 0.6 1.4");
                    aviso(s, "Estás curado de la infección", "green");
                } else {
                    poner(servidor, s, "nz_pila", PILA_LLENA);
                    como(s, "playsound minecraft:item.armor.equip_iron player @s ~ ~ ~ 0.8 1.6");
                    aviso(s, "Linterna recargada", "yellow");
                }
                if (!s.isCreative()) pila.shrink(1);
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static void tick(MinecraftServer servidor) {
        int t = servidor.getTickCount();
        encender(t);
        boolean rapido = Boolean.getBoolean("nz.rapido");
        if (t % (rapido ? 100 : 1200) == 0) {
            comando(servidor, "kill @e[tag=nz_vieja]");
            comando(servidor, "tag @e[tag=nz_sangre] add nz_vieja");
            comando(servidor, "tag @e[tag=nz_ave] add nz_vieja");
        }
        for (ServerPlayer j : servidor.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            boolean vivo = !j.isCreative();
            boolean duro = leer(servidor, j, "#duro", "nz_op", 1) == 1;
            if (t % 20 == 0) {
                linterna(servidor, j, vivo);
                persecucion(j, t);
                if (vivo && duro) {
                    sed(servidor, j, t, rapido);
                    frio(j);
                }
                hud(servidor, j);
                if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(j, Sed.TIPO)) {
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(j, new Sed(vivo && duro ? valor(servidor, j, "nz_sed", 100) : -1));
                }
            }
            if (vivo && duro && t % (rapido ? 60 : 6000) == 0) pudrir(j);
            if (t % 8 == 0 && j.getHealth() <= 8 && j.onGround() && vivo) huellas(servidor, j);
            if (t % 200 == 0 && ThreadLocalRandom.current().nextInt(rapido ? 1 : 3) == 0) como(j, "function necropolis:ave/posar");
            if (t % 60 == 0 && ThreadLocalRandom.current().nextInt(rapido ? 1 : 6) == 0) parpadear((ServerLevel) j.level(), j.blockPosition(), t);
        }
    }

    // ---------- Sed ----------
    private static void sed(MinecraftServer s, ServerPlayer j, int t, boolean rapido) {
        int sed = valor(s, j, "nz_sed", 100);
        int agua = valor(s, j, "nz_bebio", 0), leche = valor(s, j, "nz_leche", 0);
        if (agua > 0 || leche > 0) {
            sed = Math.min(100, sed + 40 * (agua + leche));
            poner(s, j, "nz_bebio", 0);
            poner(s, j, "nz_leche", 0);
        } else if (t % (rapido ? 20 : 240) == 0) {
            sed = Math.max(0, sed - 1); // 100 puntos duran unos 20 minutos
        }
        poner(s, j, "nz_sed", sed);
        if (sed == 0) como(j, "damage @s 1 minecraft:dry_out");
        else if (sed < 20) como(j, "effect give @s minecraft:slowness 3 0 true");
    }

    // ---------- Frío ----------
    private static void frio(ServerPlayer j) {
        ServerLevel mundo = (ServerLevel) j.level();
        BlockPos p = j.blockPosition();
        boolean helado = mundo.getBiome(p).value().getBaseTemperature() < 0.2f;
        if (!(helado || mundo.isDarkOutside()) || !mundo.canSeeSky(p.above())) return;
        if (j.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE)) return;
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-4, -2, -4), p.offset(4, 2, 4))) {
            if (mundo.getBlockState(q).is(Blocks.CAMPFIRE)) return;
        }
        if (!helado) return; // de noche solo se avisa en zonas heladas
        como(j, "effect give @s minecraft:slowness 3 0 true");
        aviso(j, "Tienes frío: usa una túnica de cuero o acércate a una fogata", "aqua");
    }

    // ---------- Comida ----------
    private static void pudrir(ServerPlayer j) {
        var inventario = j.getInventory();
        int podridas = 0;
        for (int i = 0; i < inventario.getContainerSize() && podridas < 2; i++) {
            ItemStack pila = inventario.getItem(i);
            if (!(pila.is(Items.BREAD) || pila.is(Items.APPLE) || pila.is(Items.BEEF) || pila.is(Items.PORKCHOP)
                    || pila.is(Items.CHICKEN) || pila.is(Items.COOKED_BEEF) || pila.is(Items.COOKED_PORKCHOP)
                    || pila.is(Items.COOKED_CHICKEN) || pila.is(Items.CARROT) || pila.is(Items.MELON_SLICE))) continue;
            if (ThreadLocalRandom.current().nextInt(3) != 0 && !Boolean.getBoolean("nz.rapido")) continue;
            pila.shrink(1);
            ItemStack mala = new ItemStack(Items.ROTTEN_FLESH);
            mala.set(DataComponents.CUSTOM_NAME, Component.literal("Comida podrida"));
            if (!inventario.add(mala)) j.spawnAtLocation((ServerLevel) j.level(), mala);
            podridas++;
        }
        if (podridas > 0) aviso(j, "Parte de tu comida se pudrió", "gold");
    }

    // ---------- Linterna ----------
    private static void linterna(MinecraftServer s, ServerPlayer j, boolean vivo) {
        if (!vivo || !j.entityTags().contains("nz_lamp")) return;
        if (!marcado(j.getMainHandItem(), "nz_linterna") && !marcado(j.getOffhandItem(), "nz_linterna")) return;
        // Al mecánico le dura el doble.
        if (valor(s, j, "nz_clase", 0) == 3 && s.getTickCount() % 40 == 0) return;
        int pila = Math.max(0, valor(s, j, "nz_pila", PILA_LLENA) - 1); // una pila dura 10 minutos
        poner(s, j, "nz_pila", pila);
        if (pila == 0) {
            j.removeTag("nz_lamp");
            aviso(j, "La linterna se quedó sin pilas", "red");
        }
    }

    private static void hud(MinecraftServer s, ServerPlayer j, boolean conSed) {
        String texto = "";
        barraSed(s, j, conSed);
        if (j.entityTags().contains("nz_lamp")) texto += "🔦 Pila " + valor(s, j, "nz_pila", PILA_LLENA) * 100 / PILA_LLENA + "%";
        // La infección ya usa esta barra: tiene prioridad.
        if (!texto.isEmpty() && valor(s, j, "nz_inf", 0) == 0) aviso(j, texto.trim(), "white");
    }

    /** Barra azul arriba de la pantalla, siempre visible en supervivencia. */
    private static void barraSed(MinecraftServer s, ServerPlayer j, boolean visible) {
        String barra = "necropolis:sed_" + j.getStringUUID();
        if (!visible) {
            comando(s, "bossbar set " + barra + " visible false");
            return;
        }
        int sed = valor(s, j, "nz_sed", 100);
        comando(s, "bossbar add " + barra + " \"Sed\"");
        comando(s, "bossbar set " + barra + " players " + j.getStringUUID());
        comando(s, "bossbar set " + barra + " style notched_10");
        comando(s, "bossbar set " + barra + " color " + (sed < 20 ? "red" : "blue"));
        comando(s, "bossbar set " + barra + " name \"Sed " + sed + "%\"");
        comando(s, "bossbar set " + barra + " value " + sed);
        comando(s, "bossbar set " + barra + " visible true");
    }

    // ---------- Persecución ----------
    private static void persecucion(ServerPlayer j, int t) {
        int cazando = j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(16),
                m -> m instanceof Enemy && m.getTarget() == j).size();
        Integer desde = musica.get(j.getUUID());
        if (cazando >= 3 && (desde == null || t - desde > 2400)) {
            como(j, "playsound minecraft:music_disc.pigstep record @s ~ ~ ~ 0.5 1.1");
            musica.put(j.getUUID(), t);
        } else if (cazando == 0 && desde != null) {
            como(j, "stopsound @s record minecraft:music_disc.pigstep");
            musica.remove(j.getUUID());
        }
    }

    // ---------- Sangre ----------
    private static void mancha(MinecraftServer s, net.minecraft.world.entity.Entity quien, float lado) {
        float medio = -lado / 2;
        comando(s, "execute in " + quien.level().dimension().identifier() + " run summon minecraft:block_display " + quien.getX() + " "
                + (Math.floor(quien.getY()) + 0.01) + " " + quien.getZ() + " {Tags:[\"nz_sangre\"],"
                + "block_state:{Name:\"minecraft:red_nether_bricks\"},transformation:{translation:[" + medio + "f,0f," + medio
                + "f],scale:[" + lado + "f,0.015f," + lado + "f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f]}}");
    }

    private static void huellas(MinecraftServer s, ServerPlayer j) {
        BlockPos antes = huella.get(j.getUUID());
        if (antes != null && antes.distSqr(j.blockPosition()) < 4) return;
        huella.put(j.getUUID(), j.blockPosition());
        mancha(s, j, 0.25f);
    }

    // ---------- Luces ----------
    private static void parpadear(ServerLevel mundo, BlockPos centro, int t) {
        List<BlockPos> luces = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-10, -3, -10), centro.offset(10, 6, 10))) {
            if (apagado(mundo.getBlockState(p)) != null) luces.add(p.immutable());
        }
        for (int i = 0; i < 3 && !luces.isEmpty(); i++) {
            BlockPos p = luces.remove(ThreadLocalRandom.current().nextInt(luces.size()));
            BlockState estado = mundo.getBlockState(p);
            apagadas.add(new Apagada(mundo, p, estado, t + 4 + ThreadLocalRandom.current().nextInt(12)));
            mundo.setBlock(p, apagado(estado), Block.UPDATE_CLIENTS);
        }
    }

    private static BlockState apagado(BlockState e) {
        if (e.is(Blocks.SEA_LANTERN)) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
        if (e.is(Blocks.SHROOMLIGHT)) return Blocks.DYED_TERRACOTTA.orange().defaultBlockState();
        if (e.is(Blocks.OCHRE_FROGLIGHT) || e.is(Blocks.PEARLESCENT_FROGLIGHT) || e.is(Blocks.VERDANT_FROGLIGHT)) {
            return Blocks.SMOOTH_STONE.defaultBlockState();
        }
        if (e.is(Blocks.REDSTONE_LAMP) && e.getValue(RedstoneLampBlock.LIT)) return e.setValue(RedstoneLampBlock.LIT, false);
        return null;
    }

    private static void encender(int t) {
        apagadas.removeIf(a -> {
            if (t < a.hasta()) return false;
            a.mundo().setBlock(a.donde(), a.estado(), Block.UPDATE_CLIENTS);
            return true;
        });
    }

    // ---------- Ayudas ----------
    private static boolean marcado(ItemStack pila, String clave) {
        CustomData datos = pila.get(DataComponents.CUSTOM_DATA);
        return datos != null && datos.copyTag().contains(clave);
    }

    private static int leer(MinecraftServer s, ScoreHolder quien, String nombre, String objetivo, int siNo) {
        Objective o = s.getScoreboard().getObjective(objetivo);
        if (o == null) return siNo;
        var puntos = s.getScoreboard().getPlayerScoreInfo(ScoreHolder.forNameOnly(nombre), o);
        return puntos == null ? siNo : puntos.value();
    }

    private static int valor(MinecraftServer s, ServerPlayer j, String objetivo, int siNo) {
        Objective o = s.getScoreboard().getObjective(objetivo);
        if (o == null) return siNo;
        var puntos = s.getScoreboard().getPlayerScoreInfo(j, o);
        return puntos == null ? siNo : puntos.value();
    }

    private static void poner(MinecraftServer s, ServerPlayer j, String objetivo, int valor) {
        Objective o = s.getScoreboard().getObjective(objetivo);
        if (o != null) s.getScoreboard().getOrCreatePlayerScore(j, o).set(valor);
    }

    private static void aviso(ServerPlayer j, String texto, String color) {
        como(j, "title @s actionbar {text:\"" + texto + "\",color:\"" + color + "\"}");
    }

    private static void como(ServerPlayer j, String orden) {
        comando(j.level().getServer(), "execute as " + j.getStringUUID() + " at @s run " + orden);
    }

    private static void comando(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
