package com.coolerpromc.experienceskills.client.hud;

import com.coolerpromc.experienceskills.api.ExperienceSkillsAPI;
import com.coolerpromc.experienceskills.client.hud.custom.ModExperienceBarRenderer;
import com.coolerpromc.experienceskills.api.type.ExperienceType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public class HudRenderer {
    private static final List<ModExperienceBarRenderer> renderers = new ArrayList<>();
    public static ExperienceType currentType = ExperienceType.VANILLA;

    static {
        ExperienceSkillsAPI.getAllTypes().forEach(type -> renderers.add(new ModExperienceBarRenderer(Minecraft.getInstance(), type)));
    }

    public static void extractSkillsExperienceBar(GuiGraphics graphics) {
        if (Minecraft.getInstance().options.hideGui || Minecraft.getInstance().player == null) return;
        for (ModExperienceBarRenderer renderer : renderers){
            if (shouldRender(renderer.type())){
                renderer.extractBackground(graphics);
            }
        }
    }

    public static boolean shouldRender(ExperienceType type){
        return currentType == type && Minecraft.getInstance().gameMode.hasExperience();
    }
}
