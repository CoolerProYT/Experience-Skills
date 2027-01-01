package com.coolerpromc.experienceskills.mixin;

import com.coolerpromc.experienceskills.api.type.ExperienceType;
import com.coolerpromc.experienceskills.client.hud.HudRenderer;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = {"renderExperienceBar", "renderExperienceLevel"}, at = @At("HEAD"), cancellable = true)
    private void experienceSkills$hideVanilla(CallbackInfo ci) {
        if (!HudRenderer.shouldRender(ExperienceType.VANILLA)) ci.cancel();
    }
}
