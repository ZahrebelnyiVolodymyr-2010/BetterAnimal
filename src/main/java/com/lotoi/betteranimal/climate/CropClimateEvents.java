package com.lotoi.betteranimal.climate;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CropClimateEvents {

    @SubscribeEvent
    public static void onCropGrow(BlockEvent.CropGrowEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        float temp = ClimateManager.getTemperatureAt(level, pos);

        if (Float.compare(temp, 2.0f) == -1) {
            event.setResult(Event.Result.DENY);
            if (Float.compare(temp, -10.0f) == -1 && level.random.nextInt(40) == 0) {
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop) {
                    int age = crop.getAge(state);
                    if (age > 0) {
                        level.setBlock(pos, crop.getStateForAge(age - 1), 2);
                    }
                }
            }
        }
    }
}
