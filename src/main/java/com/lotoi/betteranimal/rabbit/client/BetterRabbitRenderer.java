package com.lotoi.betteranimal.rabbit.client;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BetterRabbitRenderer extends GeoEntityRenderer<BetterRabbitEntity> {

    public BetterRabbitRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BetterRabbitModel());
        this.shadowRadius = 0.35F;
    }

    @Override
    public void render(BetterRabbitEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float scale = entity.getSpecies().getScale();
        if (entity.isBaby()) {
            scale *= 0.55F;
        }
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
