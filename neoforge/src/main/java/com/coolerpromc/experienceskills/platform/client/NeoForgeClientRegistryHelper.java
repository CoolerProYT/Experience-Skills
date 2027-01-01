package com.coolerpromc.experienceskills.platform.client;

import com.coolerpromc.experienceskills.platform.services.client.IClientRegistryHelper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class NeoForgeClientRegistryHelper implements IClientRegistryHelper {
    private final List<EntityRendererEntry> entityRenderers = new ArrayList<>();
    private final List<GuiLayerEntry> guiLayers = new ArrayList<>();

    @Override
    public void registerEntityRenderer(ResourceLocation entityTypeId, EntityRendererProvider<?> provider) {
        this.entityRenderers.add(new EntityRendererEntry(entityTypeId, provider));
    }

    @Override
    public void registerGuiLayer(ResourceLocation id, ModGuiLayer layer) {
        this.guiLayers.add(new GuiLayerEntry(id, layer));
    }


    @Override
    public void applyEntityRendererRegistrations(EntityRendererRegistrar registrar) {
        for (EntityRendererEntry entry : this.entityRenderers) {
            entry.register(registrar);
        }
    }

    @Override
    public void applyGuiLayerRegistrations(GuiLayerRegistrar registrar) {
        for (GuiLayerEntry entry : this.guiLayers) {
            entry.register(registrar);
        }
    }


    private record EntityRendererEntry(ResourceLocation entityTypeId, EntityRendererProvider<?> provider) {
        private void register(EntityRendererRegistrar registrar) {
            registrar.register(this.entityTypeId, this.provider);
        }
    }

    private record GuiLayerEntry(ResourceLocation id, ModGuiLayer layer) {
        private void register(GuiLayerRegistrar registrar) {
            registrar.register(this.id, this.layer);
        }
    }

}
