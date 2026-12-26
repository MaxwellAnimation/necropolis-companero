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
            s.runCommand("gamemode spectator @a");
            s.runCommand("tp @a 200 90 32");
            juego.waitTicks(400);
            medir(juego, s, "LEJOS");
            s.runCommand("tp @a 24 29 15.5 180 20");
            juego.waitTicks(100);
            medir(juego, s, "ANDEN");
            juego.takeScreenshot("anden");
            s.runCommand("tp @a 48 70 14 180 20");
            juego.waitTicks(100);
            medir(juego, s, "CALLE");
            juego.takeScreenshot("calle");
            // compañero arriba, jugador abajo: debe bajar la escalera
            s.runCommand("gamemode creative @a");
            s.runCommand("tp @a 24 27 15.5");
            s.runCommand("summon necropolis_companero:superviviente 19 64 20");
            for (int i = 0; i < 6; i++) {
                juego.waitTicks(60);
                s.runCommand("execute as @e[type=necropolis_companero:superviviente] run data get entity @s Pos");
            }
            juego.takeScreenshot("companero");
        }
    }

    private void medir(ClientGameTestContext juego, net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext s, String momento) {
        System.out.println("PRUEBA " + momento);
        s.runCommand("execute as @e[type=ciudad_infinita:vagon] run data get entity @s Pos");
        s.runCommand("execute if block 24 25 11 minecraft:rail");
        s.runCommand("execute if block 48 64 -1 minecraft:rail");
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
