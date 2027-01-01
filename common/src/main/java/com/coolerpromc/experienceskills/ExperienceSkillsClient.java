package com.coolerpromc.experienceskills;

import com.coolerpromc.experienceskills.api.type.ExperienceTypeRegistry;
import com.coolerpromc.experienceskills.client.hud.HudRenderer;
import com.coolerpromc.experienceskills.config.ModClientConfig;
import com.coolerpromc.experienceskills.client.model.tint.ExperienceBottleBorderTintSource;
import com.coolerpromc.experienceskills.client.model.tint.ExperienceBottleTintSource;
import com.coolerpromc.experienceskills.client.renderer.entity.ModExperienceOrbRenderer;
import com.coolerpromc.experienceskills.entity.ModEntities;
import com.coolerpromc.experienceskills.entity.custom.ModExperienceOrb;
import com.coolerpromc.experienceskills.entity.custom.ModThrownExperienceBottle;
import com.coolerpromc.experienceskills.key.ModKeyMappings;
import com.coolerpromc.experienceskills.platform.ServicesClient;
import com.coolerpromc.experienceskills.platform.services.client.IClientRegistryHelper;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

public class ExperienceSkillsClient {
    public static void init(){
        ModClientConfig.init();
        ModKeyMappings.init();
    }

    public static void initAll(){
        init();
        initRenderer();
        initGuiLayer();
    }

    public static void initRenderer(){
        ExperienceTypeRegistry.REGISTERED_TYPES.forEach((s, registryHolder) -> {
            // Client registries reject one value under two ids, so every orb type gets its own provider instance.
            registerEntityRenderer(Objects.requireNonNull(ModEntities.byName(s)).id(), new EntityRendererProvider<ModExperienceOrb>() {
                @Override
                public EntityRenderer<ModExperienceOrb> create(EntityRendererProvider.Context context) {
                    return new ModExperienceOrbRenderer<>(context);
                }
            });
        });
        registerEntityRenderer(ModEntities.EXPERIENCE_BOTTLE.id(), (EntityRendererProvider<ModThrownExperienceBottle>) ThrownItemRenderer::new);
    }

    public static void initGuiLayer(){
        registerGuiLayer(Constants.id("skills_experience_bar"), HudRenderer::extractSkillsExperienceBar);
    }

    public static int bottleColor(net.minecraft.world.item.ItemStack stack, int layer){
        return switch (layer) {
            case 1 -> ExperienceBottleTintSource.calculate(stack);
            case 2 -> ExperienceBottleBorderTintSource.calculate(stack);
            default -> -1;
        };
    }

    private static void registerEntityRenderer(ResourceLocation entityTypeId, EntityRendererProvider<?> provider){
        ServicesClient.REGISTRY.registerEntityRenderer(entityTypeId, provider);
    }

    private static void registerGuiLayer(ResourceLocation id, IClientRegistryHelper.ModGuiLayer layer){
        ServicesClient.REGISTRY.registerGuiLayer(id, layer);
    }

}
