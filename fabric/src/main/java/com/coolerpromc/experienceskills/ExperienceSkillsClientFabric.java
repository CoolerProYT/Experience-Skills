package com.coolerpromc.experienceskills;

import com.coolerpromc.experienceskills.client.event.ClientTickEvent;
import com.coolerpromc.experienceskills.platform.ServicesClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;

public class ExperienceSkillsClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExperienceSkillsClient.initAll();
        ServicesClient.REGISTRY.applyEntityRendererRegistrations((id, provider) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider));
        ServicesClient.REGISTRY.applyGuiLayerRegistrations((id, layer) -> HudElementRegistry.addLast(id, layer::render));
        ServicesClient.REGISTRY.applyItemTintSourceRegistrations((id, codec) -> Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, id, codec));

        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvent::onClientTickEnd);
    }
}
