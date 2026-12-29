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
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.util.Mth;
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
            if (!texto.startsWith(prefijo)) for (String otro : Persona.NOMBRES) {
                if (!otro.isEmpty() && texto.startsWith("<" + otro + "> ")) prefijo = "<" + otro + "> ";
            }
            if (config.voz && !"openai".equals(config.proveedor) && texto.startsWith(prefijo)) {
                Narrator.getNarrator().say(texto.substring(prefijo.length()), false, 1.0f);
            }
        });
    }

    private static class Dibujo extends HumanoidMobRenderer<Superviviente, Estado, Modelo> {
        Dibujo(EntityRendererProvider.Context contexto) {
            super(contexto, new Modelo(contexto.bakeLayer(ModelLayers.PLAYER)), 0.5f);
            addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, contexto.getModelSet(), Modelo::new),
                    contexto.getEquipmentRenderer()));
        }

        @Override
        public Estado createRenderState() {
            return new Estado();
        }

        @Override
        public void extractRenderState(Superviviente compa, Estado estado, float parcial) {
            super.extractRenderState(compa, estado, parcial);
            estado.skin = compa.getSkin();
            estado.gesto = compa.gestoActual();
            estado.avance = compa.avanceGesto(parcial);
            estado.corriendo = compa.isSprinting();
            estado.enAire = !compa.onGround() && !compa.isInWater();
        }

        @Override
        public Identifier getTextureLocation(Estado estado) {
            return Identifier.fromNamespaceAndPath(Companero.ID, "textures/entity/skin" + (estado.skin + 1) + ".png");
        }
    }

    /** Los gestos se suman encima de la animación normal: las piernas siguen caminando, corriendo o saltando. */
    private static class Modelo extends HumanoidModel<Estado> {
        Modelo(ModelPart raiz) {
            super(raiz);
        }

        @Override
        public void setupAnim(Estado e) {
            super.setupAnim(e);
            float t = e.avance;
            if (e.enAire) {
                leftArm.zRot -= 0.35f;
                rightArm.zRot += 0.35f;
                rightLeg.xRot -= 0.35f;
                leftLeg.xRot += 0.2f;
            } else if (e.corriendo) {
                body.xRot += 0.18f;
                head.z -= 2.0f;
                body.z -= 0.5f;
                rightArm.z -= 1.5f;
                leftArm.z -= 1.5f;
            } else if (e.gesto == 0) {
                // respiración
                float aire = Mth.sin(e.ageInTicks * 0.08f) * 0.04f;
                head.xRot += aire * 0.5f;
                rightArm.zRot += aire;
                leftArm.zRot -= aire;
            }
            switch (e.gesto) {
                case Superviviente.SALUDAR -> {
                    rightArm.xRot = -2.8f;
                    rightArm.zRot = 0.35f + Mth.sin(t * 0.6f) * 0.45f;
                    head.zRot += 0.12f;
                }
                case Superviviente.HABLAR -> {
                    head.xRot += Mth.sin(t * 0.45f) * 0.12f;
                    leftArm.xRot = -0.7f + Mth.sin(t * 0.3f) * 0.35f;
                    leftArm.zRot = -0.3f + Mth.cos(t * 0.23f) * 0.2f;
                }
                case Superviviente.COMER -> {
                    rightArm.xRot = -1.75f + Mth.sin(t * 1.2f) * 0.15f;
                    rightArm.yRot = -0.5f;
                    head.xRot += Mth.sin(t * 1.2f) * 0.07f;
                }
                case Superviviente.ESTIRAR -> {
                    float alto = Mth.sin(Math.min(t / 40.0f, 1.0f) * Mth.PI);
                    rightArm.xRot -= 2.9f * alto;
                    leftArm.xRot -= 2.9f * alto;
                    head.xRot -= 0.4f * alto;
                }
                case Superviviente.RASCARSE -> {
                    leftArm.xRot = -2.55f;
                    leftArm.yRot = 0.45f;
                    leftArm.zRot = 0.15f + Mth.sin(t * 1.4f) * 0.08f;
                    head.zRot -= 0.18f;
                }
                case Superviviente.CELEBRAR -> {
                    float golpe = Math.abs(Mth.sin(t * 0.4f));
                    rightArm.xRot = -2.4f - golpe * 0.6f;
                    rightArm.zRot = -0.2f;
                }
                default -> {}
            }
        }
    }

    private static class Estado extends HumanoidRenderState {
        int skin, gesto;
        float avance;
        boolean corriendo, enAire;
    }
}
