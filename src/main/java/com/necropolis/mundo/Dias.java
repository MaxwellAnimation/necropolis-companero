package com.necropolis.mundo;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;

/** Tabla de días récord: cuántos días lleva vivo cada jugador y su mejor marca. */
final class Dias {
    private Dias() {}

    private static final int SEGUNDOS_POR_DIA = 1200;

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Dias::tick);
        ServerLivingEntityEvents.AFTER_DEATH.register((entidad, fuente) -> {
            if (entidad instanceof net.minecraft.world.entity.monster.Enemy && fuente.getEntity() instanceof ServerPlayer autor) {
                poner(autor, "nz_bajas", valor(autor, "nz_bajas") + 1);
                if (entidad.entityTags().contains("nz_alcalde") || entidad.entityTags().contains("nz_director")) {
                    poner(autor, "nz_jefes", valor(autor, "nz_jefes") + 1);
                }
            }
            if (!(entidad instanceof ServerPlayer j)) return;
            int dias = valor(j, "nz_vivo") / SEGUNDOS_POR_DIA;
            poner(j, "nz_vivo", 0);
            poner(j, "nz_muertes", valor(j, "nz_muertes") + 1);
            decir(j, "Sobreviviste " + dias + (dias == 1 ? " día" : " días") + ". Tu récord: " + valor(j, "nz_record") + ".", "gold");
        });
        UseItemCallback.EVENT.register((jugador, mundo, mano) -> {
            CustomData datos = jugador.getItemInHand(mano).get(DataComponents.CUSTOM_DATA);
            if (datos != null && datos.copyTag().contains("nz_stats")) {
                if (jugador instanceof ServerPlayer j) estadisticas(j);
                return InteractionResult.SUCCESS;
            }
            if (datos == null || !datos.copyTag().contains("nz_tabla")) return InteractionResult.PASS;
            if (jugador instanceof ServerPlayer j) alternar(j);
            return InteractionResult.SUCCESS;
        });
    }

    private static final java.util.Map<java.util.UUID, net.minecraft.world.phys.Vec3> antes = new java.util.HashMap<>();

    private static void estadisticas(ServerPlayer j) {
        decir(j, "--- Estadísticas de supervivencia ---", "gold");
        decir(j, "Días vivo ahora: " + valor(j, "nz_vivo") / SEGUNDOS_POR_DIA + "   Récord: " + valor(j, "nz_record"), "white");
        decir(j, "Infectados eliminados: " + valor(j, "nz_bajas"), "white");
        decir(j, "Jefes derrotados: " + valor(j, "nz_jefes"), "white");
        decir(j, "Bloques recorridos: " + valor(j, "nz_metros"), "white");
        decir(j, "Veces que has muerto: " + valor(j, "nz_muertes"), "white");
    }

    /** Muestra u oculta la tabla a un lado de la pantalla. */
    private static void alternar(ServerPlayer j) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective("nz_record");
        if (o == null) return;
        boolean visible = tablero.getDisplayObjective(DisplaySlot.SIDEBAR) == o;
        tablero.setDisplayObjective(DisplaySlot.SIDEBAR, visible ? null : o);
        int hoy = valor(j, "nz_vivo") / SEGUNDOS_POR_DIA;
        if (!visible) decir(j, "Días vivo ahora: " + hoy + ". Tu récord: " + valor(j, "nz_record") + ".", "gold");
    }

    private static void tick(MinecraftServer s) {
        if (s.getTickCount() % 20 != 0) return;
        var tablero = s.getScoreboard();
        for (String o : new String[]{"nz_bajas", "nz_jefes", "nz_metros", "nz_muertes"}) {
            if (tablero.getObjective(o) == null) cmd(s, "scoreboard objectives add " + o + " dummy");
        }
        if (tablero.getObjective("nz_record") == null) {
            cmd(s, "scoreboard objectives add nz_vivo dummy");
            cmd(s, "scoreboard objectives add nz_record dummy {text:\"Días récord\",color:\"gold\"}");
        }
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!j.isAlive() || j.isSpectator()) continue;
            var ultimo = antes.put(j.getUUID(), j.position());
            if (ultimo != null) {
                double d = ultimo.distanceTo(j.position());
                if (d > 0.9 && d < 40) poner(j, "nz_metros", valor(j, "nz_metros") + (int) Math.round(d));
            }
            int segundos = valor(j, "nz_vivo") + 1;
            poner(j, "nz_vivo", segundos);
            int dias = segundos / SEGUNDOS_POR_DIA;
            if (dias > valor(j, "nz_record")) {
                poner(j, "nz_record", dias);
                decir(j, "¡Nuevo récord! " + dias + (dias == 1 ? " día" : " días") + " con vida.", "gold");
            } else {
                poner(j, "nz_record", valor(j, "nz_record"));
            }
        }
    }

    private static int valor(ServerPlayer j, String objetivo) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o == null) return 0;
        var v = tablero.getPlayerScoreInfo(j, o);
        return v == null ? 0 : v.value();
    }

    private static void poner(ServerPlayer j, String objetivo, int valor) {
        var tablero = j.level().getServer().getScoreboard();
        Objective o = tablero.getObjective(objetivo);
        if (o != null) tablero.getOrCreatePlayerScore(j, o).set(valor);
    }

    private static void decir(ServerPlayer j, String texto, String color) {
        var tono = "gold".equals(color) ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.WHITE;
        j.sendSystemMessage(net.minecraft.network.chat.Component.literal(texto).withStyle(tono));
    }

    private static void cmd(MinecraftServer s, String orden) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), orden);
    }
}
