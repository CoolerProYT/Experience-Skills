package com.coolerpromc.experienceskills.platform.client;

import com.coolerpromc.experienceskills.platform.services.client.IKeyHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public class FabricKeyHelper implements IKeyHelper {
    @Override
    public KeyMapping registerMapping(String translationKey, InputConstants.Type type, int code, String category) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(translationKey, type, code, category));
    }
}
