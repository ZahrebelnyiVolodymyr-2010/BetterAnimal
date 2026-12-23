package com.lotoi.betteranimal.rabbit.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.Species;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BetterRabbitModel extends GeoModel<BetterRabbitEntity> {

    @Override
    public ResourceLocation getModelResource(BetterRabbitEntity entity) {
        if (entity.getSpecies() == Species.HARE) {
            return new ResourceLocation(BetterAnimalMod.MODID, "geo/hare.geo.json");
        }
        if (entity.getSpecies() == Species.GIANT) {
            return new ResourceLocation(BetterAnimalMod.MODID, "geo/giant_rabbit.geo.json");
        }
        return new ResourceLocation(BetterAnimalMod.MODID, "geo/better_rabbit.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BetterRabbitEntity entity) {
        String speciesPrefix = entity.getSpecies() == Species.HARE ? "hare" : "rabbit";
        String color = entity.getCoatColor().getId();
        return new ResourceLocation(BetterAnimalMod.MODID,
                "textures/entity/" + speciesPrefix + "_" + color + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(BetterRabbitEntity entity) {
        return new ResourceLocation(BetterAnimalMod.MODID, "animations/better_rabbit.animation.json");
    }
}
