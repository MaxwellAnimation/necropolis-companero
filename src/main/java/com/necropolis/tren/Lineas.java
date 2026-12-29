package com.necropolis.tren;

import com.necropolis.mundo.Vias;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.AABB;

/**
 * Despacha los trenes: cada línea cercana a un jugador recibe uno que viene llegando, para en la
 * estación, sigue su camino y se retira cuando ya quedó lejos. Solo aparecen sobre rieles.
 */
public final class Lineas {
    private static final int ESTACION = 384, FILA = 64, ESPERA_ENTRE_TRENES = 240;
    private static final int[] DISTANCIAS = {150, 125, 100, 80, 64, 48};
    private static final Map<String, Long> ULTIMO = new HashMap<>();

    private Lineas() {}

    public static void vigilar(MinecraftServer servidor) {
        if (servidor.getTickCount() % 20 != 0) return;
        Vagon.ACTIVOS.removeIf(Vagon::isRemoved);
        if (servidor.getTickCount() % 100 == 0) limpiarPiezas(servidor.overworld());
        for (ServerLevel mundo : servidor.getAllLevels()) {
            if (!Vias.esCiudad(mundo)) continue;
            retirar(mundo);
            quitarEncimados(mundo);
            // Solo la línea del nivel donde está cada jugador: nunca los dos trenes a la vez.
            for (ServerPlayer jugador : mundo.players()) asegurar(mundo, jugador, jugador.getY() < 50);
        }
    }

    /** Dos trenes en el mismo sitio se ven mal y dan lag: sobra uno. */
    private static void quitarEncimados(ServerLevel mundo) {
        for (Vagon a : Vagon.ACTIVOS) {
            for (Vagon b : Vagon.ACTIVOS) {
                if (a == b || a.isRemoved() || b.isRemoved() || a.level() != mundo || b.level() != mundo) continue;
                if (Math.abs(a.getZ() - b.getZ()) > 1 || Math.abs(a.getY() - b.getY()) > 1) continue;
                if (Math.abs(a.getX() - b.getX()) >= 36 || a.getId() > b.getId()) continue;
                // Se quita el más nuevo, salvo que alguien vaya sentado en él.
                boolean ocupado = mundo.players().stream()
                        .anyMatch(j -> j.getVehicle() instanceof Asiento asiento && asiento.tren() == b.getId());
                (ocupado ? a : b).retirar();
            }
        }
    }

    /** Borra piezas de tren sueltas (de versiones antiguas o de un tren que ya no está). */
    private static void limpiarPiezas(ServerLevel mundo) {
        Trenes.comando(mundo, "tag @e[tag=nz_tren] add nz_huerfana");
        Trenes.comando(mundo, "execute as @e[type=ciudad_infinita:vagon] on passengers run tag @s remove nz_huerfana");
        Trenes.comando(mundo, "kill @e[tag=nz_huerfana]");
    }

    private static void retirar(ServerLevel mundo) {
        for (Vagon tren : Vagon.ACTIVOS) {
            if (tren.level() != mundo) continue;
            boolean cerca = false, util = false;
            for (ServerPlayer jugador : mundo.players()) {
                double dx = tren.getX() - jugador.getX(), dz = Math.abs(tren.getZ() - jugador.getZ());
                double avance = dx * tren.sentido();
                // Los trenes del otro nivel (calle o subsuelo) no se ven: no hace falta mantenerlos.
                if (tren.getY() > 45 ? jugador.getY() < 45 : jugador.getY() > 55) continue;
                cerca |= Math.abs(dx) < 48 && dz < 80;
                util |= avance > -230 && avance < 140 && dz < 96;
            }
            // Fuera de la zona activa el tren quedaría congelado y taparía la línea.
            boolean congelado = !mundo.isPositionEntityTicking(tren.blockPosition());
            if (!cerca && (!util || congelado || tren.atascado() > 100)) tren.retirar();
        }
    }

    private static void asegurar(ServerLevel mundo, ServerPlayer jugador, boolean metro) {
        int fase = metro ? 12 : 0, y = metro ? 25 : 64, sentido = metro ? 1 : -1;
        int fila = Math.floorDiv(jugador.getBlockZ() - fase + FILA / 2, FILA), z = fila * FILA + fase;
        for (Vagon tren : Vagon.ACTIVOS) {
            if (tren.level() != mundo || Math.abs(tren.getZ() - z - 0.5) > 1 || Math.abs(tren.getY() - y) > 1) continue;
            // Un solo tren por línea cerca de cada jugador.
            if (Math.abs(tren.getX() - jugador.getX()) < 240) return;
        }
        String linea = mundo.dimension().identifier() + " " + z;
        long ahora = mundo.getGameTime();
        if (ahora - ULTIMO.getOrDefault(linea, -10000L) < ESPERA_ENTRE_TRENES && ULTIMO.getOrDefault(linea, -10000L) <= ahora) return;
        for (int distancia : DISTANCIAS) {
            int centro = (int) Math.floor(jugador.getX()) - sentido * distancia;
            if (crear(mundo, centro, y, z, metro)) {
                ULTIMO.put(linea, ahora);
                return;
            }
        }
    }

    private static boolean riel(ServerLevel mundo, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return mundo.hasChunkAt(pos) && mundo.getBlockState(pos).is(BlockTags.RAILS);
    }

    private static boolean crear(ServerLevel mundo, int centro, int y, int z, boolean metro) {
        if (!mundo.isPositionEntityTicking(new BlockPos(centro, y, z))) return false;
        for (int dx = -18; dx <= 18; dx += 6) if (!riel(mundo, centro + dx, y, z - 1)) return false;
        for (Vagon otro : Vagon.ACTIVOS) {
            if (otro.level() == mundo && Math.abs(otro.getZ() - z - 0.5) <= 1 && Math.abs(otro.getY() - y) <= 1
                    && Math.abs(otro.getX() - centro) < 60) return false;
        }
        Trenes.comando(mundo, "execute in " + mundo.dimension().identifier() + " positioned " + (centro + 0.5) + " " + y + " " + (z + 0.5)
                + " run function necropolis:tren/crear_" + (metro ? "metro" : "superficie"));
        // Cuánto falta para la próxima estación, para que frene justo en el andén.
        int parada = metro ? 24 : 48, sentido = metro ? 1 : -1;
        int falta = Math.floorMod((parada - centro) * sentido, ESTACION);
        List<Vagon> nuevos = mundo.getEntitiesOfClass(Vagon.class, new AABB(centro - 1, y - 1, z - 1, centro + 2, y + 2, z + 2));
        Vagon.ACTIVOS.addAll(nuevos);
        // De vez en cuando, en el metro, el que llega no es un tren normal.
        boolean fantasma = metro && (Boolean.getBoolean("nz.fantasma")
                || mundo.getRandom().nextInt(mundo.isDarkOutside() ? 6 : 20) == 0);
        for (Vagon tren : nuevos) {
            tren.preparar(falta == 0 ? 0 : ESTACION - falta, falta == 0 ? 0 : 0.7);
            tren.fantasma = fantasma;
        }
        return !nuevos.isEmpty();
    }
}
