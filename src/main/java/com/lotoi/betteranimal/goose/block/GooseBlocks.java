package com.lotoi.betteranimal.goose.block;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GooseBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BetterAnimalMod.MODID);

    public static final RegistryObject<Block> LEADER_BARREL = BLOCKS.register("leader_barrel",
            () -> new LeaderBarrelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final RegistryObject<Block> GOOSE_NEST = BLOCKS.register("goose_nest",
            () -> new GooseNestBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.5F)
                    .sound(SoundType.GRASS)
                    .noOcclusion()));

    public static final RegistryObject<Block> WOODEN_TROUGH = BLOCKS.register("wooden_trough",
            () -> new WoodenTroughBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final RegistryObject<Block> DOWN_BEDDING = BLOCKS.register("down_bedding",
            () -> new CarpetBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOL)
                    .strength(0.2F)
                    .sound(SoundType.WOOL)
                    .noCollission()
                    .noOcclusion()));

    public static final RegistryObject<Item> LEADER_BARREL_ITEM = BLOCK_ITEMS.register("leader_barrel",
            () -> new BlockItem(LEADER_BARREL.get(), new Item.Properties()));

    public static final RegistryObject<Item> GOOSE_NEST_ITEM = BLOCK_ITEMS.register("goose_nest",
            () -> new BlockItem(GOOSE_NEST.get(), new Item.Properties()));

    public static final RegistryObject<Item> WOODEN_TROUGH_ITEM = BLOCK_ITEMS.register("wooden_trough",
            () -> new BlockItem(WOODEN_TROUGH.get(), new Item.Properties()));

    public static final RegistryObject<Item> DOWN_BEDDING_ITEM = BLOCK_ITEMS.register("down_bedding",
            () -> new BlockItem(DOWN_BEDDING.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<GooseNestBlockEntity>> GOOSE_NEST_BE =
            BLOCK_ENTITIES.register("goose_nest", () -> BlockEntityType.Builder.of(
                    GooseNestBlockEntity::new, GOOSE_NEST.get()).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }

    @SubscribeEvent
    public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(LEADER_BARREL_ITEM);
            event.accept(GOOSE_NEST_ITEM);
            event.accept(WOODEN_TROUGH_ITEM);
            event.accept(DOWN_BEDDING_ITEM);
        }
    }
}
