package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.GooseStage;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class FarmGooseModel extends GeoModel<FarmGooseEntity> {

    @Override
    public ResourceLocation getModelResource(FarmGooseEntity animatable) {
        return new ResourceLocation(BetterAnimalMod.MODID, "geo/farm_goose.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FarmGooseEntity animatable) {
        GooseStage stage = animatable.getStage();
        String colorId = animatable.getGooseColor().getId();
        if (stage == GooseStage.NEWBORN) {
            return new ResourceLocation(BetterAnimalMod.MODID, "textures/entity/goose_newborn.png");
        }
        if (stage == GooseStage.GOSLING) {
            return new ResourceLocation(BetterAnimalMod.MODID, "textures/entity/goose_gosling_" + colorId + ".png");
        }
        if (stage == GooseStage.JUVENILE) {
            return new ResourceLocation(BetterAnimalMod.MODID, "textures/entity/goose_juvenile_" + colorId + ".png");
        }
        if (stage == GooseStage.ELDER) {
            return new ResourceLocation(BetterAnimalMod.MODID, "textures/entity/goose_elder_" + colorId + ".png");
        }
        return new ResourceLocation(BetterAnimalMod.MODID, "textures/entity/goose_adult_" + colorId + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(FarmGooseEntity animatable) {
        return new ResourceLocation(BetterAnimalMod.MODID, "animations/farm_goose.animation.json");
    }

    @Override
    public void setCustomAnimations(FarmGooseEntity animatable, long instanceId, AnimationState<FarmGooseEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        boolean isElder = animatable.getStage() == GooseStage.ELDER;
        CoreGeoBone elderParts = this.getAnimationProcessor().getBone("elder_parts");
        if (elderParts != null) {
            elderParts.setHidden(!isElder);
        }

        CoreGeoBone neck = this.getAnimationProcessor().getBone("neck");
        CoreGeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

        BlockPos aboveHead = BlockPos.containing(animatable.getX(), animatable.getY() + 1.05D, animatable.getZ());
        boolean lowCeiling = !animatable.level().isEmptyBlock(aboveHead)
                && animatable.level().getBlockState(aboveHead).isSolidRender(animatable.level(), aboveHead);

        if (neck != null && head != null && entityData != null) {
            float yawRad = entityData.netHeadYaw() * Mth.DEG_TO_RAD;
            float pitchRad = entityData.headPitch() * Mth.DEG_TO_RAD;

            if (lowCeiling) {
                neck.setRotX(neck.getRotX() - 0.85F);
                head.setRotX(head.getRotX() + 0.75F);
            } else {
                neck.setRotY(neck.getRotY() + yawRad * 0.45F);
                neck.setRotZ(neck.getRotZ() - yawRad * 0.14F);
                neck.setRotX(neck.getRotX() + pitchRad * 0.35F);

                head.setRotY(head.getRotY() + yawRad * 0.55F);
                head.setRotX(head.getRotX() + pitchRad * 0.65F);
                head.setRotZ(head.getRotZ() + yawRad * 0.12F);
            }
        }
    }
}
