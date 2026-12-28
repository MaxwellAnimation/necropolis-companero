package com.necropolis.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.ScoreHolder;

/** Infectados especiales, disparos a la cabeza, botín de jefes y estaciones del año. */
final class Bestias {
    private Bestias() {}

    private record Vuelta(String dimension, double x, double y, double z, int cuando) {}

    private static final List<Vuelta> vueltas = new ArrayList<>();
    static final String[] ESTACIONES = {"Primavera", "Verano", "Otoño", "Invierno"};
    private static final int DURA_ESTACION = 6000; // segundos: 5 días de juego

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Bestias::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((victima, fuente, dano) -> {
            if (victima instanceof Enemy && fuente.getEntity() instanceof ServerPlayer j
                    && fuente.getDirectEntity() != fuente.getEntity() && fuente.getDirectEntity() != null && aLaCabeza(j, victima)) {
                // Daño extra: la bala de siempre remata después.
                victima.setHealth(Math.max(1.0f, victima.getHealth() - dano * 1.5f));
                como(j, "title @s actionbar {text:\"¡En la cabeza!\",color:\"gold\"}");
                como(j, "playsound minecraft:entity.arrow.hit_player player @s ~ ~ ~ 0.7 0.8");
            }
            return true;
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((muerto, causa) -> {
            MinecraftServer s = muerto.level().getServer();
            if (s == null) return;
            var etiquetas = muerto.entityTags();
            // El persistente se levanta otra vez, salvo que haya muerto quemado.
            if (etiquetas.contains("nz_revive") && !etiquetas.contains("nz_revivido") && !muerto.isOnFire()) {
                vueltas.add(new Vuelta(muerto.level().dimension().identifier().toString(), muerto.getX(), muerto.getY(), muerto.getZ(), s.getTickCount() + 100));
            }
            if (etiquetas.contains("nz_jefe")) botin(s, muerto);
        });
    }

    static boolean aLaCabeza(ServerPlayer j, LivingEntity victima) {
        Vec3 ojo = j.getEyePosition(), mira = j.getLookAngle();
        double plano = Math.hypot(mira.x, mira.z);
        if (plano < 0.05) return false;
        double lejos = Math.hypot(victima.getX() - ojo.x, victima.getZ() - ojo.z);
        double altura = ojo.y + mira.y / plano * lejos;
        return altura >= victima.getY() + victima.getBbHeight() * 0.72 && altura <= victima.getY() + victima.getBbHeight() + 0.25;
    }

    private static void botin(MinecraftServer s, LivingEntity jefe) {
        String premio = jefe.entityTags().contains("nz_alcalde")
                ? "{id:\"minecraft:totem_of_undying\",count:1,components:{\"minecraft:item_name\":{text:\"Medallón del Alcalde\",color:\"gold\"}}}"
                : jefe.entityTags().contains("nz_director")
                ? "{id:\"minecraft:stick\",count:1,components:{\"minecraft:item_name\":{text:\"Regla del Director\",color:\"gold\"},\"minecraft:enchantments\":{\"minecraft:knockback\":3,\"minecraft:sharpness\":5}}}"
                : "{id:\"minecraft:iron_sword\",count:1,components:{\"minecraft:item_name\":{text:\"Bisturí del Cirujano\",color:\"gold\"},\"minecraft:enchantments\":{\"minecraft:sharpness\":4,\"minecraft:looting\":2}}}";
        cmd(s, "execute in " + jefe.level().dimension().identifier() + " run summon minecraft:item " + jefe.getX() + " " + (jefe.getY() + 0.5) + " " + jefe.getZ() + " {Item:" + premio + "}");
    }

    private static void tick(MinecraftServer s) {
        int t = s.getTickCount();
        vueltas.removeIf(v -> {
            if (t < v.cuando()) return false;
            cmd(s, "execute in " + v.dimension() + " run summon minecraft:zombie " + v.x() + " " + v.y() + " " + v.z()
                    + " {Tags:[\"nz_listo\",\"nz_revivido\"],CustomName:\"Persistente\"}");
            cmd(s, "execute in " + v.dimension() + " run playsound minecraft:entity.zombie_villager.cure hostile @a " + v.x() + " " + v.y() + " " + v.z() + " 1 0.6");
            return true;
        });
        if (t % 5 != 0) return;
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            boolean vivo = !j.isCreative();
            for (Mob m : j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(24), x -> x instanceof Enemy && x.isAlive())) {
                var etiquetas = m.entityTags();
                double d = m.distanceToSqr(j);
                if (vivo && etiquetas.contains("nz_electrico") && d < 6 && t % 30 == 0) {
                    como(j, "damage @s 2 minecraft:lightning_bolt");
                    como(j, "effect give @s minecraft:slowness 1 3 true");
                    como(j, "particle minecraft:electric_spark ~ ~1 ~ 0.3 0.6 0.3 0.2 40");
                }
                if (vivo && etiquetas.contains("nz_pegajoso") && d < 8) {
                    como(j, "effect give @s minecraft:slowness 3 2 true");
                    como(j, "particle minecraft:item_slime ~ ~0.2 ~ 0.4 0.1 0.4 0 8");
                }
                if (etiquetas.contains("nz_ladron") && m instanceof PathfinderMob p) ladron(j, p, d, vivo);
                if (etiquetas.contains("nz_salta") && m.getTarget() != null && m.onGround() && t % 30 == 0) {
                    double lejos = m.distanceToSqr(m.getTarget());
                    if (lejos > 6 && lejos < 50) {
                        Vec3 hacia = m.getTarget().position().subtract(m.position()).normalize();
                        m.setDeltaMovement(hacia.x * 0.7, 0.45, hacia.z * 0.7);
                        m.hurtMarked = true;
                    }
                }
            }
        }
        if (t % 20 == 0) estaciones(s);
    }

    private static void ladron(ServerPlayer j, PathfinderMob m, double d, boolean vivo) {
        if (m.getOffhandItem().isEmpty()) {
            if (!vivo || d > 5 || j.getMainHandItem().isEmpty()) return;
            ItemStack robado = j.getMainHandItem().copy();
            j.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            m.setItemSlot(EquipmentSlot.OFFHAND, robado);
            m.setGuaranteedDrop(EquipmentSlot.OFFHAND);
            m.setPersistenceRequired();
            como(j, "title @s actionbar {text:\"¡Te robaron algo! Atrapa al ladrón\",color:\"red\"}");
        } else {
            m.setTarget(null);
            if (m.getNavigation().isDone() || d < 36) {
                Vec3 meta = DefaultRandomPos.getPosAway(m, 14, 5, j.position());
                if (meta != null) m.getNavigation().moveTo(meta.x, meta.y, meta.z, 1.15);
            }
        }
    }

    private static void estaciones(MinecraftServer s) {
        var objetivo = s.getScoreboard().getObjective("nz_var");
        if (objetivo == null) return;
        var reloj = s.getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly("#estacion"), objetivo);
        int antes = reloj.get() / DURA_ESTACION % 4;
        reloj.set((reloj.get() + 1) % (DURA_ESTACION * 4));
        int ahora = reloj.get() / DURA_ESTACION % 4;
        if (ahora != antes) {
            cmd(s, "tellraw @a {text:\"Llegó " + (ahora == 0 ? "la primavera" : ahora == 1 ? "el verano" : ahora == 2 ? "el otoño" : "el invierno")
                    + ": algunos infectados cambian.\",color:\"gold\"}");
        }
        if (s.getTickCount() % 100 != 0) return;
        String[][] fuertes = {{"nz_v_fungoide", "nz_v_musgo", "nz_v_micelio"}, {"nz_v_brasa", "nz_v_incendiado", "nz_v_bombero"},
                {"nz_v_putrefacto", "nz_v_hueso", "nz_revive"}, {"nz_v_helado", "nz_v_cristal", "nz_v_palido"}};
        // Los contrarios de la estación se debilitan.
        int contraria = (ahora + 2) % 4;
        for (String tag : fuertes[ahora]) {
            cmd(s, "effect give @e[type=#necropolis:zombis,tag=" + tag + "] minecraft:strength 7 0 true");
            cmd(s, "effect give @e[type=#necropolis:zombis,tag=" + tag + "] minecraft:speed 7 0 true");
        }
        for (String tag : fuertes[contraria]) {
            cmd(s, "effect give @e[type=#necropolis:zombis,tag=" + tag + "] minecraft:weakness 7 0 true");
            cmd(s, "effect give @e[type=#necropolis:zombis,tag=" + tag + "] minecraft:slowness 7 0 true");
        }
    }

    private static void como(ServerPlayer j, String orden) {
        cmd(j.level().getServer(), "execute as " + j.getStringUUID() + " at @s run " + orden);
    }

    private static void cmd(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
