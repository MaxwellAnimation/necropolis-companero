package com.necropolis.mundo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** Zonas fuera de la ciudad: pueblos, granjas, bosques, desierto, nieve, colinas y montañas. */
public final class Paisaje {
    public enum Zona {
        CIUDAD("plains"), PUEBLO("plains"), GRANJA("sunflower_plains"), BOSQUE("forest"),
        DESIERTO("desert"), NIEVE("snowy_plains"), COLINAS("meadow"), MONTANA("windswept_hills");
        public final String bioma;
        Zona(String bioma) { this.bioma = bioma; }
    }

    private static final int REGION = 192, SUELO = 63;

    private static long mezcla(long semilla, int x, int z, int sal) {
        long h = semilla + x * 341873128712L + z * 132897987541L + sal * 42317861L;
        h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
        h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
        return h ^ (h >>> 31);
    }

    private static int azar(long semilla, int x, int z, int sal, int n) {
        return (int) Math.floorMod(mezcla(semilla, x, z, sal), (long) n);
    }

    public static Zona zona(long semilla, int x, int z) {
        int rx = Math.floorDiv(x, REGION), rz = Math.floorDiv(z, REGION);
        if ((rx == 0 || rx == -1) && (rz == 0 || rz == -1)) return Zona.CIUDAD;
        int n = azar(semilla, rx, rz, 7, 10);
        return n < 3 ? Zona.CIUDAD : Zona.values()[n - 2];
    }

