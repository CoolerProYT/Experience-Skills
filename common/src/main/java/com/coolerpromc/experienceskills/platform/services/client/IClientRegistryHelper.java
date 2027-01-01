package com.coolerpromc.experienceskills.platform.services.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public interface IClientRegistryHelper {
    void registerEntityRenderer(ResourceLocation entityTypeId, EntityRendererProvider<?> provider);
    void registerGuiLayer(ResourceLocation id, ModGuiLayer layer);

    void applyEntityRendererRegistrations(EntityRendererRegistrar registrar);
    void applyGuiLayerRegistrations(GuiLayerRegistrar registrar);

    interface EntityRendererRegistrar {
        void register(ResourceLocation entityTypeId, EntityRendererProvider<?> provider);
    }
    interface GuiLayerRegistrar {
        void register(ResourceLocation id, ModGuiLayer layer);
    }
    @FunctionalInterface
    interface ModGuiLayer {
        void render(GuiGraphics graphics);
    }
}
