package com.necropolis.mundo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Diez gotas encima de la comida: celestes si has tomado agua, vacías si tienes sed. */
public class SedCliente implements ClientModInitializer {
    private static final String[] GOTA = {
        "....#....",
        "...###...",
        "...###...",
        "..#####..",
        ".#######.",
        ".#######.",
        ".#######.",
        "..#####..",
        ".........",
    };
    private static int sed = -1;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Sed.TIPO, (dato, contexto) -> sed = dato.valor());
        ClientPlayConnectionEvents.DISCONNECT.register((conexion, cliente) -> sed = -1);
        HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, Identifier.fromNamespaceAndPath("necropolis", "sed"),
                (g, tiempo) -> dibujar(g));
    }

    private static void dibujar(GuiGraphicsExtractor g) {
        var jugador = Minecraft.getInstance().player;
        if (sed < 0 || jugador == null || jugador.isCreative() || jugador.isSpectator()) return;
        int derecha = g.guiWidth() / 2 + 91, y = g.guiHeight() - 49;
        // Bajo el agua las burbujas ocupan ese sitio: las gotas suben una fila.
        if (jugador.isUnderWater() || jugador.getAirSupply() < jugador.getMaxAirSupply()) y -= 10;
        int medias = (sed + 4) / 5;
        for (int i = 0; i < 10; i++) {
            int x = derecha - i * 8 - 9;
            int llena = medias - i * 2; // 2 o más: entera; 1: media
            for (int fila = 0; fila < GOTA.length; fila++) {
                for (int col = 0; col < 9; col++) {
                    if (!dentro(col, fila)) continue;
                    boolean borde = !dentro(col - 1, fila) || !dentro(col + 1, fila) || !dentro(col, fila - 1) || !dentro(col, fila + 1);
                    int color = borde ? 0xFF0B2A4A
                            : llena >= 2 || llena == 1 && col >= 4 ? (col == 3 && fila >= 4 && fila <= 5 ? 0xFFD6F6FF : 0xFF35C5F4) : 0xFF3A3A3A;
                    g.fill(x + col, y + fila, x + col + 1, y + fila + 1, color);
                }
            }
        }
    }

    private static boolean dentro(int col, int fila) {
        return fila >= 0 && fila < GOTA.length && col >= 0 && col < 9 && GOTA[fila].charAt(col) == '#';
    }
}
