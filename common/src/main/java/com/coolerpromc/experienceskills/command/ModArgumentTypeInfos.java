package com.coolerpromc.experienceskills.command;

import com.coolerpromc.experienceskills.Constants;
import com.coolerpromc.experienceskills.command.argument.ExperienceTypeArgument;
import com.coolerpromc.experienceskills.platform.Services;
import com.coolerpromc.experienceskills.platform.util.RegistryHandler;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;

public class ModArgumentTypeInfos {
    public static final RegistryHandler<ArgumentTypeInfo<?, ?>, SingletonArgumentInfo<ExperienceTypeArgument>> EXPERIENCE_TYPE = Services.REGISTRY.registerArgumentType("experience_type", ExperienceTypeArgument.class, ExperienceTypeArgument.TYPE);

    public static void init(){
        Constants.LOGGER.info("Registering argument types.");
    }
}
