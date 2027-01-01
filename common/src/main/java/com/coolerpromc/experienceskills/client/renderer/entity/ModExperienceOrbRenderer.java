package com.coolerpromc.experienceskills.client.renderer.entity;

import com.coolerpromc.experienceskills.entity.custom.ModExperienceOrb;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class ModExperienceOrbRenderer<T extends ModExperienceOrb> extends EntityRenderer<T> {
    private static final ResourceLocation EXPERIENCE_ORB_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucentCull(EXPERIENCE_ORB_LOCATION);

    public ModExperienceOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return EXPERIENCE_ORB_LOCATION;
    }

    protected int getBlockLightLevel(@NotNull T entity, @NotNull BlockPos blockPos) {
        return Math.clamp(super.getBlockLightLevel(entity, blockPos) + 7, 0, 15);
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        int icon = entity.getIcon();

        int color = entity.getExperienceType().color();
        int baseR = (color >> 16) & 0xFF;
        int baseG = (color >> 8) & 0xFF;
        int baseB = color & 0xFF;

        float u0 = (float)(icon % 4 * 16) / 64.0F;
        float u1 = (float)(icon % 4 * 16 + 16) / 64.0F;
        float v0 = (float)(icon / 4 * 16) / 64.0F;
        float v1 = (float)(icon / 4 * 16 + 16) / 64.0F;

        float rr = (entity.tickCount + partialTick) / 2.0F;
        float pulse = (Mth.sin(rr) + 1.0F) * 0.5F;
        float brightness = 0.5F + 0.5F * pulse;

        int rc = (int)(baseR * brightness);
        int gc = (int)(baseG * brightness);
        int bc = (int)(baseB * brightness);

        poseStack.translate(0.0F, 0.1F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.scale(0.3F, 0.3F, 0.3F);
        var pose = poseStack.last();
        var buffer = buffers.getBuffer(RENDER_TYPE);
        vertex(buffer, pose, -0.5F, -0.25F, rc, gc, bc, u0, v1, light);
        vertex(buffer, pose, 0.5F, -0.25F, rc, gc, bc, u1, v1, light);
        vertex(buffer, pose, 0.5F, 0.75F, rc, gc, bc, u1, v0, light);
        vertex(buffer, pose, -0.5F, 0.75F, rc, gc, bc, u0, v0, light);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, int r, int g, int b, float u, float v, int lightCoords) {
        buffer.addVertex(pose, x, y, 0.0F).setColor(r, g, b, 128).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

}
