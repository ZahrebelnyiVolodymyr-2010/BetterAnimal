package com.lotoi.betteranimal.goose;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GooseRegistry {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    public static final RegistryObject<EntityType<FarmGooseEntity>> FARM_GOOSE =
            ENTITIES.register("farm_goose", () -> EntityType.Builder.<FarmGooseEntity>of(
                            FarmGooseEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 0.85F)
                    .build("farm_goose"));

    public static final RegistryObject<Item> GOOSE_EGG =
            ITEMS.register("goose_egg", () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> GOOSE_DOWN =
            ITEMS.register("goose_down", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> RAW_GOOSE =
            ITEMS.register("raw_goose", () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(3).saturationMod(0.3F).meat().build())));

    public static final RegistryObject<Item> COOKED_GOOSE =
            ITEMS.register("cooked_goose", () -> new Item(new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(8).saturationMod(0.8F).meat().build())));

    public static final RegistryObject<Item> GOOSE_SPAWN_EGG_NEWBORN =
            ITEMS.register("goose_spawn_egg_newborn",
                    () -> new ForgeSpawnEggItem(FARM_GOOSE, 0x9E9A46, 0x4A4620, new Item.Properties()));

    public static final RegistryObject<Item> GOOSE_SPAWN_EGG_GOSLING =
            ITEMS.register("goose_spawn_egg_gosling",
                    () -> new ForgeSpawnEggItem(FARM_GOOSE, 0xD8CFA2, 0x7A6548, new Item.Properties()));

    public static final RegistryObject<Item> GOOSE_SPAWN_EGG_JUVENILE =
            ITEMS.register("goose_spawn_egg_juvenile",
                    () -> new ForgeSpawnEggItem(FARM_GOOSE, 0xDFDDD6, 0x98948C, new Item.Properties()));

    public static final RegistryObject<Item> GOOSE_SPAWN_EGG_ADULT =
            ITEMS.register("goose_spawn_egg_adult",
                    () -> new ForgeSpawnEggItem(FARM_GOOSE, 0xF4F4F4, 0xE87A24, new Item.Properties()));

    public static final RegistryObject<Item> GOOSE_SPAWN_EGG_ELDER =
            ITEMS.register("goose_spawn_egg_elder",
                    () -> new ForgeSpawnEggItem(FARM_GOOSE, 0x7A7268, 0xD86A1E, new Item.Properties()));

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(FARM_GOOSE.get(), FarmGooseEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(FARM_GOOSE.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.AND);
    }

    @SubscribeEvent
    public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GOOSE_SPAWN_EGG_NEWBORN);
            event.accept(GOOSE_SPAWN_EGG_GOSLING);
            event.accept(GOOSE_SPAWN_EGG_JUVENILE);
            event.accept(GOOSE_SPAWN_EGG_ADULT);
            event.accept(GOOSE_SPAWN_EGG_ELDER);
        }
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS || event.getTabKey() == CreativeModeTabs.MATERIALS) {
            event.accept(GOOSE_EGG);
            event.accept(GOOSE_DOWN);
            event.accept(RAW_GOOSE);
            event.accept(COOKED_GOOSE);
        }
    }
}
package com.lotoi.betteranimal.goose;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import
net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class GooseRegistry {
public static final DeferredRegister<EntityType<?>> ENTITIES =
DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BetterAnimalMod.MODID);
public static final DeferredRegister ITEMS =
DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);
public static final RegistryObject<EntityType> FARM_GOOSE =
ENTITIES.register("farm_goose", () -> EntityType.Builder.of(
FarmGooseEntity::new, MobCategory.CREATURE)
.sized(0.65F, 0.85F)
.build("farm_goose"));
public static final RegistryObject GOOSE_EGG =
ITEMS.register("goose_egg", () -> new Item(new Item.Properties().stacksTo(16)));
public static final RegistryObject GOOSE_DOWN =
ITEMS.register("goose_down", () -> new Item(new Item.Properties()));
public static final RegistryObject RAW_GOOSE =
ITEMS.register("raw_goose", () -> new Item(new Item.Properties().food(
new FoodProperties.Builder().nutrition(3).saturationMod(0.3F).meat().build())));
public static final RegistryObject COOKED_GOOSE =
ITEMS.register("cooked_goose", () -> new Item(new Item.Properties().food(
new FoodProperties.Builder().nutrition(8).saturationMod(0.8F).meat().build())));
public static final RegistryObject GOOSE_SPAWN_EGG_NEWBORN =
ITEMS.register("goose_spawn_egg_newborn",
() -> new GooseSpawnEggItem(FARM_GOOSE, 0x9E9A46, 0x4A4620, 1, new Item.Properties()));
public static final RegistryObject GOOSE_SPAWN_EGG_GOSLING =
ITEMS.register("goose_spawn_egg_gosling",
() -> new GooseSpawnEggItem(FARM_GOOSE, 0xD8CFA2, 0x7A6548, 2, new Item.Properties()));
public static final RegistryObject GOOSE_SPAWN_EGG_JUVENILE =
ITEMS.register("goose_spawn_egg_juvenile",
() -> new GooseSpawnEggItem(FARM_GOOSE, 0xDFDDD6, 0x98948C, 3, new Item.Properties()));
public static final RegistryObject GOOSE_SPAWN_EGG_ADULT =
ITEMS.register("goose_spawn_egg_adult",
() -> new GooseSpawnEggItem(FARM_GOOSE, 0xF4F4F4, 0xE87A24, 4, new Item.Properties()));
public static final RegistryObject GOOSE_SPAWN_EGG_ELDER =
ITEMS.register("goose_spawn_egg_elder",
() -> new GooseSpawnEggItem(FARM_GOOSE, 0x7A7268, 0xD86A1E, 5, new Item.Properties()));
public static void register(IEventBus modEventBus) {
ENTITIES.register(modEventBus);
ITEMS.register(modEventBus);
}
@SubscribeEvent
public static void registerAttributes(EntityAttributeCreationEvent event) {
event.put(FARM_GOOSE.get(), FarmGooseEntity.createAttributes().build());
}
@SubscribeEvent
public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
event.register(FARM_GOOSE.get(), SpawnPlacements.Type.ON_GROUND,
Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
SpawnPlacementRegisterEvent.Operation.AND);
}
@SubscribeEvent
public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
event.accept(GOOSE_SPAWN_EGG_NEWBORN);
event.accept(GOOSE_SPAWN_EGG_GOSLING);
event.accept(GOOSE_SPAWN_EGG_JUVENILE);
event.accept(GOOSE_SPAWN_EGG_ADULT);
event.accept(GOOSE_SPAWN_EGG_ELDER);
}
if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS || event.getTabKey() == CreativeModeTabs.MATERIALS) {
event.accept(GOOSE_EGG);
event.accept(GOOSE_DOWN);
event.accept(RAW_GOOSE);
event.accept(COOKED_GOOSE);
}
}
