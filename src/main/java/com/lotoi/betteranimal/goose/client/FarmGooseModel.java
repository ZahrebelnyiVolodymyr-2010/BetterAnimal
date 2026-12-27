package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.GooseStage;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class FarmGooseModel extends DefaultedEntityGeoModel<FarmGooseEntity> {

    public FarmGooseModel() {
        super(new ResourceLocation(BetterAnimalMod.MODID, "farm_goose"));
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
    public void setCustomAnimations(FarmGooseEntity animatable, long instanceId, AnimationState<FarmGooseEntity> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);
        boolean isElder = animatable.getStage() == GooseStage.ELDER;
        CoreGeoBone elderParts = this.getAnimationProcessor().getBone("elder_parts");
        if (elderParts != null) {
            elderParts.setHidden(!isElder);
        }
    }
}
