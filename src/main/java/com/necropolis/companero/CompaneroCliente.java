package com.necropolis.companero;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.text2speech.Narrator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

public class CompaneroCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Companero.SUPERVIVIENTE, Dibujo::new);
        KeyMapping hablar = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.necropolis_companero.hablar", InputConstants.KEY_V, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(juego -> Oido.tecla(juego, hablar.isDown()));
        ClientReceiveMessageEvents.GAME.register((mensaje, encima) -> {
            Config config = Config.leer();
            String prefijo = "<" + config.nombreLimpio() + "> ";
            String texto = mensaje.getString();
            if (config.voz && !"openai".equals(config.proveedor) && texto.startsWith(prefijo)) {
                Narrator.getNarrator().say(texto.substring(prefijo.length()), false, 1.0f);
            }
        });
    }

    private static class Dibujo extends HumanoidMobRenderer<Superviviente, Estado, HumanoidModel<Estado>> {
        Dibujo(EntityRendererProvider.Context contexto) {
            super(contexto, new HumanoidModel<>(contexto.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        }

        @Override
        public Estado createRenderState() {
            return new Estado();
        }

        @Override
        public void extractRenderState(Superviviente compa, Estado estado, float parcial) {
            super.extractRenderState(compa, estado, parcial);
            estado.skin = compa.getSkin();
        }

        @Override
        public Identifier getTextureLocation(Estado estado) {
            return Identifier.fromNamespaceAndPath(Companero.ID, "textures/entity/skin" + (estado.skin + 1) + ".png");
        }
    }

    private static class Estado extends HumanoidRenderState {
        int skin;
    }
}
