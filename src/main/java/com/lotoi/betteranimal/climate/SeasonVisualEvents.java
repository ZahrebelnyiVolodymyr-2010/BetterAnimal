package com.lotoi.betteranimal.climate.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.climate.ClimateManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class SeasonVisualEvents {

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        long ticks = ClimateManager.getCurrentTicks(mc.level);
        String season = ClimateManager.getSeasonName(ticks);
        int hour = ClimateManager.getHour(ticks);

        // Утренний туман весной и осенью с 05:00 до 08:00
        if ((season.equals("Весна") || season.equals("Осень")) && hour >= 5 && hour <= 8 && !mc.level.isRaining()) {
            event.setNearPlaneDistance(6.0F);
            event.setFarPlaneDistance(64.0F);
            event.setCanceled(true);
        }
    }
}
