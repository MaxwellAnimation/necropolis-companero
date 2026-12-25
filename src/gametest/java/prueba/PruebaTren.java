package prueba;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class PruebaTren implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext juego) {
        try (TestSingleplayerContext mundo = juego.worldBuilder().create()) {
            var servidor = mundo.getServer();
            juego.waitTicks(40);
            servidor.runCommand("tp @a 0.5 121 0.5");
            servidor.runCommand("fill -2 119 -2 2 119 2 minecraft:stone");
            servidor.runCommand("execute positioned 0.5 119 0.5 run function necropolis:tren/crear_metro");
            juego.waitTicks(20);
            servidor.runCommand("tp @a 2.5 120.2 0.5 -90 10");
            juego.waitTicks(40);
            medir(juego, "DE PIE PARADO");
            juego.takeScreenshot("parado");
            juego.waitTicks(220);
            medir(juego, "DE PIE EN MARCHA");
            juego.takeScreenshot("marcha");
            servidor.runCommand("ride @p mount @e[type=ciudad_infinita:asiento,limit=1,sort=nearest]");
            juego.waitTicks(100);
            medir(juego, "SENTADO");
            juego.takeScreenshot("sentado");
        }
    }

    private void medir(ClientGameTestContext juego, String momento) {
        System.out.println("PRUEBA " + juego.computeOnClient(c -> {
            var tren = c.level.entitiesForRendering();
            String texto = momento + " jugador=" + c.player.position() + " sentado=" + c.player.isPassenger();
            for (var e : tren) {
                if (e.getType().toString().contains("vagon")) texto += " tren=" + e.position();
            }
            return texto;
        }));
    }
}
