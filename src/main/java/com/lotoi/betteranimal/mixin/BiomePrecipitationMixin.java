package com.lotoi.betteranimal.mixin;

import com.lotoi.betteranimal.climate.ClimateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public class BiomePrecipitationMixin {

    @Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true)
    private void onGetPrecipitationAt(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (cir.getReturnValue() == Biome.Precipitation.RAIN) {
            if (Minecraft.getInstance().level != null) {
                float temp = ClimateManager.getOutdoorBaseTemperature(
                        Minecraft.getInstance().level,
                        ClimateManager.getCurrentTicks(Minecraft.getInstance().level)
                );
                if (Float.compare(temp, 0.0f) == -1) {
                    cir.setReturnValue(Biome.Precipitation.SNOW);
                }
            }
        }
    }
}
