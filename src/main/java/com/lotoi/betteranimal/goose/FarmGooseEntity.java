package com.lotoi.betteranimal.goose;

import com.lotoi.betteranimal.breeding.BreedingRegistry;
import com.lotoi.betteranimal.climate.ClimateManager;
import com.lotoi.betteranimal.crops.CropRegistry;
import com.lotoi.betteranimal.goose.GooseDataTypes.*;
import com.lotoi.betteranimal.goose.block.GooseBlocks;
import com.lotoi.betteranimal.goose.block.GooseNestBlock;
import com.lotoi.betteranimal.goose.block.GooseNestBlockEntity;
import com.lotoi.betteranimal.goose.block.LeaderBarrelBlock;
import com.lotoi.betteranimal.goose.block.WoodenTroughBlock;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.block.FeederBlock;
import com.lotoi.betteranimal.rabbit.block.WatererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FarmGooseEntity extends Animal implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<String> DATA_COLOR = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_GENDER = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_AGE_DAYS = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MAX_LIFESPAN_DAYS = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> DATA_LIVED_TICKS = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.LONG);

    private static final EntityDataAccessor<Float> DATA_STRESS = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HUNGER = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_THIRST = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_IS_LEADER = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_HAS_IMPRINT = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_OWNER_NAME = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.STRING);

    @Nullable
    private UUID imprintedPlayerUUID = null;
    @Nullable
    private UUID motherUUID = null;
    @Nullable
    private UUID mateUUID = null;
    @Nullable
    private BlockPos homeBarrelPos = null;
    @Nullable
    private BlockPos pasturePos = null;
    @Nullable
    private BlockPos pondPos = null;
    @Nullable
    private BlockPos clutchNestPos = null;
    @Nullable
    private BlockPos sleepNestPos = null;

    private final Map<UUID, Integer> grudgeDays = new HashMap<>();

    private boolean learnedEat = false;
    private boolean learnedDrink = false;
    private boolean learnedSwim = false;

    private int sticksCollected = 0;
    private int daysWithoutWalk = 0;
    private int lastDayChecked = -1;
    private int eggLayCooldownTicks = 0;
    private int loveModeTicks = 0;
    private int rageTicks = 0;
    private float hiddenAggression = 15.0f;
    private int actionTimer = 0;
    private int stretchCooldown = 600;
    private boolean wasInWater = false;
    private boolean pondValid = true;
    private int alarmCooldown = 0;

    // 0=idle, 1=walk, 2=stretch_wings, 3=attack_hiss, 4=victory_call, 5=dive_fish, 6=preen, 7=sleep_one_leg, 8=sit_nest, 9=eat_drink
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.farm_goose.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.farm_goose.walk");
    private static final RawAnimation ANIM_STRETCH = RawAnimation.begin().thenPlay("animation.farm_goose.stretch_wings");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenLoop("animation.farm_goose.attack_hiss");
    private static final RawAnimation ANIM_VICTORY = RawAnimation.begin().thenPlay("animation.farm_goose.victory_call");
    private static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenPlay("animation.farm_goose.dive_fish");
    private static final RawAnimation ANIM_PREEN = RawAnimation.begin().thenPlay("animation.farm_goose.preen");
    private static final RawAnimation ANIM_SLEEP = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.sleep_one_leg");
    private static final RawAnimation ANIM_SIT_NEST = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.sit_nest");
    private static final RawAnimation ANIM_EAT = RawAnimation.begin().thenLoop("animation.farm_goose.eat_drink");

    public FarmGooseEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
        this.stretchCooldown = 400 + this.random.nextInt(900);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_COLOR, GooseColor.GRAY.getId());
        this.entityData.define(DATA_GENDER, GooseGender.FEMALE.getId());
        this.entityData.define(DATA_AGE_DAYS, 75);
        this.entityData.define(DATA_MAX_LIFESPAN_DAYS, 760);
        this.entityData.define(DATA_LIVED_TICKS, 0L);
        this.entityData.define(DATA_STRESS, 0.0f);
        this.entityData.define(DATA_HUNGER, 100.0f);
        this.entityData.define(DATA_THIRST, 100.0f);
        this.entityData.define(DATA_ACTION, 0);
        this.entityData.define(DATA_IS_LEADER, false);
        this.entityData.define(DATA_HAS_IMPRINT, false);
        this.entityData.define(DATA_OWNER_NAME, "");
    }

    public void triggerAction(int actionId, int ticks) {
        this.entityData.set(DATA_ACTION, actionId);
        this.actionTimer = ticks;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.3D, 1.45D,
                e -> this.getStage().getId() <= 3));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7.0F, 1.25D, 1.4D,
                e -> this.getStage().getId() <= 3 && !isImprintedTo(e)));

        this.goalSelector.addGoal(3, new GooseMeleeAttackGoal(this, 1.35D));
        this.goalSelector.addGoal(4, new GooseEatAndDrinkGoal(this, 1.15D));
        this.goalSelector.addGoal(5, new SitAndTendNestGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new GanderGuardNestGoal(this, 1.15D));
        this.goalSelector.addGoal(7, new FollowMotherGoslingGoal(this, 1.25D));
        this.goalSelector.addGoal(8, new GatherSticksAndWeaveGoal(this, 1.1D));
        this.goalSelector.addGoal(9, new LeaderFlockRoutineGoal(this, 1.05D));
        this.goalSelector.addGoal(10, new FollowLeaderFlockGoal(this, 1.12D));
        this.goalSelector.addGoal(11, new SwimAndDiveFishGoal(this, 1.05D));
        this.goalSelector.addGoal(12, new BegOwnerGoal(this, 1.05D));
        this.goalSelector.addGoal(13, new TemptGoal(this, 1.05D,
                Ingredient.of(Items.WHEAT_SEEDS, Items.WHEAT, CropRegistry.CORN_KERNELS.get(), CropRegistry.CORN_COB.get(), BreedingRegistry.HEART_GRAIN.get()), false));
