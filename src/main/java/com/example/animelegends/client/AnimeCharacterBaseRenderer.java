package com.example.animelegends.client;

import com.example.animelegends.entity.AnimeCharacterBaseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class AnimeCharacterBaseRenderer extends GeoEntityRenderer<AnimeCharacterBaseEntity> {
    private final String defaultDisplayName;
    private final int nameplateColor;

    public AnimeCharacterBaseRenderer(EntityRendererProvider.Context renderManager, String defaultDisplayName, int nameplateColor) {
        super(renderManager, new AnimeCharacterBaseModel());
        this.defaultDisplayName = defaultDisplayName;
        this.nameplateColor = nameplateColor;
        this.shadowRadius = 0.45F;
    }

    @Override
    public void render(AnimeCharacterBaseEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        renderFloatingNameplate(entity, poseStack, bufferSource, packedLight);
    }

    private void renderFloatingNameplate(AnimeCharacterBaseEntity entity, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        double distanceSq = this.entityRenderDispatcher.distanceToSqr(entity);
        if (distanceSq > 64.0D * 64.0D) {
            return;
        }

        String text = entity.hasCustomName() && !entity.getCustomName().getString().isEmpty()
                ? entity.getCustomName().getString()
                : defaultDisplayName;

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() + 0.45D, 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        float scale = 0.025F;
        poseStack.scale(-scale, -scale, scale);

        Matrix4f matrix4f = poseStack.last().pose();
        Font font = this.getFont();
        float xOffset = -font.width(text) / 2.0F;

        font.drawInBatch(
                Component.literal(text),
                xOffset,
                0.0F,
                this.nameplateColor,
                false,
                matrix4f,
                bufferSource,
                Font.DisplayMode.NORMAL,
                0x40000000,
                packedLight
        );
        poseStack.popPose();
    }
}
