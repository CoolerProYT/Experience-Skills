package com.coolerpromc.experienceskills.platform.services.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public interface IClientRegistryHelper {
    void registerEntityRenderer(Identifier entityTypeId, EntityRendererProvider<?> provider);
    void registerGuiLayer(Identifier id, ModGuiLayer layer);
    void registerItemTintSource(Identifier id, MapCodec<? extends ItemTintSource> mapCodec);

    void applyEntityRendererRegistrations(EntityRendererRegistrar registrar);
    void applyGuiLayerRegistrations(GuiLayerRegistrar registrar);
    void applyItemTintSourceRegistrations(ItemTintSourceRegistrar registrar);

    interface EntityRendererRegistrar {
        void register(Identifier entityTypeId, EntityRendererProvider<?> provider);
    }
    interface GuiLayerRegistrar {
        void register(Identifier id, ModGuiLayer layer);
    }
    interface ItemTintSourceRegistrar {
        void register(Identifier id, MapCodec<? extends ItemTintSource> mapCodec);
    }

    @FunctionalInterface
    interface ModGuiLayer {
        void render(GuiGraphicsExtractor graphics);
    }
}
