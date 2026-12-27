package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.goose.GooseRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class GooseClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GooseRegistry.FARM_GOOSE.get(), FarmGooseRenderer::new);
    }
}
