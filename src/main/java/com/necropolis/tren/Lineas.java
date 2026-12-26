package com.necropolis.tren;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.AABB;

/** Mantiene trenes circulando por las vías cercanas a los jugadores, también tras cargar un mundo viejo. */
public final class Lineas {
    private static final int ESTACION = 384, FILA = 64, BLOQUEO = 120;

    private Lineas() {}

    public static void vigilar(MinecraftServer servidor) {
        if (servidor.getTickCount() % 60 != 0) return;
        for (ServerLevel mundo : servidor.getAllLevels()) {
            for (ServerPlayer jugador : mundo.players()) {
                int fila = Math.floorDiv(jugador.getBlockZ(), FILA);
                int desde = Math.floorDiv(jugador.getBlockX() - 420, ESTACION), hasta = Math.floorDiv(jugador.getBlockX() + 420, ESTACION);
                for (int dz = -1; dz <= 1; dz++) {
                    for (int k = desde; k <= hasta; k++) {
                        reponer(mundo, jugador, k * ESTACION, (fila + dz) * FILA, true);
                        reponer(mundo, jugador, k * ESTACION, (fila + dz) * FILA, false);
                    }
                }
            }
        }
    }

    /** Devuelve true si creó un tren en esa estación. jugador puede ser null (pruebas). */
    public static boolean reponer(ServerLevel mundo, ServerPlayer jugador, int x0, int z0, boolean metro) {
        int centro = x0 + (metro ? 24 : 48), y = metro ? 25 : 64, z = z0 + (metro ? 12 : 0);
        BlockPos riel = new BlockPos(centro, y, metro ? z0 + 11 : z0 - 1);
        if (!mundo.hasChunkAt(riel) || !mundo.hasChunkAt(riel.offset(-22, 0, 0)) || !mundo.hasChunkAt(riel.offset(22, 0, 0))) return false;
        if (!mundo.getBlockState(riel).is(BlockTags.RAILS)) return false;
        // Nunca encima del jugador.
        if (jugador != null && Math.abs(jugador.getX() - centro) < 20 && Math.abs(jugador.getZ() - z) < 3 && Math.abs(jugador.getY() - y) < 5) return false;
        // Un tren cada dos estaciones por línea; solo se bloquea si ya hay uno justo ahí.
        if (Math.floorDiv(x0, ESTACION) % 2 != 0) return false;
        AABB zona = new AABB(centro - BLOQUEO, y - 3, z - 1.5, centro + BLOQUEO, y + 4, z + 2.5);
        if (!mundo.getEntitiesOfClass(Vagon.class, zona).isEmpty()) return false;
        String posicion = "execute in " + mundo.dimension().identifier() + " positioned " + x0 + " 63 " + z0 + " positioned ";
        Trenes.comando(mundo, posicion + (metro ? "~24 ~-38 ~12 run function necropolis:tren/crear_metro"
                : "~48 ~1 ~ run function necropolis:tren/crear_superficie"));
        return true;
    }
}
