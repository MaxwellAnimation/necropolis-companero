package com.necropolis.tren;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class TrenesCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(Trenes.VAGON, NoopRenderer::new);
        EntityRendererRegistry.register(Trenes.ASIENTO, NoopRenderer::new);
    }
}