this.goalSelector.addGoal(14, new RandomStrollGoal(this, 0.95D));
this.goalSelector.addGoal(15, new LookAtPlayerGoal(this, Player.class, 8.0F));
this.goalSelector.addGoal(16, new RandomLookAroundGoal(this));
}
@Nullable
@Override
public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
@Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
this.setGooseColor(GooseColor.getRandom(this.random));
this.setGooseGender(GooseGender.getRandom(this.random));
this.setMaxLifespanDays(730 + this.random.nextInt(71));
if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
this.setAgeDays(80 + this.random.nextInt(120));
this.learnedEat = true;
this.learnedDrink = true;
this.learnedSwim = true;
}
return data;
}
public void configureFromSpawnEgg(int stageId) {
int days = switch (stageId) {
case 1 -> 0;
case 2 -> 12;
case 3 -> 35;
case 5 -> 560;
default -> 85;
};
this.setAgeDays(days);
this.setMaxLifespanDays(730 + this.random.nextInt(71));
if (stageId >= 2) {
this.learnedEat = true;
this.learnedDrink = true;
this.learnedSwim = true;
}
}
   @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            long lived = this.getLivedTicks() + 1L;
            this.setLivedTicks(lived);

            long worldTicks = ClimateManager.getCurrentTicks(serverLevel);
            int currentDay = (int) (worldTicks / ClimateManager.TICKS_PER_DAY);
            if (this.lastDayChecked == -1) {
                this.lastDayChecked = currentDay;
            } else if (currentDay > this.lastDayChecked) {
                int diff = currentDay - this.lastDayChecked;
                this.lastDayChecked = currentDay;
                onGameDaysPassed(serverLevel, diff, worldTicks);
            }

            if (this.eggLayCooldownTicks > 0) this.eggLayCooldownTicks--;
            if (this.stretchCooldown > 0) this.stretchCooldown--;
            if (this.alarmCooldown > 0) this.alarmCooldown--;

            if (this.loveModeTicks > 0) {
                this.loveModeTicks--;
                if (this.loveModeTicks % 15 == 0) {
                    serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.9, this.getZ(), 1, 0.25, 0.2, 0.25, 0.02);
                }
            }

            // Импринтинг работает ТОЛЬКО на 1-й стадии (0-10 дней) на самого первого увиденного игрока
            if (this.getStage() == GooseStage.NEWBORN && this.imprintedPlayerUUID == null && this.tickCount % 10 == 0) {
                Player firstSeen = serverLevel.getNearestPlayer(this, 6.0D);
                if (firstSeen != null) {
                    this.imprintedPlayerUUID = firstSeen.getUUID();
                    this.entityData.set(DATA_HAS_IMPRINT, true);
                    this.entityData.set(DATA_OWNER_NAME, firstSeen.getName().getString());
                    serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 4, 0.2, 0.2, 0.2, 0.02);
                }
            }

            // Потребности: новорождённые первые 2 дня (ageDays < 2) сыты и без жажды
            if (this.tickCount % 20 == 0) {
                if (this.getAgeDays() >= 2) {
                    this.setHunger(Math.max(0.0f, this.getHunger() - 0.045f));
                    this.setThirst(Math.max(0.0f, this.getThirst() - 0.055f));
                }
                updateFlockAndBehavior(serverLevel, worldTicks);
            }

            // Проверка выхода из воды -> чистка перьев и брызги
            boolean inWater = this.isInWater();
            if (this.wasInWater && !inWater) {
                this.triggerAction(6, 55);
                serverLevel.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.3, 0.2, 0.3, 0.05);
            }
            this.wasInWater = inWater;

            // Вспышка немотивированной агрессии у взрослых гусей (10-15 сек)
            if (this.rageTicks > 0) {
                this.rageTicks--;
                this.triggerAction(3, 10);
                if (this.rageTicks == 0) {
                    this.setTarget(null);
                    this.triggerAction(4, 35);
                    this.playSound(SoundEvents.PARROT_IMITATE_PHANTOM, 1.0F, 0.65F);
                }
            } else if (this.getStage().getId() >= 4 && this.tickCount % 40 == 0) {
                float delta = (this.random.nextFloat() - 0.46f) * (this.getGooseGender() == GooseGender.MALE ? 4.5f : 2.2f);
                if (this.daysWithoutWalk >= 3) delta += 3.0f;
                this.hiddenAggression = Math.max(0.0f, Math.min(100.0f, this.hiddenAggression + delta));

                if (Float.compare(this.hiddenAggression, 88.0f) == 1 && this.random.nextInt(12) == 0) {
                    this.hiddenAggression = 25.0f;
                    this.rageTicks = 200 + this.random.nextInt(100);
                    this.playSound(SoundEvents.RAVAGER_ROAR, 0.55F, 1.65F);
                }
            }

            // Вытаптывание тропинок при ходьбе
            if (this.onGround() && Double.compare(this.getDeltaMovement().horizontalDistanceSqr(), 0.003D) == 1 && this.random.nextInt(35) == 0) {
                BlockPos below = this.blockPosition().below();
                if (serverLevel.getBlockState(below).is(Blocks.GRASS_BLOCK)) {
                    serverLevel.setBlockAndUpdate(below, Blocks.DIRT_PATH.defaultBlockState());
                }
            }

            // Разминка крыльями вертикально
            if (this.actionTimer > 0) {
                this.actionTimer--;
                if (this.actionTimer == 0) {
                    this.entityData.set(DATA_ACTION, 0);
                }
            } else if (this.onGround() && !inWater && this.stretchCooldown == 0 && this.random.nextInt(50) == 0) {
                this.stretchCooldown = 800 + this.random.nextInt(1200);
                this.triggerAction(2, 45);
            }

            // Зимний сон на одной лапе ночью в помещении
            int hour = ClimateManager.getHour(worldTicks);
            if ((hour >= 21 || hour <= 5) && this.actionTimer == 0 && this.getNavigation().isDone() && !inWater) {
                float temp = ClimateManager.getTemperatureAt(serverLevel, this.blockPosition());
                if (Float.compare(temp, 5.0f) == -1) {
                    this.triggerAction(7, 100);
                }
            }
        }
    }

    private void onGameDaysPassed(ServerLevel level, int days, long worldTicks) {
        int newAge = this.getAgeDays() + days;
        this.setAgeDays(newAge);

        if (newAge >= this.getMaxLifespanDays()) {
            this.discard();
            return;
        }

        if (this.getStage().getId() >= 2) {
            this.learnedEat = true;
            this.learnedDrink = true;
            this.learnedSwim = true;
        }

        // Уменьшаем таймер обиды на игроков
        grudgeDays.entrySet().removeIf(entry -> {
            entry.setValue(entry.getValue() - days);
            return entry.getValue() <= 0;
        });

        // Проверка прогулки раз в 3 дня
        if (level.canSeeSky(this.blockPosition())) {
            this.daysWithoutWalk = 0;
        } else {
            this.daysWithoutWalk += days;
        }

        // Сезонная линька (весна - март, конец лета - август): сброс пуха
        int month = ClimateManager.getMonthIndex(worldTicks);
        if ((month == 2 || month == 7) && this.getStage().getId() >= 4 && this.random.nextInt(4) == 0) {
            ItemEntity down = new ItemEntity(level, this.getX(), this.getY() + 0.3, this.getZ(), new ItemStack(GooseRegistry.GOOSE_DOWN.get()));
            level.addFreshEntity(down);
        }
    }

    private void updateFlockAndBehavior(ServerLevel level, long worldTicks) {
        var flock = level.getEntitiesOfClass(FarmGooseEntity.class, this.getBoundingBox().inflate(24.0D), LivingEntity::isAlive);
        var adults = flock.stream().filter(g -> g.getStage().getId() >= 4).toList();

        // Определение вожака (самый старый гусак среди взрослых, если <= 15 взрослых)
        if (this.getStage().getId() >= 4 && this.getGooseGender() == GooseGender.MALE) {
            var males = adults.stream().filter(g -> g.getGooseGender() == GooseGender.MALE).toList();
            FarmGooseEntity oldestMale = males.stream().max(Comparator.comparingInt(FarmGooseEntity::getAgeDays)).orElse(this);
            boolean shouldLead = (oldestMale == this);
            this.entityData.set(DATA_IS_LEADER, shouldLead);

            // Если стая переполнена (> 15 взрослых) и этот гусь молодой взрослый (75-95 дней) - отпочковывается искать свой дом
            if (adults.size() > 15 && this.getAgeDays() < 95 && this.homeBarrelPos != null) {
                this.homeBarrelPos = null;
                this.pasturePos = null;
                this.pondPos = null;
            }

            // Бой самцов в начале сезона размножения (февраль-март), если самцов больше чем самок
            int month = ClimateManager.getMonthIndex(worldTicks);
            long femalesCount = adults.stream().filter(g -> g.getGooseGender() == GooseGender.FEMALE).count();
            if ((month == 1 || month == 2) && males.size() > femalesCount && males.size() > 1 && this.random.nextInt(25) == 0) {
                for (FarmGooseEntity rival : males) {
                    if (rival != this && rival.getAgeDays() < this.getAgeDays()) {
                        this.setTarget(rival);
                        this.rageTicks = 140;
                        break;
                    }
                }
            }
        } else {
            this.entityData.set(DATA_IS_LEADER, false);
        }

        // Поиск бочки-гнезда вожака
        if (this.isLeader() && (this.homeBarrelPos == null || !(level.getBlockState(this.homeBarrelPos).getBlock() instanceof LeaderBarrelBlock))) {
            this.homeBarrelPos = findNearbyBarrel(level, this.blockPosition(), 20);
        }

        // Утренняя перекличка при открытии двери и попадании солнечного света на вожака
        int hour = ClimateManager.getHour(worldTicks);
        if (this.isLeader() && hour >= 6 && hour <= 9 && level.canSeeSky(this.blockPosition()) && this.alarmCooldown == 0) {
            this.alarmCooldown = 6000;
            this.triggerAction(4, 40);
            this.playSound(SoundEvents.PARROT_IMITATE_PHANTOM, 1.0F, 0.85F);
            for (FarmGooseEntity member : flock) {
                if (member != this) {
                    member.playSound(SoundEvents.PARROT_AMBIENT, 0.8F, 0.9F);
                }
            }
        }

        // Тревожный гогот при виде враждебных мобов
        if (this.alarmCooldown == 0) {
            var monsters = level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(12.0D));
            if (!monsters.isEmpty()) {
                this.alarmCooldown = 160;
                this.triggerAction(3, 30);
                this.playSound(SoundEvents.RAVAGER_ROAR, 0.65F, 1.7F);
              // Пугаем кроликов рядом шумом
for (BetterRabbitEntity rabbit : level.getEntitiesOfClass(BetterRabbitEntity.class, this.getBoundingBox().inflate(8.0D))) {
rabbit.addStress(12.0f);
}
}
}
// Оценка стресса: одиночество (< 3 гусей), яркий свет в ночлеге, прогулки, водоём 15x15
float stressDelta = -0.2f;
if (flock.size() < 3) stressDelta += 0.5f;
if (this.daysWithoutWalk >= 3) stressDelta += 0.4f;
if (!level.canSeeSky(this.blockPosition())) {
int light = level.getMaxLocalRawBrightness(this.blockPosition());
if (light > 7) {
stressDelta += 0.45f; // не любят яркий свет в ночлеге (редстоун-факел даёт <= 7)
}
}
if (this.pondPos != null && !this.pondValid) {
stressDelta += 0.35f;
}
this.setStress(Math.max(0.0f, Math.min(100.0f, this.getStress() + stressDelta)));
// Кладка яиц гусыней в конце зимы - начале весны (февраль-апрель) или от любовного зерна
if (this.getGooseGender() == GooseGender.FEMALE && this.getStage().getId() >= 4 && this.eggLayCooldownTicks == 0) {
int month = ClimateManager.getMonthIndex(worldTicks);
boolean breedingSeason = (month == 1 || month == 2 || month == 3);
if ((breedingSeason || this.loveModeTicks > 0) && Float.compare(this.getStress(), 45.0f) == -1 && Float.compare(this.getHunger(), 50.0f) == 1) {
tryLayFertilizedEgg(level, adults);
}
}
}
private void tryLayFertilizedEgg(ServerLevel level, java.util.List adults) {
FarmGooseEntity mate = adults.stream()
.filter(g -> g.getGooseGender() == GooseGender.MALE)
.findFirst().orElse(null);
if (mate == null && this.loveModeTicks == 0) return;
if (this.clutchNestPos == null || !(level.getBlockEntity(this.clutchNestPos) instanceof GooseNestBlockEntity)) {
this.clutchNestPos = findOrCreateClutchNest(level);
}
if (this.clutchNestPos != null && level.getBlockEntity(this.clutchNestPos) instanceof GooseNestBlockEntity nestBE) {
GooseColor fatherColor = mate != null ? mate.getGooseColor() : this.getGooseColor();
UUID fatherId = mate != null ? mate.getUUID() : null;
if (nestBE.addFertilizedEgg(this, fatherColor, fatherId)) {
this.mateUUID = fatherId;
this.loveModeTicks = 0;
this.eggLayCooldownTicks = 36000; // ~полдня между яйцами в кладке
this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.85F);
}
}
}
@Nullable
private BlockPos findOrCreateClutchNest(ServerLevel level) {
BlockPos origin = this.homeBarrelPos != null ? this.homeBarrelPos : this.blockPosition();
for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -6), origin.offset(6, 2, 6))) {
if (level.getBlockEntity(p) instanceof GooseNestBlockEntity nest && nest.getEggCount() < GooseNestBlockEntity.MAX_EGGS) {
if (nest.getMotherUUID() == null || nest.getMotherUUID().equals(this.getUUID())) {
return p.immutable();
}
}
}
return null;
}
@Nullable
private BlockPos findNearbyBarrel(ServerLevel level, BlockPos center, int radius) {
for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -3, -radius), center.offset(radius, 3, radius))) {
if (level.getBlockState(p).getBlock() instanceof LeaderBarrelBlock) {
return p.immutable();
}
}
return null;
}
public boolean isPondBigEnough(Level level, BlockPos waterCenter) {
int waterBlocks = 0;
for (int dx = -7; dx <= 7; dx++) {
for (int dz = -7; dz <= 7; dz++) {
BlockPos check = waterCenter.offset(dx, 0, dz);
if (level.getFluidState(check).is(FluidTags.WATER)) {
waterBlocks++;
}
}
}
return waterBlocks >= 150; // ~15x15 водоём глубиной >= 1 блок
}
public boolean canSwimInCurrentSeason(Level level) {
long ticks = ClimateManager.getCurrentTicks(level);
int month = ClimateManager.getMonthIndex(ticks);
// С октября (9) до конца сезона размножения (апрель = 3) перестают плавать по мере падения температуры
if (month >= 10 || month <= 2) return false;
float temp = ClimateManager.getTemperatureAt(level, this.blockPosition());
if (Float.compare(temp, 4.0f) == -1) return false;
if (Float.compare(temp, 12.0f) == -1) return this.random.nextInt(4) == 0;
return true;
}
   @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean res = super.hurt(source, amount);
        if (res && !this.level().isClientSide) {
            this.addStress(25.0f);
            if (source.getEntity() instanceof Player attacker) {
                this.grudgeDays.put(attacker.getUUID(), 5);
                this.rageTicks = 260;
                this.setTarget(attacker);
            }
        }
        return res;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.is(BreedingRegistry.HEART_GRAIN.get())) {
            if (!this.level().isClientSide && this.getStage().getId() >= 4) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.loveModeTicks = 1200;
                this.eggLayCooldownTicks = 0;
                this.playSound(SoundEvents.GENERIC_EAT, 0.9F, 1.1F);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.9, this.getZ(), 6, 0.3, 0.2, 0.3, 0.03);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (isFood(stack)) {
            if (!this.level().isClientSide) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.setHunger(Math.min(100.0f, this.getHunger() + 25.0f));
                this.setStress(Math.max(0.0f, this.getStress() - 5.0f));
                this.playSound(SoundEvents.GENERIC_EAT, 0.9F, 1.1F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT_SEEDS) || stack.is(Items.WHEAT)
                || stack.is(CropRegistry.CORN_KERNELS.get()) || stack.is(CropRegistry.CORN_COB.get())
                || stack.is(Items.DANDELION);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.getStage().getId() >= 4) {
            this.spawnAtLocation(new ItemStack(this.isOnFire() ? GooseRegistry.COOKED_GOOSE.get() : GooseRegistry.RAW_GOOSE.get(), 2));
            this.spawnAtLocation(new ItemStack(GooseRegistry.GOOSE_DOWN.get(), 1 + this.random.nextInt(2)));
            this.spawnAtLocation(new ItemStack(Items.FEATHER, 2 + this.random.nextInt(3)));
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }

    @Override
    public boolean isBaby() { return this.getStage().getId() <= 2; }

    public GooseColor getGooseColor() { return GooseColor.byId(this.entityData.get(DATA_COLOR)); }
    public void setGooseColor(GooseColor c) { this.entityData.set(DATA_COLOR, c.getId()); }

    public GooseGender getGooseGender() { return GooseGender.byId(this.entityData.get(DATA_GENDER)); }
    public void setGooseGender(GooseGender g) { this.entityData.set(DATA_GENDER, g.getId()); }

    public int getAgeDays() { return this.entityData.get(DATA_AGE_DAYS); }
    public void setAgeDays(int d) { this.entityData.set(DATA_AGE_DAYS, d); }

    public int getMaxLifespanDays() { return this.entityData.get(DATA_MAX_LIFESPAN_DAYS); }
    public void setMaxLifespanDays(int d) { this.entityData.set(DATA_MAX_LIFESPAN_DAYS, d); }

    public long getLivedTicks() { return this.entityData.get(DATA_LIVED_TICKS); }
    public void setLivedTicks(long t) { this.entityData.set(DATA_LIVED_TICKS, t); }

    public GooseStage getStage() { return GooseStage.fromAgeDays(this.getAgeDays()); }

    public float getStress() { return this.entityData.get(DATA_STRESS); }
    public void setStress(float s) { this.entityData.set(DATA_STRESS, Math.max(0.0f, Math.min(100.0f, s))); }
    public void addStress(float d) { this.setStress(this.getStress() + d); }

    public float getHunger() { return this.entityData.get(DATA_HUNGER); }
    public void setHunger(float h) { this.entityData.set(DATA_HUNGER, h); }

    public float getThirst() { return this.entityData.get(DATA_THIRST); }
    public void setThirst(float t) { this.entityData.set(DATA_THIRST, t); }

    public boolean isLeader() { return this.entityData.get(DATA_IS_LEADER); }
    public boolean hasImprint() { return this.entityData.get(DATA_HAS_IMPRINT); }
    public String getOwnerName() { return this.entityData.get(DATA_OWNER_NAME); }
    public boolean isImprintedTo(Entity e) { return this.imprintedPlayerUUID != null && this.imprintedPlayerUUID.equals(e.getUUID()); }
    public void setMotherUUID(@Nullable UUID id) { this.motherUUID = id; }

    public String getFormattedLivedTime() {
        long totalSec = this.getLivedTicks() / 20L;
        long hours = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        return hours + "ч " + mins + "м";
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("GooseColor", this.getGooseColor().getId());
        tag.putString("GooseGender", this.getGooseGender().getId());
        tag.putInt("AgeDays", this.getAgeDays());
        tag.putInt("MaxLifespanDays", this.getMaxLifespanDays());
        tag.putLong("LivedTicks", this.getLivedTicks());
        tag.putFloat("Stress", this.getStress());
        tag.putFloat("Hunger", this.getHunger());
        tag.putFloat("Thirst", this.getThirst());
        tag.putBoolean("LearnedEat", this.learnedEat);
        tag.putBoolean("LearnedDrink", this.learnedDrink);
        tag.putBoolean("LearnedSwim", this.learnedSwim);
        tag.putInt("Sticks", this.sticksCollected);
        tag.putInt("DaysNoWalk", this.daysWithoutWalk);
        tag.putString("OwnerName", this.getOwnerName());
        if (this.imprintedPlayerUUID != null) tag.putUUID("ImprintedPlayer", this.imprintedPlayerUUID);
        if (this.motherUUID != null) tag.putUUID("MotherUUID", this.motherUUID);
        if (this.mateUUID != null) tag.putUUID("MateUUID", this.mateUUID);
        if (this.homeBarrelPos != null) tag.putLong("HomeBarrel", this.homeBarrelPos.asLong());
        if (this.clutchNestPos != null) tag.putLong("ClutchNest", this.clutchNestPos.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GooseColor")) this.setGooseColor(GooseColor.byId(tag.getString("GooseColor")));
        if (tag.contains("GooseGender")) this.setGooseGender(GooseGender.byId(tag.getString("GooseGender")));
        if (tag.contains("AgeDays")) this.setAgeDays(tag.getInt("AgeDays"));
        if (tag.contains("MaxLifespanDays")) this.setMaxLifespanDays(tag.getInt("MaxLifespanDays"));
        if (tag.contains("LivedTicks")) this.setLivedTicks(tag.getLong("LivedTicks"));
        if (tag.contains("Stress")) this.setStress(tag.getFloat("Stress"));
        if (tag.contains("Hunger")) this.setHunger(tag.getFloat("Hunger"));
        if (tag.contains("Thirst")) this.setThirst(tag.getFloat("Thirst"));
        this.learnedEat = tag.getBoolean("LearnedEat");
        this.learnedDrink = tag.getBoolean("LearnedDrink");
        this.learnedSwim = tag.getBoolean("LearnedSwim");
        this.sticksCollected = tag.getInt("Sticks");
        this.daysWithoutWalk = tag.getInt("DaysNoWalk");
        if (tag.contains("OwnerName")) this.entityData.set(DATA_OWNER_NAME, tag.getString("OwnerName"));
        if (tag.hasUUID("ImprintedPlayer")) {
            this.imprintedPlayerUUID = tag.getUUID("ImprintedPlayer");
            this.entityData.set(DATA_HAS_IMPRINT, true);
        }
        if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
        if (tag.hasUUID("MateUUID")) this.mateUUID = tag.getUUID("MateUUID");
        if (tag.contains("HomeBarrel")) this.homeBarrelPos = BlockPos.of(tag.getLong("HomeBarrel"));
        if (tag.contains("ClutchNest")) this.clutchNestPos = BlockPos.of(tag.getLong("ClutchNest"));
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.PARROT_AMBIENT; }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PARROT_HURT; }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PARROT_DEATH; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 3, state -> {
            int act = this.entityData.get(DATA_ACTION);
            if (act == 2) return state.setAndContinue(ANIM_STRETCH);
            if (act == 3) return state.setAndContinue(ANIM_ATTACK);
            if (act == 4) return state.setAndContinue(ANIM_VICTORY);
            if (act == 5) return state.setAndContinue(ANIM_DIVE);
            if (act == 6) return state.setAndContinue(ANIM_PREEN);
            if (act == 7) return state.setAndContinue(ANIM_SLEEP);
            if (act == 8) return state.setAndContinue(ANIM_SIT_NEST);
            if (act == 9) return state.setAndContinue(ANIM_EAT);
            if (state.isMoving()) return state.setAndContinue(ANIM_WALK);
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }

    // --- ЦЕЛИ ИИ ГУСЯ ---

    static class GooseMeleeAttackGoal extends MeleeAttackGoal {
        private final FarmGooseEntity goose;

        public GooseMeleeAttackGoal(FarmGooseEntity goose, double speed) {
            super(goose, speed, true);
            this.goose = goose;
        }

        @Override
      public boolean canUse() {
if (this.goose.getStage().getId() < 4) return false;
if (this.goose.rageTicks > 0 && this.goose.getTarget() == null) {
Player near = this.goose.level().getNearestPlayer(this.goose, 7.0D);
if (near != null && !this.goose.isImprintedTo(near)) {
this.goose.setTarget(near);
}
}
return this.goose.getTarget() != null && this.goose.getTarget().isAlive();
}
}
static class GooseEatAndDrinkGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
private BlockPos targetPos;
private boolean isDrinkMode;
private int actionTicks;
public GooseEatAndDrinkGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.goose.getAgeDays() < 2) return false;
boolean needFood = Float.compare(this.goose.getHunger(), 75.0f) == -1;
boolean needWater = Float.compare(this.goose.getThirst(), 75.0f) == -1;
if (!needFood && !needWater) return false;
// Гусёнок должен сначала увидеть, как мама ест/пьёт
if (this.goose.getStage().getId() <= 2) {
if (needFood && !this.goose.learnedEat) return checkMotherTeaching(true);
if (needWater && !this.goose.learnedDrink) return checkMotherTeaching(false);
}
this.isDrinkMode = needWater && (!needFood || this.goose.getThirst() < this.goose.getHunger());
this.targetPos = findSource(this.isDrinkMode);
return this.targetPos != null;
}
private boolean checkMotherTeaching(boolean eat) {
if (this.goose.motherUUID == null || !(this.goose.level() instanceof ServerLevel sl)) return false;
if (sl.getEntity(this.goose.motherUUID) instanceof FarmGooseEntity mom && mom.entityData.get(DATA_ACTION) == 9) {
if (eat) this.goose.learnedEat = true;
else this.goose.learnedDrink = true;
}
return false;
}
@Nullable
private BlockPos findSource(boolean drink) {
BlockPos origin = this.goose.blockPosition();
for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -2, -10), origin.offset(10, 2, 10))) {
BlockState s = this.goose.level().getBlockState(p);
if (s.getBlock() instanceof WoodenTroughBlock) {
int c = s.getValue(WoodenTroughBlock.CONTENT);
int lvl = s.getValue(WoodenTroughBlock.LEVEL);
if (lvl > 0 && ((drink && c == 2) || (!drink && c == 1))) return p.immutable();
}
if (drink && (s.getBlock() instanceof WatererBlock && s.getValue(WatererBlock.LEVEL) > 0 || s.getFluidState().is(FluidTags.WATER))) {
return p.immutable();
}
if (!drink && ((s.getBlock() instanceof FeederBlock && s.getValue(FeederBlock.LEVEL) > 0) || s.getBlock() instanceof TallGrassBlock)) {
return p.immutable();
}
}
return null;
}
@Override
public void start() {
this.actionTicks = 0;
this.goose.getNavigation().moveTo(this.targetPos.getX() + 0.5, this.targetPos.getY(), this.targetPos.getZ() + 0.5, this.speed);
}
@Override
public boolean canContinueToUse() {
return this.targetPos != null && this.actionTicks < 40;
}
@Override
public void tick() {
if (this.goose.blockPosition().distSqr(this.targetPos) > 2.8D) {
this.goose.getNavigation().moveTo(this.targetPos.getX() + 0.5, this.targetPos.getY(), this.targetPos.getZ() + 0.5, this.speed);
return;
}
this.goose.getNavigation().stop();
this.goose.triggerAction(9, 10);
this.actionTicks++;
if (this.actionTicks == 30) {
BlockState s = this.goose.level().getBlockState(this.targetPos);
if (s.getBlock() instanceof WoodenTroughBlock) {
int lvl = s.getValue(WoodenTroughBlock.LEVEL);
if (lvl > 0) {
int next = lvl - 1;
this.goose.level().setBlock(this.targetPos, s.setValue(WoodenTroughBlock.LEVEL, next).setValue(WoodenTroughBlock.CONTENT, next == 0 ? 0 : s.getValue(WoodenTroughBlock.CONTENT)), 3);
if (this.isDrinkMode) this.goose.setThirst(Math.min(100.0f, this.goose.getThirst() + 35.0f));
else this.goose.setHunger(Math.min(100.0f, this.goose.getHunger() + 30.0f));
}
} else if (this.isDrinkMode) {
this.goose.setThirst(Math.min(100.0f, this.goose.getThirst() + 35.0f));
} else {
if (s.getBlock() instanceof TallGrassBlock) this.goose.level().destroyBlock(this.targetPos, false);
this.goose.setHunger(Math.min(100.0f, this.goose.getHunger() + 25.0f));
}
}
}
}
static class SitAndTendNestGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
public SitAndTendNestGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.goose.getGooseGender() != GooseGender.FEMALE || this.goose.clutchNestPos == null) return false;
if (Float.compare(this.goose.getHunger(), 35.0f) == -1 || Float.compare(this.goose.getThirst(), 35.0f) == -1) return false;
return this.goose.level().getBlockEntity(this.goose.clutchNestPos) instanceof GooseNestBlockEntity nest && nest.getEggCount() > 0;
}
@Override
public void tick() {
if (this.goose.blockPosition().distSqr(this.goose.clutchNestPos) > 1.8D) {
this.goose.getNavigation().moveTo(this.goose.clutchNestPos.getX() + 0.5, this.goose.clutchNestPos.getY(), this.goose.clutchNestPos.getZ() + 0.5, this.speed);
} else {
this.goose.getNavigation().stop();
this.goose.triggerAction(8, 15);
if (this.goose.tickCount % 60 == 0 && this.goose.level().getBlockEntity(this.goose.clutchNestPos) instanceof GooseNestBlockEntity nest) {
this.goose.triggerAction(9, 20);
if (nest.hasRottenEggs()) {
nest.discardRottenEggs();
}
}
}
}
}
static class GanderGuardNestGoal extends Goal {
private final FarmGooseEntity gander;
private final double speed;
private BlockPos guardPos;
public GanderGuardNestGoal(FarmGooseEntity gander, double speed) {
this.gander = gander;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.gander.getGooseGender() != GooseGender.MALE || this.gander.getStage().getId() < 4) return false;
var females = this.gander.level().getEntitiesOfClass(FarmGooseEntity.class, this.gander.getBoundingBox().inflate(12.0D),
f -> f.getGooseGender() == GooseGender.FEMALE && f.clutchNestPos != null);
if (females.isEmpty()) return false;
this.guardPos = females.get(0).clutchNestPos;
return this.guardPos != null;
}
@Override
public void tick() {
if (this.gander.blockPosition().distSqr(this.guardPos) > 9.0D) {
this.gander.getNavigation().moveTo(this.guardPos.getX() + 1.5, this.guardPos.getY(), this.guardPos.getZ() + 1.5, this.speed);
}
Player intruder = this.gander.level().getNearestPlayer(this.gander, 3.5D);
if (intruder != null && !this.gander.isImprintedTo(intruder)) {
this.gander.setTarget(intruder);
this.gander.rageTicks = 120;
}
}
}
static class FollowMotherGoslingGoal extends Goal {
private final FarmGooseEntity baby;
private final double speed;
private FarmGooseEntity mom;
public FollowMotherGoslingGoal(FarmGooseEntity baby, double speed) {
this.baby = baby;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.baby.getStage().getId() > 2 || this.baby.motherUUID == null) return false;
if (this.baby.level() instanceof ServerLevel sl && sl.getEntity(this.baby.motherUUID) instanceof FarmGooseEntity m && m.isAlive()) {
if (this.baby.distanceToSqr(m) > 4.0D) {
this.mom = m;
return true;
}
}
return false;
}
@Override
public void tick() {
if (this.mom != null) {
this.baby.getNavigation().moveTo(this.mom, this.speed);
}
}
}
static class GatherSticksAndWeaveGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
public GatherSticksAndWeaveGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.goose.getGooseGender() != GooseGender.FEMALE || this.goose.getStage().getId() < 4) return false;
return this.goose.sleepNestPos == null && this.goose.getRandom().nextInt(120) == 0;
}
@Override
public void tick() {
if (this.goose.sticksCollected < 4) {
if (this.goose.random.nextInt(100) < 13) {
this.goose.sticksCollected++;
this.goose.triggerAction(9, 15);
}
} else {
BlockPos target = this.goose.homeBarrelPos != null ? this.goose.homeBarrelPos.offset(this.goose.random.nextInt(5) - 2, 0, this.goose.random.nextInt(5) - 2) : this.goose.blockPosition();
if (this.goose.blockPosition().distSqr(target) > 3.0D) {
this.goose.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, this.speed);
} else if (this.goose.level().getBlockState(target).isAir()) {
this.goose.level().setBlock(target, GooseBlocks.GOOSE_NEST.get().defaultBlockState(), 3);
if (this.goose.level().getBlockEntity(target) instanceof GooseNestBlockEntity be) {
be.setSleepingNest(true);
be.bindMother(this.goose);
}
this.goose.sleepNestPos = target;
this.goose.sticksCollected = 0;
}
}
}
}
static class LeaderFlockRoutineGoal extends Goal {
private final FarmGooseEntity leader;
private final double speed;
public LeaderFlockRoutineGoal(FarmGooseEntity leader, double speed) {
this.leader = leader;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
return this.leader.isLeader() && this.leader.homeBarrelPos != null && this.leader.getRandom().nextInt(60) == 0;
}
@Override
public void start() {
long ticks = ClimateManager.getCurrentTicks(this.leader.level());
int hour = ClimateManager.getHour(ticks);
if (hour >= 19 || hour <= 5) {
this.leader.getNavigation().moveTo(this.leader.homeBarrelPos.getX() + 0.5, this.leader.homeBarrelPos.getY(), this.leader.homeBarrelPos.getZ() + 0.5, this.speed * 1.15);
return;
}
if (hour >= 12 && hour <= 16 && this.leader.canSwimInCurrentSeason(this.leader.level())) {
if (this.leader.pondPos == null) {
for (BlockPos p : BlockPos.betweenClosed(this.leader.homeBarrelPos.offset(-24, -3, -24), this.leader.homeBarrelPos.offset(24, 3, 24))) {
if (this.leader.level().getFluidState(p).is(FluidTags.WATER)) {
this.leader.pondPos = p.immutable();
this.leader.pondValid = this.leader.isPondBigEnough(this.leader.level(), p);
break;
}
}
}
if (this.leader.pondPos != null) {
this.leader.getNavigation().moveTo(this.leader.pondPos.getX() + 0.5, this.leader.pondPos.getY(), this.leader.pondPos.getZ() + 0.5, this.speed);
return;
}
}
if (this.leader.pasturePos == null) {
this.leader.pasturePos = this.leader.homeBarrelPos.offset(this.leader.random.nextInt(24) - 12, 0, this.leader.random.nextInt(24) - 12);
}
this.leader.getNavigation().moveTo(this.leader.pasturePos.getX() + 0.5, this.leader.pasturePos.getY(), this.leader.pasturePos.getZ() + 0.5, this.speed);
}
}
static class FollowLeaderFlockGoal extends Goal {
private final FarmGooseEntity member;
private final double speed;
private FarmGooseEntity leader;
public FollowLeaderFlockGoal(FarmGooseEntity member, double speed) {
this.member = member;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.member.isLeader() || this.member.getStage().getId() <= 2) return false;
var leaders = this.member.level().getEntitiesOfClass(FarmGooseEntity.class, this.member.getBoundingBox().inflate(24.0D), FarmGooseEntity::isLeader);
if (leaders.isEmpty()) return false;
FarmGooseEntity l = leaders.get(0);
if (this.member.distanceToSqr(l) > 25.0D) {
this.leader = l;
return true;
}
return false;
}
@Override
public void tick() {
if (this.leader != null) {
this.member.getNavigation().moveTo(this.leader, this.speed);
}
}
}
static class SwimAndDiveFishGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
public SwimAndDiveFishGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
}
@Override
public boolean canUse() {
return this.goose.isInWater() && this.goose.getRandom().nextInt(80) == 0;
}
@Override
public void start() {
this.goose.triggerAction(5, 35);
this.goose.setHunger(Math.min(100.0f, this.goose.getHunger() + 18.0f));
}
}
static class BegOwnerGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
private Player owner;
public BegOwnerGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (!this.goose.hasImprint() || this.goose.imprintedPlayerUUID == null) return false;
Player p = this.goose.level().getPlayerByUUID(this.goose.imprintedPlayerUUID);
if (p == null || p.distanceToSqr(this.goose) > 64.0D) return false;
if (this.goose.isFood(p.getMainHandItem()) || this.goose.isFood(p.getOffhandItem())) {
this.owner = p;
return true;
}
return false;
}
@Override
public void tick() {
if (this.owner != null) {
this.goose.getLookControl().setLookAt(this.owner, 30.0F, 30.0F);
if (this.goose.distanceToSqr(this.owner) > 2.2D) {
this.goose.getNavigation().moveTo(this.owner, this.speed);
} else {
this.goose.getNavigation().stop();
this.goose.triggerAction(9, 12);
}
}
}
}
}
