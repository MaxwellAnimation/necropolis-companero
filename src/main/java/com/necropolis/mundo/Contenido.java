package com.necropolis.mundo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Zombi ciego y divisible, jefes por fases, alambre, ascensores, mapa, incendios, temblores y logros. */
final class Contenido {
    private Contenido() {}

    private static final Map<UUID, Vec3> antes = new HashMap<>();
    private static final Map<UUID, Integer> muertes = new HashMap<>();

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Contenido::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register((muerto, causa) -> {
            var servidor = muerto.level().getServer();
            if (servidor == null) return;
            if (muerto.entityTags().contains("nz_divide")) {
                for (int i = 0; i < 2; i++) {
                    cmd(servidor, "execute in " + dimension(muerto) + " run summon minecraft:zombie " + (muerto.getX() + i - 0.5) + " " + muerto.getY() + " " + muerto.getZ()
                            + " {Tags:[\"nz_listo\",\"nz_mitad\"],CustomName:\"Mitad\",attributes:[{id:\"minecraft:scale\",base:0.6},{id:\"minecraft:max_health\",base:8}],Health:8f}");
                }
            }
            if (muerto.entityTags().contains("nz_jefe")) cmd(servidor, "bossbar remove necropolis:jefe");
            if (causa.getEntity() instanceof ServerPlayer j && muerto instanceof Mob) {
                if (muerto.entityTags().contains("nz_bandido")) logro(j, "bandido");
                else {
                    logro(j, "primer_zombi");
                    if (muertes.merge(j.getUUID(), 1, Integer::sum) >= 100) logro(j, "cazador");
                }
                if (muerto.entityTags().contains("nz_jefe")) logro(j, "jefe");
            }
        });
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            if (!marcado(jugador.getItemInHand(mano), "nz_mapa")) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) mapa(j);
            return InteractionResult.SUCCESS;
        });
        UseBlockCallback.EVENT.register((jugador, mundo, mano, golpe) -> {
            ItemStack pila = jugador.getItemInHand(mano);
            boolean alambre = marcado(pila, "nz_alambre");
            BlockPos p = golpe.getBlockPos();
            if (alambre) {
                BlockPos sitio = p.relative(golpe.getDirection());
                if (!mundo.getBlockState(sitio).canBeReplaced()) return InteractionResult.FAIL;
                if (jugador instanceof ServerPlayer j) {
                    mundo.setBlockAndUpdate(sitio, Blocks.COBWEB.defaultBlockState());
                    como(j, "summon minecraft:marker " + (sitio.getX() + 0.5) + " " + sitio.getY() + " " + (sitio.getZ() + 0.5) + " {Tags:[\"nz_alambre\"]}");
                    if (!j.isCreative()) pila.shrink(1);
                }
                return InteractionResult.SUCCESS;
            }
            // Ascensor: piedra imán. Sube a la siguiente; si no hay, baja a la anterior.
            if (!mundo.getBlockState(p).is(Blocks.LODESTONE) || !pila.isEmpty()) return InteractionResult.PASS;
            BlockPos destino = piso(mundo, p, jugador.isShiftKeyDown() ? -1 : 1);
            if (destino == null) destino = piso(mundo, p, jugador.isShiftKeyDown() ? 1 : -1);
            if (destino == null) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) {
                como(j, "tp @s " + (destino.getX() + 0.5) + " " + (destino.getY() + 1) + " " + (destino.getZ() + 0.5));
                como(j, "playsound minecraft:block.piston.extend block @a ~ ~ ~ 0.7 1.4");
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static BlockPos piso(net.minecraft.world.level.Level mundo, BlockPos desde, int paso) {
        for (int i = 2; i <= 24; i++) {
            BlockPos q = desde.above(i * paso);
            if (mundo.getBlockState(q).is(Blocks.LODESTONE)) return q;
        }
        return null;
    }

    /** Hay entrada de metro cada 384 bloques en x y cada 64 en z. */
    private static void mapa(ServerPlayer j) {
        int x = Math.floorDiv(j.getBlockX() - 16 + 192, 384) * 384 + 16;
        int z = Math.floorDiv(j.getBlockZ() - 8 + 32, 64) * 64 + 8;
        int dx = x - j.getBlockX(), dz = z - j.getBlockZ();
        String texto = "Estación más cercana: x " + x + ", z " + z + "  (" + Math.abs(dx) + " al " + (dx > 0 ? "este" : "oeste")
                + ", " + Math.abs(dz) + " al " + (dz > 0 ? "sur" : "norte") + ")";
        como(j, "title @s actionbar {text:\"" + texto + "\",color:\"aqua\"}");
        como(j, "tellraw @s {text:\"" + texto + "\",color:\"aqua\"}");
    }

    private static void tick(MinecraftServer s) {
        int t = s.getTickCount();
        if (t % 10 != 0) return;
        cmd(s, "execute at @e[type=minecraft:marker,tag=nz_alambre] if block ~ ~ ~ minecraft:cobweb as @e[type=!minecraft:player,type=!minecraft:marker,distance=..0.9] run damage @s 2 minecraft:cactus");
        cmd(s, "execute as @e[type=minecraft:marker,tag=nz_alambre] at @s unless block ~ ~ ~ minecraft:cobweb run kill @s");
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            logro(j, "inicio");
            if (j.getY() < 40) logro(j, "metro");
            if (j.getInventory().contains(p -> p.has(DataComponents.WRITTEN_BOOK_CONTENT)
                    && p.get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw().startsWith("Pista"))) logro(j, "lector");
            Vec3 ultimo = antes.put(j.getUUID(), j.position());
            boolean ruido = ultimo != null && ultimo.distanceToSqr(j.position()) > 0.4 && !j.isShiftKeyDown();
            var mobs = j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(24),
                    m -> m.entityTags().contains("nz_ciego") || m.entityTags().contains("nz_jefe"));
            for (Mob m : mobs) {
                if (m.entityTags().contains("nz_jefe")) jefe(s, m);
                else if (!j.isCreative()) {
                    if (ruido || m.distanceToSqr(j) < 6) m.setTarget(j);
                    else if (m.getTarget() == j) {
                        m.setTarget(null);
                        m.getNavigation().stop();
                    }
                }
            }
        }
        if (t % 20 != 0) return;
        // La barra del jefe desaparece si ya no hay uno cerca de alguien.
        boolean jefeCerca = s.getPlayerList().getPlayers().stream().anyMatch(j -> !j.level()
                .getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(30), m -> m.isAlive() && m.entityTags().contains("nz_jefe")).isEmpty());
        if (!jefeCerca) cmd(s, "bossbar remove necropolis:jefe");
        cmd(s, "execute at @e[type=minecraft:marker,tag=nz_incendio] run particle minecraft:flame ~ ~3 ~ 2 3 2 0.02 120 force");
        cmd(s, "execute at @e[type=minecraft:marker,tag=nz_incendio] run particle minecraft:large_smoke ~ ~8 ~ 2 4 2 0.02 80 force");
        cmd(s, "execute at @e[type=minecraft:marker,tag=nz_incendio] run playsound minecraft:block.fire.ambient block @a ~ ~ ~ 2 1");
        cmd(s, "execute at @e[type=minecraft:marker,tag=nz_incendio] as @e[distance=..3,type=!minecraft:marker] run damage @s 1 minecraft:on_fire");
        cmd(s, "scoreboard players add @e[type=minecraft:marker,tag=nz_incendio] nz_t 1");
        cmd(s, "kill @e[type=minecraft:marker,tag=nz_incendio,scores={nz_t=60..}]");
        temblor(s);
    }

    private static void jefe(MinecraftServer s, Mob m) {
        String quien = m.getStringUUID();
        float parte = m.getHealth() / m.getMaxHealth();
        String nombre = m.getName().getString();
        cmd(s, "bossbar add necropolis:jefe {text:\"Jefe\",color:\"red\"}");
        cmd(s, "bossbar set necropolis:jefe name {text:\"" + nombre + "\",color:\"red\"}");
        cmd(s, "execute at " + quien + " run bossbar set necropolis:jefe players @a[distance=..30]");
        cmd(s, "bossbar set necropolis:jefe value " + Math.round(parte * 100));
        if (parte < 0.66f && !m.entityTags().contains("nz_fase2")) {
            m.addTag("nz_fase2");
            cmd(s, "effect give " + quien + " minecraft:speed infinite 1");
            String ayuda = m.entityTags().contains("nz_alcalde") ? "policia" : m.entityTags().contains("nz_director") ? "colegial" : "enfermera";
            cmd(s, "execute at " + quien + " run function necropolis:invocar/" + ayuda);
            cmd(s, "execute at " + quien + " run playsound minecraft:entity.wither.ambient hostile @a ~ ~ ~ 1 1.4");
        }
        if (parte < 0.33f && !m.entityTags().contains("nz_fase3")) {
            m.addTag("nz_fase3");
            cmd(s, "attribute " + quien + " minecraft:scale base set 2.1");
            cmd(s, "effect give " + quien + " minecraft:strength infinite 1");
            cmd(s, "execute at " + quien + " run particle minecraft:soul_fire_flame ~ ~1.5 ~ 1 1.5 1 0.05 120 force");
            cmd(s, "execute at " + quien + " run playsound minecraft:entity.ravager.roar hostile @a ~ ~ ~ 1 0.6");
        }
    }

    private static void temblor(MinecraftServer s) {
        var objetivo = s.getScoreboard().getObjective("nz_var");
        if (objetivo == null) return;
        var quedan = s.getScoreboard().getOrCreatePlayerScore(net.minecraft.world.scores.ScoreHolder.forNameOnly("#temblor"), objetivo);
        if (quedan.get() <= 0) return;
        quedan.set(quedan.get() - 1);
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            como(j, "tp @s ~ ~ ~ ~" + (ThreadLocalRandom.current().nextInt(9) - 4) + " ~" + (ThreadLocalRandom.current().nextInt(5) - 2));
            como(j, "playsound minecraft:entity.warden.dig ambient @s ~ ~ ~ 0.7 0.6");
            var mundo = j.level();
            for (int i = 0; i < 40; i++) {
                BlockPos p = j.blockPosition().offset(ThreadLocalRandom.current().nextInt(17) - 8,
                        ThreadLocalRandom.current().nextInt(6), ThreadLocalRandom.current().nextInt(17) - 8);
                var estado = mundo.getBlockState(p);
                if (estado.is(Blocks.GLASS_PANE) || estado.is(Blocks.GLASS)) mundo.destroyBlock(p, false);
            }
            for (int i = 0; i < 3; i++) {
                como(j, "summon minecraft:falling_block ~" + (ThreadLocalRandom.current().nextInt(13) - 6) + " ~9 ~"
                        + (ThreadLocalRandom.current().nextInt(13) - 6) + " {BlockState:{Name:\"minecraft:gravel\"},Time:1,DropItem:0b}");
            }
        }
    }

    private static String dimension(Entity e) {
        return e.level().dimension().identifier().toString();
    }

    private static boolean marcado(ItemStack pila, String clave) {
        CustomData datos = pila.get(DataComponents.CUSTOM_DATA);
        return datos != null && datos.copyTag().contains(clave);
    }

    private static void logro(ServerPlayer j, String cual) {
        cmd(j.level().getServer(), "advancement grant " + j.getStringUUID() + " only necropolis:" + cual);
    }

    private static void como(ServerPlayer j, String orden) {
        cmd(j.level().getServer(), "execute as " + j.getStringUUID() + " at @s run " + orden);
    }

    private static void cmd(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
