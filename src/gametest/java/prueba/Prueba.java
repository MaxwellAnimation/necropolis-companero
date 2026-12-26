package prueba;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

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
            juego.waitTicks(200);
            juego.tryClickScreenButton("gui.jeg.magazine_mode.confirm");
            juego.waitTicks(10);
            medir(juego, s, "AL APARECER");
            System.out.println("PRUEBA INVENTARIO " + juego.computeOnClient(c -> {
                String texto = "";
                for (int i = 0; i < c.player.getInventory().getContainerSize(); i++) {
                    var pila = c.player.getInventory().getItem(i);
                    if (String.valueOf(pila.getItem()).contains("jeg")) texto += " | " + pila.getCount() + " " + pila.getItem() + " " + pila.getComponentsPatch();
                }
                return texto;
            }));
            aqui(s, "tp @s 14 64 27 -135 15");
            juego.waitTicks(100);
            juego.takeScreenshot("entrada");
            aqui(s, "tp @s 62 66 9 130 20");
            juego.waitTicks(60);
            juego.takeScreenshot("tren_calle");
            // compañero arriba, jugador en el andén: debe bajar
            aqui(s, "tp @s 8 26 15.5 -110 5");
            juego.waitTicks(60);
            juego.takeScreenshot("tren_metro");
            aqui(s, "summon necropolis_companero:superviviente 19 64 19");
            for (int i = 0; i < 8; i++) {
                juego.waitTicks(40);
                aqui(s, "execute as @e[type=necropolis_companero:superviviente,limit=1] run data get entity @s Pos");
            }
            aqui(s, "tp @s 30 64 19 90 10");
            aqui(s, "summon necropolis_companero:superviviente 27 64 19 {Rotation:[-90f,0f],equipment:{head:{id:\"minecraft:iron_helmet\"},chest:{id:\"minecraft:iron_chestplate\"}}}");
            juego.waitTicks(12);
            juego.takeScreenshot("saludo");
            juego.waitTicks(170);
            juego.takeScreenshot("gesto_1");
            juego.waitTicks(100);
            juego.takeScreenshot("gesto_2");
            // subir al tren: de pie mientras avanza, y sentado
            aqui(s, "execute as @e[type=ciudad_infinita:vagon,sort=nearest,limit=1] at @s run tp @p ~2 ~1.1 ~ -90 10");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(50);
                relativo(juego, "DE PIE " + i);
            }
            juego.takeScreenshot("de_pie");
            aqui(s, "ride @s mount @e[type=ciudad_infinita:asiento,limit=1,sort=nearest]");
            for (int i = 0; i < 5; i++) {
                juego.waitTicks(60);
                relativo(juego, "SENTADO " + i);
            }
            juego.takeScreenshot("sentado");
        }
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

    private void aqui(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext s, String orden) {
        s.runCommand("execute as @p at @s run " + orden);
    }

    private void medir(ClientGameTestContext juego, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext s, String momento) {
        System.out.println("PRUEBA " + momento);
        aqui(s, "execute if block 0 -63 0 minecraft:bedrock");
        aqui(s, "execute if block 8 -63 8 minecraft:stone");
        aqui(s, "data get storage necropolis:mem c");
        aqui(s, "execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos");
        aqui(s, "execute if block 24 25 11 minecraft:rail");
        aqui(s, "execute if block 48 64 -1 minecraft:rail");
        juego.waitTicks(5);
        System.out.println("PRUEBA " + momento + " " + juego.computeOnClient(c -> {
            int vagones = 0, piezas = 0;
            for (var e : c.level.entitiesForRendering()) {
                String t = e.getType().toString();
                if (t.contains("vagon")) vagones++;
                if (t.contains("block_display")) piezas++;
            }
            return "cliente ve vagones=" + vagones + " piezas=" + piezas + " jugador=" + c.player.position();
        }));
    }
}
