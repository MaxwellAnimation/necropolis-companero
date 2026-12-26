package prueba;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseRailBlock;

public class Prueba implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext juego) {
        var constructor = juego.worldBuilder();
        constructor.adjustSettings(estado -> {
            for (var tipo : estado.getNormalPresetList()) {
                if (String.valueOf(tipo.preset()).contains("ciudad_infinita")) estado.setWorldType(tipo);
            }
        });
        try (TestSingleplayerContext mundo = constructor.create()) {
            var s = mundo.getServer();
            juego.waitTicks(100);
            s.runCommand("gamemode creative @a");
            s.runCommand("difficulty peaceful");
            juego.waitTicks(200);
            juego.tryClickScreenButton("gui.jeg.magazine_mode.confirm");
            juego.waitTicks(10);

            // Vías: ¿hay riel en toda la distancia visible?
            rieles(juego, "AL APARECER");
            // ¿Cuántas veces pasa un tren de superficie en 60 segundos?
            aqui(s, "tp @s 30 66 9 -120 12");
            for (int i = 0; i < 12; i++) {
                juego.waitTicks(100);
                trenes(juego, "CALLE " + i);
                if (i == 2) juego.takeScreenshot("calle");
            }
            esperarTren(juego, 48, 64, "calle_tren_en_anden", s, "tp @s 24 68 9 -115 15");
            aqui(s, "tp @s 0 75 -1 -90 25");
            juego.waitTicks(60);
            juego.takeScreenshot("via_larga");
            rieles(juego, "VIA");
            aqui(s, "tp @s 2 65 26.5 -90 25");
            juego.waitTicks(60);
            juego.takeScreenshot("entrada");
            aqui(s, "tp @s 22 47 26.5 -90 30");
            juego.waitTicks(30);
            juego.takeScreenshot("escalera");
            aqui(s, "tp @s 3 27 21 -83 8");
            juego.waitTicks(60);
            juego.takeScreenshot("sala_metro");
            aqui(s, "tp @s 61 27 17 100 8");
            juego.waitTicks(30);
            juego.takeScreenshot("sala_metro_otro_lado");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(100);
                trenes(juego, "METRO " + i);
            }
            esperarTren(juego, 24, 25, "metro_en_anden", s, "tp @s 4 28 21 -60 12");
            // subir al metro: de pie y sentado
            aqui(s, "execute as @e[type=ciudad_infinita:vagon,sort=nearest,limit=1] at @s run tp @p ~2 ~1.1 ~ -90 10");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(50);
                relativo(juego, "DE PIE " + i);
            }
            juego.takeScreenshot("de_pie");
            aqui(s, "ride @s mount @e[type=ciudad_infinita:asiento,limit=1,sort=nearest]");
            for (int i = 0; i < 4; i++) {
                juego.waitTicks(100);
                relativo(juego, "SENTADO " + i);
                rieles(juego, "VIAJANDO " + i);
            }
            juego.takeScreenshot("sentado");
        }
    }

    /** Espera a que un tren esté detenido en la estación y saca la foto. */
    private void esperarTren(ClientGameTestContext juego, int x, int y, String foto, TestServerContext s, String desde) {
        aqui(s, desde);
        for (int i = 0; i < 90; i++) {
            juego.waitTicks(20);
            boolean esta = juego.computeOnClient(c -> {
                for (var e : c.level.entitiesForRendering()) {
                    if (e.getType().toString().contains("vagon") && Math.abs(e.getX() - x) < 1.5 && Math.abs(e.getY() - y) < 1) return true;
                }
                return false;
            });
            if (esta) {
                juego.waitTicks(30);
                juego.takeScreenshot(foto);
                System.out.println("PRUEBA " + foto + " llego tras " + i + " s");
                return;
            }
        }
        juego.takeScreenshot(foto);
        System.out.println("PRUEBA " + foto + " NO LLEGO");
    }

    private void trenes(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA " + momento + " " + juego.computeOnClient(c -> {
            String texto = "jugador=" + c.player.blockPosition().toShortString();
            for (var e : c.level.entitiesForRendering()) {
                if (e.getType().toString().contains("vagon")) {
                    texto += " | tren x=" + Math.round(e.getX()) + " y=" + Math.round(e.getY()) + " z=" + e.getZ() + " piezas=" + e.getPassengers().size();
                }
            }
            return texto;
        }));
    }

    /** Cuenta, en los trozos que el cliente tiene cargados, cuántos metros de vía faltan. */
    private void rieles(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA RIELES " + momento + " " + juego.computeOnClient(c -> {
            String texto = "";
            int px = c.player.getBlockX(), fila = Math.floorDiv(c.player.getBlockZ() + 32, 64) * 64;
            for (int[] linea : new int[][]{{64, fila - 1}, {25, fila + 11}}) {
                int cargados = 0, faltan = 0, primero = 0;
                for (int x = px - 160; x <= px + 160; x++) {
                    if (!c.level.getChunkSource().hasChunk(x >> 4, linea[1] >> 4)) continue;
                    cargados++;
                    if (!(c.level.getBlockState(new BlockPos(x, linea[0], linea[1])).getBlock() instanceof BaseRailBlock)) {
                        if (faltan++ == 0) primero = x;
                    }
                }
                texto += "y=" + linea[0] + " cargados=" + cargados + " sin_riel=" + faltan + (faltan > 0 ? " desde_x=" + primero : "") + "; ";
            }
            return texto;
        }));
    }

    private void relativo(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA " + momento + " " + juego.computeOnClient(c -> {
            String texto = "sentado=" + c.player.isPassenger() + " jugador=" + c.player.position();
            for (var e : c.level.entitiesForRendering()) {
                if (e.getType().toString().contains("vagon") && Math.abs(e.getX() - c.player.getX()) < 40 && Math.abs(e.getY() - c.player.getY()) < 6) {
                    texto += " respecto_al_tren=" + c.player.position().subtract(e.position()) + " tren_x=" + e.getX();
                }
            }
            return texto;
        }));
    }

    private void aqui(TestServerContext s, String orden) {
        s.runCommand("execute as @p at @s run " + orden);
    }
}
