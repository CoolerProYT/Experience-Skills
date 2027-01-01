package com.coolerpromc.experienceskills.client.hud.custom;

import com.coolerpromc.experienceskills.Constants;
import com.coolerpromc.experienceskills.api.type.ExperienceType;
import com.coolerpromc.experienceskills.skill.SkillManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record ModExperienceBarRenderer(Minecraft minecraft, ExperienceType type) {
    private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = Constants.id("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE_BAR_PROGRESS_SPRITE = Constants.id("hud/experience_bar_progress");

    public void extractBackground(GuiGraphics graphics) {
        LocalPlayer player = this.minecraft.player;
        int left = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - 32;

        int color = type.color();
        int level = SkillManager.getLevel(player, type);
        int xpNeededForNextLevel = type.pointsForNextLevel(level);
        float progressFraction = SkillManager.getProgress(player, type);

        if (xpNeededForNextLevel > 0) {
            int progress = (int)(progressFraction * 183.0F);
            graphics.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, 1f);
            graphics.blitSprite(EXPERIENCE_BAR_BACKGROUND_SPRITE, left, top, 182, 5);
            if (progress > 0) {
                graphics.blitSprite(EXPERIENCE_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, left, top, progress, 5);
            }
            graphics.setColor(1, 1, 1, 1);
            if (level > 0){
                extractExperienceLevel(graphics, this.minecraft.font, level, color);
            }
        }
    }

    private void extractExperienceLevel(GuiGraphics graphics, Font font, int experienceLevel, int color) {
        Component str = Component.literal(Integer.toString(experienceLevel));
        int x = (graphics.guiWidth() - font.width(str)) / 2;
        int y = graphics.guiHeight() - 24 - 9 - 2;
        graphics.drawString(font, str, x + 1, y, -16777216, false);
        graphics.drawString(font, str, x - 1, y, -16777216, false);
        graphics.drawString(font, str, x, y + 1, -16777216, false);
        graphics.drawString(font, str, x, y - 1, -16777216, false);
        graphics.drawString(font, str, x, y, (0xFF000000 | color), false);
    }
}
