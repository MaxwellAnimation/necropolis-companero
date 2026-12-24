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
