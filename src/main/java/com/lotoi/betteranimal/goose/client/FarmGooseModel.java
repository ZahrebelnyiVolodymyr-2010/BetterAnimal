package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.GooseColor;
import com.lotoi.betteranimal.goose.GooseDataTypes.GooseStage;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FarmGooseModel extends GeoModel<FarmGooseEntity> {

    @Override
    public ResourceLocation getModelResource(FarmGooseEntity animatable) {
        GooseStage stage = animatable.getStage();
        if (stage == GooseStage.NEWBORN || stage == GooseStage.GOSLING) {
            return new ResourceLocation(BetterAnimalMod.MODID, "geo/farm_goose_gosling.geo.json");
        }
        if (stage == GooseStage.ELDER) {
            return new ResourceLocation(BetterAnimalMod.MODID, "geo/farm_goose_elder.geo.json");
        }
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
}
