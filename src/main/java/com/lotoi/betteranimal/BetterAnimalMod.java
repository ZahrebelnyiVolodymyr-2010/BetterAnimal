package com.lotoi.betteranimal;

import com.lotoi.betteranimal.climate.ClimateNetwork;
import com.lotoi.betteranimal.climate.block.ClimateBlocks;
import com.lotoi.betteranimal.core.AnimalNetwork;
import com.lotoi.betteranimal.core.CoreRegistry;
import com.lotoi.betteranimal.rabbit.RabbitRegistry;
import com.lotoi.betteranimal.rabbit.block.RabbitBlocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

@Mod(BetterAnimalMod.MODID)
public class BetterAnimalMod {
    public static final String MODID = "betteranimal";

    public BetterAnimalMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        GeckoLib.initialize();

        CoreRegistry.register(modEventBus);
        RabbitRegistry.register(modEventBus);
        RabbitBlocks.register(modEventBus);
        ClimateBlocks.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            AnimalNetwork.register();
            ClimateNetwork.register();
        });
    }
}
