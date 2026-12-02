package com.coolerpromc.experienceskills.mixin;

import com.coolerpromc.experienceskills.entity.custom.ModExperienceOrb;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SculkSensorBlock.class)
public abstract class SculkSensorBlockMixin {
    // Standing on a sensor forces a vibration without checking Entity#dampensVibrations.
    @Inject(method = "stepOn", at = @At("HEAD"), cancellable = true)
    private void experienceskills$ignoreSkillOrbs(Level level, BlockPos pos, BlockState onState, Entity entity, CallbackInfo ci){
        if (entity instanceof ModExperienceOrb) ci.cancel();
    }
}
