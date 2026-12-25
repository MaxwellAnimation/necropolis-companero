package com.necropolis.mundo;

import com.necropolis.mundo.Paisaje.Lienzo;
import com.necropolis.mundo.Paisaje.Zona;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Un solar de 32x32 puede tener una construcción. Coordenadas relativas al solar. */
final class Edificios {
    private static Lienzo l;
    private static int ox, oy, oz;

    static void construir(Lienzo lienzo, long semilla, Zona zona) {
        l = lienzo;
        ox = Math.floorDiv(l.x0, 32) * 32;
        oz = Math.floorDiv(l.z0, 32) * 32;
        // En las estaciones, la mitad norte de la celda es la entrada del metro.
        if (Math.floorMod(ox, 128) < 64 && Math.floorMod(oz, 64) == 0) return;
        // No construir encima del camino.
        int m = Math.floorMod(ox, 192);
        if (m + 6 <= 99 && m + 24 >= 93) return;
        int cx = ox / 32, cz = oz / 32;
        oy = 63 + Paisaje.altura(semilla, zona, ox + 15, oz + 15);
        int n = Paisaje.sorteo(semilla, cx, cz, 3, 100);
        switch (zona) {
            case PUEBLO -> {
                if (n < 30) casa(Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_PLANKS, 9, 8, 4);
                else if (n < 50) casa(Blocks.BRICKS, Blocks.STRIPPED_OAK_LOG, Blocks.DARK_OAK_PLANKS, 11, 9, 8);
                else if (n < 62) iglesia();
                else if (n < 72) pozo(Blocks.COBBLESTONE);
                else if (n < 86) tienda();
                else if (n < 94) torre(Blocks.STRIPPED_SPRUCE_LOG, Blocks.BARREL);
            }
            case GRANJA -> {
                if (n < 45) cultivo(n % 3);
                else if (n < 60) casa(Blocks.BIRCH_PLANKS, Blocks.OAK_LOG, Blocks.DARK_OAK_PLANKS, 9, 9, 4);
                else if (n < 75) granero();
                else if (n < 87) corral();
                else silo();
            }
            case BOSQUE -> {
                if (n < 12) casa(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.OAK_PLANKS, 7, 7, 4);
                else if (n < 22) campamento();
                else if (n < 28) torre(Blocks.OAK_LOG, Blocks.OAK_PLANKS);
                else arboles(semilla, 7, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
            }
            case DESIERTO -> {
                if (n < 35) casa(Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SANDSTONE, 9, 8, 4);
                else if (n < 45) pozo(Blocks.SANDSTONE);
                else if (n < 55) campamento();
                else if (n < 80) cactus(semilla);
            }
            case NIEVE -> {
                if (n < 20) iglu();
                else if (n < 40) casa(Blocks.SPRUCE_PLANKS, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SNOW_BLOCK, 9, 7, 4);
                else arboles(semilla, 4, Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
            }
            case COLINAS -> {
                if (n < 18) casa(Blocks.COBBLESTONE, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, 9, 8, 4);
                else if (n < 25) torre(Blocks.STONE_BRICKS, Blocks.COBBLESTONE);
                else arboles(semilla, 3, Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES);
            }
            default -> { }
        }
    }

    private static void p(int x, int y, int z, Block b) { l.poner(ox + x, oy + y, oz + z, b); }

    private static void caja(int x1, int y1, int z1, int x2, int y2, int z2, Block b) {
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) p(x, y, z, b);
    }

    private static void casa(Block muro, Block esquina, Block techo, int ancho, int fondo, int alto) {
        int a = 8, b = 8, c = a + ancho - 1, d = b + fondo - 1;
        caja(a, 0, b, c, 0, d, Blocks.OAK_PLANKS);
        caja(a, 1, b, c, alto, d, muro);
        caja(a + 1, 1, b + 1, c - 1, alto, d - 1, Blocks.AIR);
        for (int x : new int[]{a, c}) for (int z : new int[]{b, d}) caja(x, 1, z, x, alto, z, esquina);
        for (int piso = 0; piso < alto; piso += 4) {
            for (int x = a + 2; x < c - 1; x += 3) { p(x, piso + 2, d, Blocks.GLASS); p(x, piso + 2, b, Blocks.GLASS); }
            p(a, piso + 2, b + fondo / 2, Blocks.GLASS);
            p(c, piso + 2, b + fondo / 2, Blocks.GLASS);
        }
        if (alto > 4) {
            caja(a + 1, 4, b + 1, c - 1, 4, d - 1, Blocks.OAK_PLANKS);
            for (int i = 0; i < 4; i++) { p(c - 1, 4, b + 2 + i, Blocks.AIR); caja(c - 1, 1, b + 2 + i, c - 1, i + 1, b + 2 + i, Blocks.OAK_PLANKS); }
        }
        // puerta
        caja(a + ancho / 2, 1, b, a + ancho / 2, 2, b, Blocks.AIR);
        for (int i = 0; i <= Math.min(ancho, fondo) / 2; i++) caja(a - 1 + i, alto + 1 + i, b - 1 + i, c + 1 - i, alto + 1 + i, d + 1 - i, techo);
        l.cofre(ox + a + 1, oy + 1, oz + d - 1);
        p(a + 2, 1, d - 1, Blocks.CRAFTING_TABLE);
        p(a + 3, 1, d - 1, Blocks.FURNACE);
        p(a + 1, 1, b + 1, Blocks.BOOKSHELF);
        p(a + 1, alto, b + 2, Blocks.COBWEB);
    }

    private static void iglesia() {
        casa(Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.DEEPSLATE_TILES, 11, 15, 5);
        caja(11, 6, 8, 15, 16, 12, Blocks.STONE_BRICKS);
        caja(12, 12, 9, 14, 14, 11, Blocks.AIR);
        p(13, 14, 10, Blocks.BELL);
        caja(13, 17, 10, 13, 20, 10, Blocks.DARK_OAK_PLANKS);
        caja(12, 19, 10, 14, 19, 10, Blocks.DARK_OAK_PLANKS);
    }

    private static void tienda() {
        casa(Blocks.TERRACOTTA, Blocks.STRIPPED_OAK_LOG, Blocks.SMOOTH_STONE, 13, 9, 4);
        caja(10, 1, 8, 12, 2, 8, Blocks.GLASS);
        for (int x = 8; x <= 20; x++) p(x, 3, 7, x % 2 == 0 ? Blocks.CONCRETE.red() : Blocks.CONCRETE.white());
        caja(10, 1, 12, 17, 1, 12, Blocks.BARREL);
        l.cofre(ox + 18, oy + 1, oz + 15);
    }

    private static void pozo(Block piedra) {
        caja(11, 0, 11, 19, 0, 19, Blocks.GRAVEL);
        caja(13, 1, 13, 17, 1, 17, piedra);
        caja(14, 0, 14, 16, 1, 16, Blocks.WATER);
        for (int x : new int[]{13, 17}) for (int z : new int[]{13, 17}) caja(x, 2, z, x, 3, z, Blocks.OAK_FENCE);
        caja(13, 4, 13, 17, 4, 17, piedra);
    }

    private static void torre(Block poste, Block piso) {
        for (int x : new int[]{12, 18}) for (int z : new int[]{12, 18}) caja(x, 1, z, x, 10, z, poste);
        caja(11, 8, 11, 19, 8, 19, piso);
        for (int y = 1; y <= 8; y++) { p(15, y, 12, poste); p(15, y, 13, Blocks.SCAFFOLDING); }
        caja(11, 11, 11, 19, 11, 19, piso);
        l.cofre(ox + 17, oy + 9, oz + 17);
    }

    private static void cultivo(int tipo) {
        Block planta = tipo == 0 ? Blocks.WHEAT : tipo == 1 ? Blocks.CARROTS : Blocks.POTATOES;
        caja(5, 1, 5, 25, 1, 25, Blocks.OAK_FENCE);
        caja(6, 1, 6, 24, 1, 24, Blocks.AIR);
        for (int x = 6; x <= 24; x++) {
            if (x % 6 == 3) caja(x, 0, 6, x, 0, 24, Blocks.WATER);
            else { caja(x, 0, 6, x, 0, 24, Blocks.FARMLAND); caja(x, 1, 6, x, 1, 24, planta); }
        }
        caja(14, 1, 5, 16, 1, 5, Blocks.AIR);
        caja(12, 1, 15, 12, 2, 15, Blocks.OAK_FENCE);
        p(12, 3, 15, Blocks.HAY_BLOCK);
        p(12, 4, 15, Blocks.CARVED_PUMPKIN);
    }

    private static void granero() {
        casa(Blocks.DYED_TERRACOTTA.red(), Blocks.STRIPPED_SPRUCE_LOG, Blocks.DARK_OAK_PLANKS, 13, 15, 6);
        caja(13, 1, 8, 15, 4, 8, Blocks.AIR);
        caja(9, 4, 9, 11, 4, 21, Blocks.OAK_PLANKS);
        caja(9, 1, 17, 11, 2, 19, Blocks.HAY_BLOCK);
        caja(17, 1, 19, 19, 1, 21, Blocks.HAY_BLOCK);
        l.cofre(ox + 19, oy + 1, oz + 17);
    }

    private static void corral() {
        caja(6, 1, 6, 22, 1, 22, Blocks.OAK_FENCE);
        caja(7, 1, 7, 21, 1, 21, Blocks.AIR);
        caja(13, 1, 6, 15, 1, 6, Blocks.AIR);
        caja(8, 0, 8, 20, 0, 20, Blocks.COARSE_DIRT);
        caja(17, 1, 18, 19, 1, 20, Blocks.HAY_BLOCK);
        p(9, 1, 20, Blocks.WATER_CAULDRON);
    }

    private static void silo() {
        caja(12, 1, 12, 18, 14, 18, Blocks.STONE_BRICKS);
        caja(13, 1, 13, 17, 13, 17, Blocks.AIR);
        caja(14, 15, 14, 16, 15, 16, Blocks.STONE_BRICKS);
        caja(13, 1, 13, 17, 2, 17, Blocks.HAY_BLOCK);
        caja(15, 1, 12, 15, 4, 16, Blocks.AIR);
        l.cofre(ox + 16, oy + 3, oz + 16);
    }

    private static void campamento() {
        p(15, 1, 15, Blocks.CAMPFIRE);
        for (int i = 0; i < 3; i++) {
            caja(9 + i, 1 + i, 12, 9 + i, 1 + i, 17, Blocks.WOOL.green());
            caja(13 - i, 1 + i, 12, 13 - i, 1 + i, 17, Blocks.WOOL.green());
        }
        l.cofre(ox + 11, oy + 1, oz + 16);
        caja(18, 1, 14, 18, 1, 16, Blocks.SPRUCE_LOG);
        p(19, 1, 19, Blocks.BARREL);
    }

    private static void iglu() {
        caja(12, 1, 12, 18, 3, 18, Blocks.SNOW_BLOCK);
        caja(13, 4, 13, 17, 4, 17, Blocks.SNOW_BLOCK);
        caja(13, 1, 13, 17, 3, 17, Blocks.AIR);
        caja(15, 1, 12, 15, 2, 12, Blocks.AIR);
        p(13, 1, 17, Blocks.LANTERN);
        l.cofre(ox + 17, oy + 1, oz + 17);
    }

    private static void arboles(long semilla, int cuantos, Block tronco, Block hojas) {
        for (int i = 0; i < cuantos; i++) {
            int x = 6 + Paisaje.sorteo(semilla, ox, oz, 20 + i, 19), z = 6 + Paisaje.sorteo(semilla, ox, oz, 40 + i, 19);
            int alto = 4 + Paisaje.sorteo(semilla, ox, oz, 60 + i, 3);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int y = alto - 2; y <= alto + 1; y++) {
                int radio = y >= alto ? 1 : 2;
                if (Math.abs(dx) <= radio && Math.abs(dz) <= radio && Math.abs(dx) + Math.abs(dz) < radio * 2) l.hoja(ox + x + dx, oy + y, oz + z + dz, hojas);
            }
            caja(x, 1, z, x, alto, z, tronco);
        }
    }

    private static void cactus(long semilla) {
        for (int i = 0; i < 5; i++) {
            int x = 6 + Paisaje.sorteo(semilla, ox, oz, 80 + i, 19), z = 6 + Paisaje.sorteo(semilla, ox, oz, 90 + i, 19);
            caja(x, 1, z, x, 1 + i % 3, z, Blocks.CACTUS);
        }
    }
}
