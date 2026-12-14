package com.coolerpromc.experienceskills.platform.client;

import com.coolerpromc.experienceskills.platform.services.client.IClientRegistryHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public class NeoForgeClientRegistryHelper implements IClientRegistryHelper {
    private final List<EntityRendererEntry> entityRenderers = new ArrayList<>();
    private final List<GuiLayerEntry> guiLayers = new ArrayList<>();
    private final List<ItemTintSourceEntry> itemTintSources = new ArrayList<>();

    @Override
    public void registerEntityRenderer(Identifier entityTypeId, EntityRendererProvider<?> provider) {
        this.entityRenderers.add(new EntityRendererEntry(entityTypeId, provider));
    }

    @Override
    public void registerGuiLayer(Identifier id, ModGuiLayer layer) {
        this.guiLayers.add(new GuiLayerEntry(id, layer));
    }

    @Override
    public void registerItemTintSource(Identifier id, MapCodec<? extends ItemTintSource> mapCodec) {
        this.itemTintSources.add(new ItemTintSourceEntry(id, mapCodec));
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

    @Override
    public void applyItemTintSourceRegistrations(ItemTintSourceRegistrar registrar) {
        for (ItemTintSourceEntry entry : itemTintSources) {
            entry.register(registrar);
        }
    }

    private record EntityRendererEntry(Identifier entityTypeId, EntityRendererProvider<?> provider) {
        private void register(EntityRendererRegistrar registrar) {
            registrar.register(this.entityTypeId, this.provider);
        }
    }

    private record GuiLayerEntry(Identifier id, ModGuiLayer layer) {
        private void register(GuiLayerRegistrar registrar) {
            registrar.register(this.id, this.layer);
        }
    }

    private record ItemTintSourceEntry(Identifier id, MapCodec<? extends ItemTintSource> mapCodec) {
        private void register(ItemTintSourceRegistrar registrar) {
            registrar.register(this.id, this.mapCodec);
        }
    }
}
