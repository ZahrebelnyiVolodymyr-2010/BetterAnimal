package com.lotoi.betteranimal.crops;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CropRegistry {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    public static final RegistryObject<Block> CORN_CROP =
            BLOCKS.register("corn_crop", () -> new CornCropBlock(
                    BlockBehaviour.Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.CROP)));

    public static final RegistryObject<Item> CORN_COB =
            ITEMS.register("corn_cob", () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(3).saturationMod(0.4F).build())));

    public static final RegistryObject<Item> CORN_KERNELS =
            ITEMS.register("corn_kernels", () -> new ItemNameBlockItem(CORN_CROP.get(), new Item.Properties()));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    @SubscribeEvent
    public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS || event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(CORN_COB);
            event.accept(CORN_KERNELS);
        }
    }

    @Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class CropDropEvents {
        @SubscribeEvent
        public static void onGrassBreak(BlockEvent.BreakEvent event) {
            if (!(event.getLevel() instanceof Level level) || level.isClientSide) return;
            if ((event.getState().is(Blocks.GRASS) || event.getState().is(Blocks.TALL_GRASS)) && level.random.nextInt(14) == 0) {
                ItemEntity drop = new ItemEntity(level,
                        event.getPos().getX() + 0.5, event.getPos().getY() + 0.3, event.getPos().getZ() + 0.5,
                        new ItemStack(CORN_KERNELS.get()));
                level.addFreshEntity(drop);
            }
        }
    }
}
