package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.Species;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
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
public class RabbitRegistry {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BetterAnimalMod.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BetterAnimalMod.MODID);

    // 1. Кролик-великан (Фландр)
    public static final RegistryObject<EntityType<BetterRabbitEntity>> GIANT_RABBIT =
            ENTITIES.register("giant_rabbit", () -> EntityType.Builder.<BetterRabbitEntity>of(
                            (type, level) -> {
                                BetterRabbitEntity rabbit = new BetterRabbitEntity(type, level);
                                rabbit.setSpecies(Species.GIANT);
                                return rabbit;
                            }, MobCategory.CREATURE)
                    .sized(0.65F, 0.75F)
                    .build("giant_rabbit"));

    // 2. Обычный европейский кролик
    public static final RegistryObject<EntityType<BetterRabbitEntity>> EUROPEAN_RABBIT =
            ENTITIES.register("european_rabbit", () -> EntityType.Builder.<BetterRabbitEntity>of(
                            (type, level) -> {
                                BetterRabbitEntity rabbit = new BetterRabbitEntity(type, level);
                                rabbit.setSpecies(Species.EUROPEAN);
                                return rabbit;
                            }, MobCategory.CREATURE)
                    .sized(0.45F, 0.55F)
                    .build("european_rabbit"));

    // 3. Дикий заяц
    public static final RegistryObject<EntityType<BetterRabbitEntity>> HARE =
            ENTITIES.register("hare", () -> EntityType.Builder.<BetterRabbitEntity>of(
                            (type, level) -> {
                                BetterRabbitEntity rabbit = new BetterRabbitEntity(type, level);
                                rabbit.setSpecies(Species.HARE);
                                return rabbit;
                            }, MobCategory.CREATURE)
                    .sized(0.55F, 0.65F)
                    .build("hare"));

    // Яйца призыва для креатива
    public static final RegistryObject<Item> GIANT_RABBIT_SPAWN_EGG =
            ITEMS.register("giant_rabbit_spawn_egg",
                    () -> new ForgeSpawnEggItem(GIANT_RABBIT, 0xF5F5F5, 0xD96B6B, new Item.Properties()));

    public static final RegistryObject<Item> EUROPEAN_RABBIT_SPAWN_EGG =
            ITEMS.register("european_rabbit_spawn_egg",
                    () -> new ForgeSpawnEggItem(EUROPEAN_RABBIT, 0x8C6B4F, 0x3D2D20, new Item.Properties()));

    public static final RegistryObject<Item> HARE_SPAWN_EGG =
            ITEMS.register("hare_spawn_egg",
                    () -> new ForgeSpawnEggItem(HARE, 0x7A7267, 0x26231F, new Item.Properties()));

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(GIANT_RABBIT.get(), BetterRabbitEntity.createAttributes().build());
        event.put(EUROPEAN_RABBIT.get(), BetterRabbitEntity.createAttributes().build());
        event.put(HARE.get(), BetterRabbitEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(GIANT_RABBIT.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(EUROPEAN_RABBIT.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(HARE.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    public static void addCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GIANT_RABBIT_SPAWN_EGG);
            event.accept(EUROPEAN_RABBIT_SPAWN_EGG);
            event.accept(HARE_SPAWN_EGG);
        }
    }
}
package com.lotoi.betteranimal;

import com.lotoi.betteranimal.rabbit.RabbitRegistry;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import software.bernie.geckolib.GeckoLib;

@Mod(BetterAnimalMod.MODID)
public class BetterAnimalMod {
    public static final String MODID = "betteranimal";
    private static final Logger LOGGER = LogUtils.getLogger();

    public BetterAnimalMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        GeckoLib.initialize();
        RabbitRegistry.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("BetterAnimal mod initialized!");
    }
}
