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
    /** o = contorno, # = agua, * = brillo. Punta arriba y base redonda. */
    private static final String[] GOTA = {
        "....o....",
        "...o#o...",
        "...o#o...",
        "..o###o..",
        ".o#*###o.",
        ".o#*###o.",
        ".o#####o.",
        "..o###o..",
        "...ooo...",
    };
    private static int sed = -1, energia = -1;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Sed.TIPO, (dato, contexto) -> {
            sed = dato.valor();
            energia = dato.energia();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((conexion, cliente) -> sed = energia = -1);
        HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, Identifier.fromNamespaceAndPath("necropolis", "sed"),
                (g, tiempo) -> dibujar(g));
    }

    /** Barra amarilla de energía sobre los corazones; solo aparece cuando no está llena. */
    private static void energia(GuiGraphicsExtractor g, boolean conArmadura) {
        if (energia < 0 || energia >= 100) return;
        int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - (conArmadura ? 56 : 46);
        g.fill(x, y, x + 81, y + 5, 0xFF1A1A1A);
        g.fill(x + 1, y + 1, x + 1 + 79 * energia / 100, y + 4, energia < 25 ? 0xFFE0502F : 0xFFF2C12E);
    }

    private static void dibujar(GuiGraphicsExtractor g) {
        var jugador = Minecraft.getInstance().player;
        if (sed < 0 || jugador == null || jugador.isCreative() || jugador.isSpectator()) return;
        int derecha = g.guiWidth() / 2 + 91, y = g.guiHeight() - 49;
        // Bajo el agua las burbujas ocupan ese sitio: las gotas suben una fila.
        if (jugador.isUnderWater() || jugador.getAirSupply() < jugador.getMaxAirSupply()) y -= 10;
        energia(g, jugador.getArmorValue() > 0);
        int medias = (sed + 4) / 5;
        for (int i = 0; i < 10; i++) {
            int x = derecha - i * 8 - 9;
            int llena = medias - i * 2; // 2 o más: entera; 1: media
            for (int fila = 0; fila < GOTA.length; fila++) {
                for (int col = 0; col < 9; col++) {
                    char punto = GOTA[fila].charAt(col);
                    if (punto == '.') continue;
                    boolean agua = llena >= 2 || llena == 1 && col >= 4;
                    int color = punto == 'o' ? 0xFF0B2A4A : !agua ? 0xFF3A3A3A : punto == '*' ? 0xFFD6F6FF : 0xFF35C5F4;
                    g.fill(x + col, y + fila, x + col + 1, y + fila + 1, color);
                }
            }
        }
    }
}
