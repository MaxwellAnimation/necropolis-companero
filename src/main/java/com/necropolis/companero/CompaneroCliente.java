package com.necropolis.companero;

import net.fabricmc.api.ClientModInitializer;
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
    }

    private static class Dibujo extends HumanoidMobRenderer<Superviviente, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
        private static final Identifier PIEL = Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");

        Dibujo(EntityRendererProvider.Context contexto) {
            super(contexto, new HumanoidModel<>(contexto.bakeLayer(ModelLayers.PLAYER)), 0.5f);
        }

        @Override
        public HumanoidRenderState createRenderState() {
            return new HumanoidRenderState();
        }

        @Override
        public Identifier getTextureLocation(HumanoidRenderState estado) {
            return PIEL;
        }
    }
}
