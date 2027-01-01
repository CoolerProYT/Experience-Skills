package com.coolerpromc.experienceskills.mixin;

import com.coolerpromc.experienceskills.attribute.ModAttributes;
import com.coolerpromc.experienceskills.stat.ModStats;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = "com.teammetallurgy.aquaculture.entity.AquaFishingBobberEntity", remap = false)
public abstract class AquaFishingHookEntityMixin {
    // Aquaculture stores the original cast luck separately from FishingHook's adjusted value.
    @Shadow private int luck;

    @Inject(
        method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;IILcom/teammetallurgy/aquaculture/api/fishing/Hook;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V",
        at = @At("RETURN")
    )
    private void experienceSkills$addLuck(CallbackInfo ci, @Local(argsOnly = true) Player player) {
        luck += (int) player.getAttributeValue(ModAttributes.FISHING_LUCK.holder());
    }

    // The first spawn follows the cancellation check. A second spawn is bonus loot from the same cast.
    @ModifyArg(
        method = "retrieve",
        at = @At(
            value = "INVOKE",
            target = "Lcom/teammetallurgy/aquaculture/entity/AquaFishingBobberEntity;spawnLoot(Lnet/minecraft/world/entity/player/Player;Ljava/util/List;)V",
            ordinal = 0
        ),
        index = 1
    )
    private List<ItemStack> experienceSkills$countCatch(Player player, List<ItemStack> loot) {
        if (!loot.isEmpty()) {
            player.awardStat(ModStats.ITEMS_FISHED.get(), 1);
        }
        return loot;
    }
}
