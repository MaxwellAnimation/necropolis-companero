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
            aqui(s, "tp @s 100 80 32");
            juego.waitTicks(300);
            medir(juego, s, "TRAS GENERAR");
            aqui(s, "tp @s 24 64 24 180 10");
            juego.waitTicks(100);
            medir(juego, s, "ENTRADA");
            juego.takeScreenshot("entrada");
            aqui(s, "tp @s 48 66 14 150 15");
            juego.waitTicks(80);
            juego.takeScreenshot("superficie");
            aqui(s, "tp @s 24 27 15.5 150 10");
            juego.waitTicks(100);
            medir(juego, s, "ANDEN");
            juego.takeScreenshot("anden");
            // compañero arriba, jugador abajo: debe llegar
            aqui(s, "summon necropolis_companero:superviviente 19 64 20");
            for (int i = 0; i < 5; i++) {
                juego.waitTicks(60);
                aqui(s, "execute as @e[type=necropolis_companero:superviviente,limit=1] run data get entity @s Pos");
            }
            juego.takeScreenshot("companero");
        }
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
