package com.lotoi.betteranimal.rabbit.client;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.rabbit.RabbitRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class RabbitClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(RabbitRegistry.GIANT_RABBIT.get(), BetterRabbitRenderer::new);
        event.registerEntityRenderer(RabbitRegistry.EUROPEAN_RABBIT.get(), BetterRabbitRenderer::new);
        event.registerEntityRenderer(RabbitRegistry.HARE.get(), BetterRabbitRenderer::new);
    }
}

