package com.coolerpromc.experienceskills.client.model.tint;

import com.coolerpromc.experienceskills.api.type.ExperienceType;
import com.coolerpromc.experienceskills.data.component.ModDataComponents;
import net.minecraft.world.item.ItemStack;

public final class ExperienceBottleTintSource {
    public static int calculate(ItemStack itemStack) {
        ExperienceType experienceType = itemStack.get(ModDataComponents.EXPERIENCE_TYPE.get());
        if (experienceType != null){
            return (0xFF000000 | experienceType.color());
        }
        return -1;
    }
}
