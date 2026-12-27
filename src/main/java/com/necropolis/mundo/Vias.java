package com.necropolis.mundo;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.FlatLevelSource;

/**
 * Vías y estaciones. Se construyen trozo a trozo en cuanto carga la ciudad, así no existe ningún
 * lugar visible sin rieles ni estaciones a medio hacer.
 */
public final class Vias {
    private static final Map<ServerLevel, ArrayDeque<ChunkPos>> PENDIENTES = new HashMap<>();
    private static final Map<String, BlockState> ESTADOS = new HashMap<>();
    private static final int POR_TICK = 10;

    private Vias() {}

    static void registrar() {
        ServerChunkEvents.CHUNK_LOAD.register((mundo, trozo, nuevo) -> {
            if (esCiudad(mundo)) PENDIENTES.computeIfAbsent(mundo, m -> new ArrayDeque<>()).addLast(trozo.getPos());
        });
        ServerTickEvents.END_SERVER_TICK.register(Vias::procesar);
        ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> PENDIENTES.clear());
    }

    /** La ciudad es el mundo plano de 128 capas del tipo "Ciudad abandonada" (o su dimensión). */
    public static boolean esCiudad(ServerLevel mundo) {
        String dimension = mundo.dimension().identifier().toString();
        if (!mundo.dimension().equals(Level.OVERWORLD) && !dimension.equals("ciudad_infinita:ciudad")) return false;
        if (!(mundo.getChunkSource().getGenerator() instanceof FlatLevelSource plano)) return false;
        List<BlockState> capas = plano.settings().getLayers();
        return capas.size() == 128 && capas.get(127) != null && capas.get(127).is(Blocks.POLISHED_ANDESITE);
    }

    /**
     * Construye lo que falte en un trozo ya cargado: primero la ciudad y encima las vías y la estación.
     * Devuelve true si tuvo que construir.
     */
    private static boolean completar(ServerLevel mundo, int cx, int cz) {
        LevelChunk trozo = mundo.getChunkSource().getChunkNow(cx, cz);
        if (trozo == null) return false;
        int x0 = cx << 4, z0 = cz << 4, suelo = mundo.getMinY() + 1;
        BlockPos marca = new BlockPos(x0 + 1, suelo, z0);
        if (trozo.getBlockState(marca).is(Blocks.BEDROCK)) return reparar(mundo, trozo, x0, z0);
        BlockPos ciudad = new BlockPos(x0, suelo, z0);
        if (!trozo.getBlockState(ciudad).is(Blocks.BEDROCK)) {
            construirCiudad(mundo, trozo);
            if (!trozo.getBlockState(ciudad).is(Blocks.BEDROCK)) return false;
        }
        construir(mundo, x0, z0);
        mundo.setBlock(marca, Blocks.BEDROCK.defaultBlockState(), 18);
        return true;
    }

    /** Si a un trozo ya construido le falta un tramo de vía, lo repone. */
    private static boolean reparar(ServerLevel mundo, LevelChunk trozo, int x0, int z0) {
        int w0 = Math.floorMod(z0, 64);
        int[][] filas = w0 == 48 ? new int[][]{{15, 64}} : w0 == 0 ? new int[][]{{1, 64}, {11, 25}, {13, 25}} : new int[0][];
        boolean hecho = false;
        for (int[] fila : filas) {
            for (int x = x0; x < x0 + 16; x++) {
                BlockPos pos = new BlockPos(x, fila[1], z0 + fila[0]);
                if (trozo.getBlockState(pos).is(net.minecraft.tags.BlockTags.RAILS)) continue;
                if (!hecho) {
                    org.slf4j.LoggerFactory.getLogger("necropolis").info("Vía repuesta en {}: había {}, debajo {} y {}", pos,
                            trozo.getBlockState(pos).getBlock(), trozo.getBlockState(pos.below()).getBlock(),
                            trozo.getBlockState(pos.below(2)).getBlock());
                }
                ponerVia(mundo, pos);
                hecho = true;
            }
        }
        return hecho;
    }

    /** Riel sobre grava, con un bloque firme debajo para que la grava no se caiga. */
    private static void ponerVia(ServerLevel mundo, BlockPos pos) {
        mundo.setBlock(pos.below(2), Blocks.STONE.defaultBlockState(), 18);
        mundo.setBlock(pos.below(), Blocks.GRAVEL.defaultBlockState(), 18);
        mundo.setBlock(pos, b("rail[shape=east_west]"), 18);
    }

    /** El constructor de la ciudad original no es público. */
    private static void construirCiudad(ServerLevel mundo, LevelChunk trozo) {
        try {
            var metodo = Class.forName("com.zapxcustomer.ciudad.Urbanismo")
                    .getDeclaredMethod("construir", ServerLevel.class, LevelChunk.class);
            metodo.setAccessible(true);
            metodo.invoke(null, mundo, trozo);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Repasa los trozos que rodean a cada jugador, del más cercano al más lejano: ninguno queda saltado. */
    private static void repasar(MinecraftServer servidor) {
        int radio = Math.min(servidor.getPlayerList().getViewDistance() + 1, 20);
        for (ServerLevel mundo : servidor.getAllLevels()) {
            if (!esCiudad(mundo)) continue;
            int hechos = 0;
            for (var jugador : mundo.players()) {
                int px = jugador.getBlockX() >> 4, pz = jugador.getBlockZ() >> 4;
                for (int r = 0; r <= radio && hechos < POR_TICK; r++) {
                    for (int dx = -r; dx <= r && hechos < POR_TICK; dx++) {
                        for (int dz = -r; dz <= r && hechos < POR_TICK; dz++) {
                            if (Math.max(Math.abs(dx), Math.abs(dz)) == r && completar(mundo, px + dx, pz + dz)) hechos++;
                        }
                    }
                }
            }
        }
    }

    /** Lo pide el tren antes de avanzar: si falta el riel en su camino, se vuelve a poner. */
    public static void asegurarRiel(ServerLevel mundo, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!mundo.hasChunkAt(pos)) return;
        completar(mundo, x >> 4, z >> 4);
        if (mundo.getBlockState(pos).is(net.minecraft.tags.BlockTags.RAILS)) return;
        ponerVia(mundo, pos);
    }

    private static void procesar(MinecraftServer servidor) {
        if (servidor.getTickCount() % 5 == 0) repasar(servidor);
        for (var entrada : PENDIENTES.entrySet()) {
            ServerLevel mundo = entrada.getKey();
            ArrayDeque<ChunkPos> cola = entrada.getValue();
            int hechos = 0;
            for (int i = cola.size(); i > 0 && hechos < POR_TICK; i--) {
                ChunkPos pos = cola.removeFirst();
                LevelChunk trozo = mundo.getChunkSource().getChunkNow(pos.x(), pos.z());
                if (trozo == null) continue;
                int x0 = pos.getMinBlockX(), z0 = pos.getMinBlockZ(), suelo = mundo.getMinY() + 1;
                // Primero termina de construirse la ciudad; las vías van encima.
                if (!trozo.getBlockState(new BlockPos(x0, suelo, z0)).is(Blocks.BEDROCK)) {
                    cola.addLast(pos);
                    continue;
                }
                BlockPos marca = new BlockPos(x0 + 1, suelo, z0);
                if (trozo.getBlockState(marca).is(Blocks.BEDROCK)) continue;
                construir(mundo, x0, z0);
                mundo.setBlock(marca, Blocks.BEDROCK.defaultBlockState(), 18);
                hechos++;
            }
        }
    }

    private static void construir(ServerLevel mundo, int x0, int z0) {
        Paisaje.Lienzo l = new Paisaje.Lienzo(mundo, x0, z0);
        boolean ciudad = Paisaje.zona(mundo.getSeed(), x0, z0) == Paisaje.Zona.CIUDAD;
        List<String> carteles = new ArrayList<>();
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) {
                int u = Math.floorMod(x, 384), w = Math.floorMod(z, 64);
                if (w >= 62 || w <= 1) superficie(l, x, z, w, ciudad);
                if (w >= 8 && w <= 16) tunel(l, x, z, w);
                if (u < 64 && w >= 2 && w <= 30) {
                    if (w <= 7 && u >= 28) andenCalle(l, x, z, u, w, ciudad);
                    if (w >= 23) escalera(l, x, z, u, w, ciudad);
                    if (w >= 14 && w <= 24) estacionMetro(l, x, z, u, w);
                    carteles(carteles, x, z, u, w);
                }
            }
        }
        String dentro = "execute in " + mundo.dimension().identifier() + " run setblock ";
        for (String cartel : carteles) {
            mundo.getServer().getCommands().performPrefixedCommand(
                    mundo.getServer().createCommandSourceStack().withSuppressedOutput(), dentro + cartel);
        }
    }

    private static BlockState b(String texto) {
        return ESTADOS.computeIfAbsent(texto, t -> {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, "minecraft:" + t, false).blockState();
            } catch (CommandSyntaxException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private static void poner(Paisaje.Lienzo l, int x, int y, int z, String bloque) {
        l.poner(x, y, z, b(bloque));
    }

    private static void columna(Paisaje.Lienzo l, int x, int z, int desde, int hasta, String bloque) {
        for (int y = desde; y <= hasta; y++) poner(l, x, y, z, bloque);
    }

    /** Franja del tren de superficie: despejada, con balasto y dos rieles. */
    private static void superficie(Paisaje.Lienzo l, int x, int z, int w, boolean ciudad) {
        columna(l, x, z, 64, ciudad ? 100 : 69, "air");
        poner(l, x, 62, z, "stone");
        poner(l, x, 63, z, "gravel");
        if (w == 63 || w == 1) poner(l, x, 64, z, "rail[shape=east_west]");
    }

    private static void tunel(Paisaje.Lienzo l, int x, int z, int w) {
        boolean borde = w == 8 || w == 16;
        for (int y = 24; y <= 31; y++) poner(l, x, y, z, borde || y == 24 || y == 31 ? "stone_bricks" : "air");
        if (w >= 11 && w <= 13) poner(l, x, 24, z, "gravel");
        if (w == 11 || w == 13) poner(l, x, 25, z, "rail[shape=east_west]");
        if (w == 12 && Math.floorMod(x, 16) == 4) poner(l, x, 31, z, "sea_lantern");
    }

    /** Andén y sala del metro: un solo espacio amplio de punta a punta, sin nada atravesado. */
    private static void estacionMetro(Paisaje.Lienzo l, int x, int z, int u, int w) {
        if (u < 1 || u > 62) return;
        if (w == 24) {
            columna(l, x, z, 25, 31, "quartz_block");
            poner(l, x, 28, z, "blue_concrete");
            if (u >= 44 && u <= 47) columna(l, x, z, 26, 28, "air");
            return;
        }
        if ((u == 1 || u == 62) && w >= 15) {
            columna(l, x, z, 25, 31, "quartz_block");
            poner(l, x, 28, z, "blue_concrete");
            return;
        }
        poner(l, x, 24, z, "stone_bricks");
        String piso = w == 14 ? "yellow_concrete" : w == 15 ? "polished_andesite" : (u + w) % 2 == 0 ? "smooth_stone" : "smooth_quartz";
        poner(l, x, 25, z, piso);
        columna(l, x, z, 26, 30, "air");
        poner(l, x, 31, z, u % 4 == 2 && (w == 15 || w == 18 || w == 22) ? "sea_lantern" : "quartz_block");
        if (w == 19 && u % 8 == 0 && u <= 56) columna(l, x, z, 26, 30, "quartz_pillar");
        if (w == 23 && (u >= 8 && u <= 13 || u >= 28 && u <= 33)) poner(l, x, 26, z, "quartz_slab");
        if (w == 23 && u == 58) l.cofre(x, 26, z);
    }

    /** Escalera desde la calle, en su propio pasillo detrás de la estación. */
    private static void escalera(Paisaje.Lienzo l, int x, int z, int u, int w, boolean ciudad) {
        boolean pared = w == 24 || w == 28, dentro = w >= 25 && w <= 27;
        if (u <= 14 && w <= 30) {
            columna(l, x, z, 64, ciudad ? 100 : 69, "air");
            poner(l, x, 63, z, "polished_andesite");
        }
        if (w == 23) return;
        if (w <= 28 && u >= 6 && u <= 43) {
            int s = 63 - (u - 5);
            boolean abierto = s + 5 >= 62;
            if (pared) {
                columna(l, x, z, s - 1, Math.min(s + 6, 63), "stone_bricks");
                if (u % 4 == 2 && s + 3 <= 62) poner(l, x, s + 3, z, "sea_lantern");
            } else if (dentro) {
                poner(l, x, s - 1, z, "stone_bricks");
                poner(l, x, s, z, "stone_brick_stairs[facing=west]");
                columna(l, x, z, s + 1, abierto ? 69 : s + 5, "air");
                if (!abierto) poner(l, x, s + 6, z, w == 26 && u % 4 == 0 ? "sea_lantern" : "stone_bricks");
            }
            // barandas alrededor de la boca
            if (u <= 12 && (pared || u == 12 && dentro)) poner(l, x, 64, z, pared ? "iron_bars[east=true,west=true]" : "iron_bars[north=true,south=true]");
        }
        if (w <= 28 && u >= 44 && u <= 49) {
            if (pared || u == 49) {
                columna(l, x, z, 24, 31, "stone_bricks");
            } else if (dentro) {
                poner(l, x, 24, z, "stone_bricks");
                poner(l, x, 25, z, "smooth_stone");
                columna(l, x, z, 26, 30, "air");
                poner(l, x, 31, z, w == 26 && u == 46 ? "sea_lantern" : "stone_bricks");
            }
        }
        if (w == 28 && u == 3) {
            columna(l, x, z, 64, 68, "iron_bars");
            columna(l, x, z, 69, 70, "red_concrete");
        }
    }

    private static void andenCalle(Paisaje.Lienzo l, int x, int z, int u, int w, boolean ciudad) {
        columna(l, x, z, 64, ciudad ? 100 : 72, "air");
        poner(l, x, 63, z, "smooth_stone");
        if (u < 30) return;
        if (w <= 5) {
            poner(l, x, 64, z, w == 2 ? "yellow_concrete" : "smooth_stone");
            poner(l, x, 69, z, w == 3 && u % 7 == 3 ? "sea_lantern" : "spruce_slab");
            if (w == 5 && u % 7 == 0) columna(l, x, z, 65, 68, "stone_bricks");
            if (w == 5 && u == 53) l.cofre(x, 65, z);
            if (w == 5 && u == 45) poner(l, x, 65, z, "barrel");
        } else if (w == 6) {
            poner(l, x, 64, z, "smooth_stone_slab");
        }
    }

    private static void carteles(List<String> lista, int x, int z, int u, int w) {
        if (u == 2 && w == 28) lista.add(x + " 69 " + z + " " + cartel("west", "METRO", "Estación"));
        if (u == 47 && w == 23) lista.add(x + " 29 " + z + " " + cartel("north", "SALIDA", "a la calle"));
        if ((u == 20 || u == 40) && w == 23) lista.add(x + " 28 " + z + " " + cartel("north", "METRO", "Andén"));
        if (u == 49 && w == 4) lista.add(x + " 66 " + z + " " + cartel("north", "TREN", "Andén"));
    }

    private static String cartel(String hacia, String uno, String dos) {
        return "minecraft:oak_wall_sign[facing=" + hacia + "]{front_text:{messages:[\"\",\"" + uno + "\",\"" + dos
                + "\",\"\"],color:\"yellow\",has_glowing_text:1b}}";
    }
}
