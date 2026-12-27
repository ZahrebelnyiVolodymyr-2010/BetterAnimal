package com.lotoi.betteranimal;

import com.lotoi.betteranimal.breeding.BreedingRegistry;
import com.lotoi.betteranimal.climate.ClimateNetwork;
import com.lotoi.betteranimal.climate.block.ClimateBlocks;
import com.lotoi.betteranimal.core.AnimalNetwork;
import com.lotoi.betteranimal.core.MagnifyingGlassItem;
import com.lotoi.betteranimal.crops.CropRegistry;
import com.lotoi.betteranimal.goose.GooseRegistry;
import com.lotoi.betteranimal.goose.block.GooseBlocks;
import com.lotoi.betteranimal.rabbit.RabbitRegistry;
import com.lotoi.betteranimal.rabbit.block.RabbitBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(BetterAnimalMod.MODID)
public class BetterAnimalMod {
    public static final String MODID = "betteranimal";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> CORE_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> MAGNIFYING_GLASS =
            CORE_ITEMS.register("magnifying_glass",
                    () -> new MagnifyingGlassItem(new Item.Properties().stacksTo(1)));

    public BetterAnimalMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        GeckoLib.initialize();
        CORE_ITEMS.register(modEventBus);
        RabbitRegistry.register(modEventBus);
        RabbitBlocks.register(modEventBus);
        ClimateBlocks.register(modEventBus);
        CropRegistry.register(modEventBus);
        BreedingRegistry.register(modEventBus);
        GooseRegistry.register(modEventBus);
        GooseBlocks.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        AnimalNetwork.register();
        ClimateNetwork.register();
        LOGGER.info("BetterAnimal mod initialized!");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MAGNIFYING_GLASS);
        }
    }
}