    private static double ruido(long semilla, int x, int z, int paso) {
        int gx = Math.floorDiv(x, paso), gz = Math.floorDiv(z, paso);
        double fx = (double) Math.floorMod(x, paso) / paso, fz = (double) Math.floorMod(z, paso) / paso;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        double a = azar(semilla, gx, gz, 1, 1000), b = azar(semilla, gx + 1, gz, 1, 1000);
        double c = azar(semilla, gx, gz + 1, 1, 1000), d = azar(semilla, gx + 1, gz + 1, 1, 1000);
        return ((a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz) / 999.0;
    }

    /** Altura del terreno sobre la calle. Baja a cero en los bordes de la zona para que no haya cortes. */
    private static int relieve(long semilla, Zona zona, int x, int z) {
        double max = switch (zona) { case MONTANA -> 38; case COLINAS -> 12; case BOSQUE, NIEVE -> 4; default -> 0; };
        if (max == 0) return 0;
        // La estación de metro necesita quedar despejada.
        if (Math.floorMod(x, 128) < 52 && Math.floorMod(z, 64) < 27) return 0;
        int lx = Math.floorMod(x, REGION), lz = Math.floorMod(z, REGION);
        double borde = Math.min(1, Math.min(Math.min(lx, REGION - 1 - lx), Math.min(lz, REGION - 1 - lz)) / 48.0);
        double r = 0.75 * ruido(semilla, x, z, 48) + 0.25 * ruido(semilla, x, z, 16);
        if (zona == Zona.MONTANA) r = 0.45 + 0.55 * r;
        return (int) Math.round(max * r * borde);
    }

    private static boolean via(int z) {
        int m = Math.floorMod(z, 64);
        return m >= 62 || m <= 1;
    }

    private static boolean camino(int x) {
        int m = Math.floorMod(x, REGION);
        return m >= 94 && m <= 98;
    }

    public static void construir(ServerLevel mundo, LevelChunk trozo) {
        ChunkPos pos = trozo.getPos();
        int x0 = pos.getMinBlockX(), z0 = pos.getMinBlockZ();
        BlockPos marca = new BlockPos(x0, mundo.getMinY() + 1, z0);
        if (trozo.getBlockState(marca).is(Blocks.BEDROCK)) return;
        long semilla = mundo.getSeed();
        Zona zona = zona(semilla, x0, z0);
        Lienzo lienzo = new Lienzo(mundo, x0, z0);
        for (int x = x0; x < x0 + 16; x++) {
            for (int z = z0; z < z0 + 16; z++) columna(lienzo, semilla, zona, x, z);
        }
        Edificios.construir(lienzo, semilla, zona);
        mundo.setBlock(marca, Blocks.BEDROCK.defaultBlockState(), 18);
    }

    /** Altura de una columna, contando las mesetas planas donde van las casas. */
    static int altura(long semilla, Zona zona, int x, int z) {
        int lx = Math.floorMod(x, 32), lz = Math.floorMod(z, 32);
        if (zona != Zona.MONTANA && lx >= 4 && lx <= 25 && lz >= 4 && lz <= 25) {
            return relieve(semilla, zona, x - lx + 15, z - lz + 15);
        }
        return relieve(semilla, zona, x, z);
    }

    private static void columna(Lienzo l, long semilla, Zona zona, int x, int z) {
        int h = altura(semilla, zona, x, z);
        Block arriba = switch (zona) { case DESIERTO -> Blocks.SAND; case NIEVE -> Blocks.SNOW_BLOCK; default -> Blocks.GRASS_BLOCK; };
        Block relleno = zona == Zona.DESIERTO ? Blocks.SANDSTONE : Blocks.DIRT;
        for (int y = 0; y <= h; y++) {
            Block b = y == h ? arriba : y > h - 4 ? relleno : Blocks.STONE;
            if (zona == Zona.MONTANA && h > 8) b = y == h && h > 27 ? Blocks.SNOW_BLOCK : y == h && h < 16 ? Blocks.GRASS_BLOCK : Blocks.STONE;
            l.poner(x, SUELO + y, z, b);
        }
        boolean porVia = via(z), porCamino = camino(x);
        if (porCamino) l.poner(x, SUELO, z, Math.floorMod(x, REGION) == 96 && Math.floorMod(z, 6) < 3 ? Blocks.CONCRETE.yellow() : Blocks.CONCRETE.gray());
        // Túneles que atraviesan el cerro: el del tren (este-oeste) y el del camino (norte-sur).
        if (porCamino) tunel(l, x, z, h, Math.floorMod(x, REGION) == 94 || Math.floorMod(x, REGION) == 98, Math.floorMod(z, 8) == 0);
        if (porVia) tunel(l, x, z, h, false, Math.floorMod(x, 8) == 0);
        if (h >= 7 && !porVia && !porCamino && (Math.floorMod(z, 64) == 61 || Math.floorMod(z, 64) == 2)) pared(l, x, z);
        if (h >= 7 && !porVia && !porCamino && (Math.floorMod(x, REGION) == 93 || Math.floorMod(x, REGION) == 99)) pared(l, x, z);
        if (h == 0 && zona == Zona.NIEVE && !porVia && !porCamino) l.poner(x, SUELO, z, Blocks.SNOW_BLOCK);
    }

    private static void pared(Lienzo l, int x, int z) {
        for (int y = 1; y <= 7; y++) l.poner(x, SUELO + y, z, Blocks.STONE_BRICKS);
    }

    private static void tunel(Lienzo l, int x, int z, int h, boolean orilla, boolean luz) {
        if (h == 0) return;
        for (int y = 1; y <= 6; y++) l.poner(x, SUELO + y, z, Blocks.AIR);
        if (h >= 7) {
            l.poner(x, SUELO + 7, z, luz && !orilla ? Blocks.SEA_LANTERN : Blocks.STONE_BRICKS);
        } else {
            for (int y = 7; y <= h; y++) l.poner(x, SUELO + y, z, Blocks.AIR);
        }
    }

    /** Escribe solo dentro del trozo que se está generando. */
    static final class Lienzo {
        final ServerLevel mundo;
        final int x0, z0;

        Lienzo(ServerLevel mundo, int x0, int z0) {
            this.mundo = mundo;
            this.x0 = x0;
            this.z0 = z0;
        }

        boolean dentro(int x, int z) {
            return x >= x0 && x < x0 + 16 && z >= z0 && z < z0 + 16;
        }

        void poner(int x, int y, int z, BlockState estado) {
            if (dentro(x, z)) mundo.setBlock(new BlockPos(x, y, z), estado, 18);
        }

        void poner(int x, int y, int z, Block bloque) {
            poner(x, y, z, bloque.defaultBlockState());
        }

        void hoja(int x, int y, int z, Block bloque) {
            poner(x, y, z, bloque.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }

        void cofre(int x, int y, int z) {
            if (!dentro(x, z)) return;
            poner(x, y, z, Blocks.CHEST);
            if (mundo.getBlockEntity(new BlockPos(x, y, z)) instanceof RandomizableContainer cofre) {
                cofre.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("necropolis", "botin")));
                cofre.setLootTableSeed(mezcla(mundo.getSeed(), x, z, y));
            }
        }
    }

    static int sorteo(long semilla, int x, int z, int sal, int n) {
        return azar(semilla, x, z, sal, n);
    }
}
