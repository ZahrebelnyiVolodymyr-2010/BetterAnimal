package com.lotoi.betteranimal.rabbit.block;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class RabbitBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BetterAnimalMod.MODID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BetterAnimalMod.MODID);

        public static final RegistryObject<Block> HAY_BEDDING = registerBlock("hay_bedding",
            () -> new HayBeddingBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.GRASS).noOcclusion()));

    public static final RegistryObject<Block> FEEDER = registerBlock("feeder",
            () -> new FeederBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion()));

    public static final RegistryObject<Block> WATERER = registerBlock("waterer",
            () -> new WatererBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.STONE).noOcclusion()));

    public static final RegistryObject<Block> DEAD_RABBIT = BLOCKS.register("dead_rabbit",
            () -> new DeadRabbitBlock(BlockBehaviour.Properties.of().strength(0.3F).sound(SoundType.WOOL).noOcclusion()));

    public static final RegistryObject<Block> RABBIT_NEST = registerBlock("rabbit_nest",
            () -> new RabbitNestBlock(BlockBehaviour.Properties.of().strength(0.4F).sound(SoundType.GRASS).noOcclusion()));

    public static final RegistryObject<Block> SMALL_CAGE = registerBlock("small_cage",
            () -> new RabbitCageBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), 1));

    public static final RegistryObject<Block> MEDIUM_CAGE = registerBlock("medium_cage",
            () -> new RabbitCageBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), 2));

    public static final RegistryObject<Block> LARGE_CAGE = registerBlock("large_cage",
            () -> new RabbitCageBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion(), 3));

    public static final List<RegistryObject<Block>> RABBIT_HOUSES = new ArrayList<>();

    static {
        for (int i = 1; i <= 10; i++) {
            RABBIT_HOUSES.add(registerBlock("rabbit_house_" + i,
                    () -> new RabbitHouseBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion())));
        }
    }

    public static final RegistryObject<BlockEntityType<RabbitNestBlockEntity>> RABBIT_NEST_BE =
            BLOCK_ENTITIES.register("rabbit_nest_be",
                    () -> BlockEntityType.Builder.of(RabbitNestBlockEntity::new, RABBIT_NEST.get()).build(null));

    public static final RegistryObject<BlockEntityType<RabbitCageBlockEntity>> RABBIT_CAGE_BE =
            BLOCK_ENTITIES.register("rabbit_cage_be",
                    () -> BlockEntityType.Builder.of(RabbitCageBlockEntity::new,
                            SMALL_CAGE.get(), MEDIUM_CAGE.get(), LARGE_CAGE.get()).build(null));

    public static final RegistryObject<CreativeModeTab> RABBIT_TAB = CREATIVE_TABS.register("rabbit_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("BetterAnimal: Кролики"))
                    .icon(() -> new ItemStack(HAY_BEDDING.get()))
                    .displayItems((params, output) -> {
                        output.accept(HAY_BEDDING.get());
                        output.accept(FEEDER.get());
                        output.accept(WATERER.get());
                        output.accept(RABBIT_NEST.get());
                        output.accept(SMALL_CAGE.get());
                        output.accept(MEDIUM_CAGE.get());
                        output.accept(LARGE_CAGE.get());
                        for (RegistryObject<Block> house : RABBIT_HOUSES) {
                            output.accept(house.get());
                        }
                    })
                    .build());

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        BLOCK_ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
