package com.coolerpromc.experienceskills.command;

import com.coolerpromc.experienceskills.Constants;
import com.coolerpromc.experienceskills.command.argument.ExperienceTypeArgument;
import com.coolerpromc.experienceskills.platform.Services;
import com.coolerpromc.experienceskills.platform.util.RegistryHandler;
import net.minecraft.commands.arguments.SerializableArgument;

public class ModArgumentTypeInfos {
    public static final RegistryHandler<SerializableArgument.Type<?>, SerializableArgument.Type<ExperienceTypeArgument>> EXPERIENCE_TYPE = Services.REGISTRY.registerArgumentType("experience_type", ExperienceTypeArgument.TYPE);

    public static void init(){
        Constants.LOGGER.info("Registering argument types.");
    }
}
