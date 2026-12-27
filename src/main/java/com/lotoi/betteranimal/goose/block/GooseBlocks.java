package com.lotoi.betteranimal.goose.block;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GooseBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BetterAnimalMod.MODID);

    public static final RegistryObject<Block> LEADER_BARREL = registerBlock("leader_barrel",
            () -> new LeaderBarrelBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion()));

    public static final RegistryObject<Block> GOOSE_NEST = registerBlock("goose_nest",
            () -> new GooseNestBlock(BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.GRASS).noOcclusion()));

    public static final RegistryObject<Block> WOODEN_TROUGH = registerBlock("wooden_trough",
            () -> new WoodenTroughBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion()));

    public static final RegistryObject<Block> DOWN_BEDDING = registerBlock("down_bedding",
            () -> new Block(BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.WOOL).noOcclusion()));

    public static final RegistryObject<BlockEntityType<GooseNestBlockEntity>> GOOSE_NEST_BE =
            BLOCK_ENTITIES.register("goose_nest",
                    () -> BlockEntityType.Builder.of(GooseNestBlockEntity::new, GOOSE_NEST.get()).build(null));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }

    @SubscribeEvent
    public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LEADER_BARREL);
            event.accept(GOOSE_NEST);
            event.accept(WOODEN_TROUGH);
            event.accept(DOWN_BEDDING);
        }
    }
}
