package com.coolerpromc.experienceskills.mixin;

import com.coolerpromc.experienceskills.effect.ModEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
    @Inject(method = "addVanillaMixes", at = @At("TAIL"))
    private static void experienceSkills$addBrews(PotionBrewing.Builder builder, CallbackInfo ci) {
        builder.addMix(Potions.AWKWARD, Items.EXPERIENCE_BOTTLE, ModEffects.SKILL_INSIGHT_POTION.holder());
        builder.addMix(ModEffects.SKILL_INSIGHT_POTION.holder(), Items.REDSTONE, ModEffects.LONG_SKILL_INSIGHT_POTION.holder());
    }
}
