package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.GooseStage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class FarmGooseRenderer extends GeoEntityRenderer<FarmGooseEntity> {

    public FarmGooseRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new FarmGooseModel());
        this.shadowRadius = 0.45F;
    }

    @Override
    public void render(FarmGooseEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        GooseStage stage = entity.getStage();
        float scale = switch (stage) {
            case NEWBORN -> 0.48F;
            case GOSLING -> 0.68F;
            case JUVENILE -> 0.86F;
            case ELDER -> 1.06F;
            default -> 1.0F;
        };
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
