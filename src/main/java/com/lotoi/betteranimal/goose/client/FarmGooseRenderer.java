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
    }

    @Override
    public void render(FarmGooseEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        GooseStage stage = entity.getStage();
        float scale = switch (stage) {
            case NEWBORN -> 0.30F;
            case GOSLING -> 0.42F;
            case JUVENILE -> 0.56F;
            case ELDER -> 0.74F;
            default -> 0.70F;
        };
        this.shadowRadius = 0.40F * scale;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
