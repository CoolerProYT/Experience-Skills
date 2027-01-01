package com.coolerpromc.experienceskills.client.toast;

import com.coolerpromc.experienceskills.api.type.ExperienceType;
import com.coolerpromc.experienceskills.client.SkillText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class SkillLevelUpToast implements Toast {
    private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/advancement");
    private static final long DISPLAY_TIME = 4000L;

    private final ExperienceType type;
    private final ItemStack icon;
    private int level;
    private int width = 160;
    private boolean changed;
    private long lastChanged;

    private SkillLevelUpToast(ExperienceType type, int level){
        this.type = type;
        this.level = level;
        this.icon = SkillText.icon(type);
    }

    public static void show(ToastComponent manager, ExperienceType type, int level){
        SkillLevelUpToast toast = manager.getToast(SkillLevelUpToast.class, type);
        if (toast == null){
            toast = new SkillLevelUpToast(type, level);
            manager.addToast(toast);
        } else {
            toast.level = level;
            toast.changed = true;
        }
        toast.width = Math.max(160, 30 + manager.getMinecraft().font.width(toast.description()) + 10);
    }

    private Component description(){
        return Component.translatable("toast.experienceskills.level_up.description", SkillText.skillName(this.type), this.level);
    }

    @Override
    public int width(){
        return this.width;
    }

    @Override
    public Object getToken(){
        return this.type;
    }

    @Override
    public Toast.Visibility render(GuiGraphics graphics, ToastComponent manager, long fullyVisibleForMs){
        Font font = manager.getMinecraft().font;
        if (this.changed){
            this.lastChanged = fullyVisibleForMs;
            this.changed = false;
        }
        graphics.blitSprite(BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
        graphics.drawString(font, Component.translatable("toast.experienceskills.level_up"), 30, 7, (0xFF000000 | this.type.color()), false);
        graphics.drawString(font, this.description(), 30, 18, -1, false);
        graphics.renderFakeItem(this.icon, 8, 8);
        return fullyVisibleForMs - this.lastChanged >= DISPLAY_TIME * manager.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
    }
}
