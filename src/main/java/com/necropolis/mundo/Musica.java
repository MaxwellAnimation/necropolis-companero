package com.necropolis.mundo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Música propia: cambia según sea de día, de noche o estés en tu refugio. */
final class Musica {
    private Musica() {}

    private static final Map<UUID, Integer> proxima = new HashMap<>();

    static void registrar() {
        ServerTickEvents.END_SERVER_TICK.register(Musica::tick);
    }

    private static void tick(MinecraftServer s) {
        int t = s.getTickCount();
        if (t % 100 != 0) return;
        for (ServerPlayer j : s.getPlayerList().getPlayers()) {
            if (!Vias.esCiudad(j.level()) || t < proxima.getOrDefault(j.getUUID(), 600)) continue;
            var base = Base.base(j);
            String pista = base != null && base.closerThan(j.blockPosition(), 24) ? "refugio" : j.level().isDarkOutside() || j.getY() < 50 ? "noche" : "ciudad";
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),
                    "execute as " + j.getStringUUID() + " at @s run playsound necropolis:musica." + pista + " record @s ~ ~ ~ 0.7");
            // Cada pista seguida de un buen rato de silencio.
            proxima.put(j.getUUID(), t + 4800);
        }
    }
}
