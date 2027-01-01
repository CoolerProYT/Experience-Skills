package com.coolerpromc.experienceskills;

import com.coolerpromc.experienceskills.client.event.ClientTickEvent;
import com.coolerpromc.experienceskills.platform.ServicesClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import com.coolerpromc.experienceskills.item.ModItems;

public class ExperienceSkillsClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExperienceSkillsClient.initAll();
        ServicesClient.REGISTRY.applyEntityRendererRegistrations((id, provider) -> EntityRendererRegistry.register((EntityType) BuiltInRegistries.ENTITY_TYPE.get(id), provider));
        ServicesClient.REGISTRY.applyGuiLayerRegistrations((id, layer) -> HudRenderCallback.EVENT.register((graphics, delta) -> layer.render(graphics)));
        ColorProviderRegistry.ITEM.register(ExperienceSkillsClient::bottleColor, ModItems.EXPERIENCE_BOTTLE.get());

        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvent::onClientTickEnd);
    }
}
