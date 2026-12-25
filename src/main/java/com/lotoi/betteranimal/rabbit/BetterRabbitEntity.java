package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.climate.ClimateManager;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.*;
import com.lotoi.betteranimal.rabbit.block.FeederBlock;
import com.lotoi.betteranimal.rabbit.block.HayBeddingBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitBlocks;
import com.lotoi.betteranimal.rabbit.block.RabbitHouseBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlockEntity;
import com.lotoi.betteranimal.rabbit.block.WatererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.UUID;

public class BetterRabbitEntity extends Animal implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final EntityDataAccessor<String> DATA_SPECIES = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_COLOR = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_TEMPERAMENT = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> DATA_GENDER = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> DATA_AGE_SECONDS = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_MAX_LIFESPAN_SECONDS = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Float> DATA_STRESS = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HUNGER = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_THIRST = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_BONDING = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_IDLE_ACTION = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_PREGNANT = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_PREGNANCY_SECONDS = SynchedEntityData.defineId(BetterRabbitEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID bondedPlayerUUID = null;
    @Nullable
    private UUID motherUUID = null;
    @Nullable
    private BlockPos activeNestPos = null;
    @Nullable
    private BlockPos chinnedPos = null;
    private String fatherColorId = CoatColor.GRAY.getId();
    private float maxPregnancyStress = 0.0f;
    private int breedCooldownSeconds = 0;

    private int secondTicker = 0;
    private int idleActionTimer = 0;
    private int frostSeconds = 0;

    private int standCooldown = 900;
    private int binkyCooldown = 1400;
    private int groomCooldown = 1800;
    private int chinCooldown = 1600;
    private int thumpCooldown = 0;
    private int freezeTicks = 0;
    private int loveModeTicks = 0;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.better_rabbit.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.better_rabbit.walk");
    private static final RawAnimation ANIM_SCRATCH_EAR = RawAnimation.begin().thenPlay("animation.better_rabbit.scratch_ear");
    private static final RawAnimation ANIM_WASH_FACE = RawAnimation.begin().thenPlay("animation.better_rabbit.wash_face");
    private static final RawAnimation ANIM_WAG_TAIL = RawAnimation.begin().thenPlay("animation.better_rabbit.wag_tail");
    private static final RawAnimation ANIM_REST_SIDE = RawAnimation.begin().thenPlayAndHold("animation.better_rabbit.rest_side");
    private static final RawAnimation ANIM_STAND_UP = RawAnimation.begin().thenPlay("animation.better_rabbit.stand_up");
    private static final RawAnimation ANIM_GRAZE = RawAnimation.begin().thenLoop("animation.better_rabbit.graze");
    private static final RawAnimation ANIM_BINKY = RawAnimation.begin().thenPlay("animation.better_rabbit.binky");
    private static final RawAnimation ANIM_THUMP = RawAnimation.begin().thenPlay("animation.better_rabbit.thump");
    private static final RawAnimation ANIM_FREEZE = RawAnimation.begin().thenPlayAndHold("animation.better_rabbit.freeze");

    public BetterRabbitEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        this.setMaxUpStep(1.0F);
        if (entityType == RabbitRegistry.GIANT_RABBIT.get()) {
            this.setSpecies(Species.GIANT);
        } else if (entityType == RabbitRegistry.HARE.get()) {
            this.setSpecies(Species.HARE);
        } else {
            this.setSpecies(Species.EUROPEAN);
        }
        this.standCooldown = 500 + this.random.nextInt(1200);
        this.binkyCooldown = 800 + this.random.nextInt(1600);
        this.groomCooldown = 1000 + this.random.nextInt(2000);
        this.chinCooldown = 900 + this.random.nextInt(1800);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPECIES, Species.EUROPEAN.getId());
        this.entityData.define(DATA_COLOR, CoatColor.GRAY.getId());
        this.entityData.define(DATA_TEMPERAMENT, Temperament.CURIOUS.getId());
        this.entityData.define(DATA_GENDER, Gender.FEMALE.getId());
        this.entityData.define(DATA_AGE_SECONDS, 0);
        this.entityData.define(DATA_MAX_LIFESPAN_SECONDS, 28800);
        this.entityData.define(DATA_STRESS, 0.0f);
        this.entityData.define(DATA_HUNGER, 100.0f);
        this.entityData.define(DATA_THIRST, 100.0f);
        this.entityData.define(DATA_BONDING, 0.0f);
        this.entityData.define(DATA_IDLE_ACTION, 0);
        this.entityData.define(DATA_PREGNANT, false);
        this.entityData.define(DATA_PREGNANCY_SECONDS, 0);
    }

    public void triggerAction(int actionId, int durationTicks) {
        this.entityData.set(DATA_IDLE_ACTION, actionId);
        this.idleActionTimer = durationTicks;
    }

    private boolean isDawnOrDusk() {
        long dayTime = this.level().getDayTime() % 24000L;
        return (dayTime >= 22500L || dayTime <= 1500L) || (dayTime >= 11500L && dayTime <= 13500L);
    }

    private boolean isSunnyWarmSpot() {
        return this.level().isDay() && !this.level().isRaining() && this.level().canSeeSky(this.blockPosition());
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));

        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.25D, 1.4D,
                entity -> Float.compare(this.getBonding(), 25.0f) == -1 && !entity.isShiftKeyDown() && this.freezeTicks == 0));

        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.35D, 1.5D,
                entity -> this.freezeTicks == 0));

        this.goalSelector.addGoal(4, new RabbitCareGoals.EatFromFeederGoal(this, 1.1D, 10));
        this.goalSelector.addGoal(5, new RabbitCareGoals.DrinkFromWatererGoal(this, 1.1D, 10));
        this.goalSelector.addGoal(6, new SeekShadeInHeatGoal(this, 1.1D));
this.goalSelector.addGoal(7, new HuddleInColdGoal(this, 1.05D));
this.goalSelector.addGoal(8, new RabbitCareGoals.HideInHouseGoal(this, 1.15D, 10));
this.goalSelector.addGoal(9, new GuardNestGoal(this, 1.05D));
this.goalSelector.addGoal(10, new FollowMotherGoal(this, 1.15D));
this.goalSelector.addGoal(11, new TemptGoal(this, 1.05D,
Ingredient.of(Items.CARROT, Items.GOLDEN_CARROT, Items.DANDELION, Items.WHEAT, Items.APPLE, RabbitRegistry.HEART_CARROT.get()), false));
this.goalSelector.addGoal(12, new CircleOwnerGoal(this, 1.25D));
this.goalSelector.addGoal(13, new CuriousSniffPlayerGoal(this, 0.95D));
this.goalSelector.addGoal(14, new ApproachBondedPlayerGoal(this, 1.05D));
this.goalSelector.addGoal(15, new MutualGroomGoal(this, 0.95D));
this.goalSelector.addGoal(16, new ChinMarkGoal(this, 0.95D));
this.goalSelector.addGoal(17, new WaterAvoidingRandomStrollGoal(this, 0.95D) {
@Override
public boolean canUse() {
if (BetterRabbitEntity.this.freezeTicks > 0) return false;
if (BetterRabbitEntity.this.entityData.get(DATA_IDLE_ACTION) == 4 && Float.compare(BetterRabbitEntity.this.getStress(), 25.0f) == -1) {
return false;
}
return super.canUse();
}
@Override
public void start() {
double speed = BetterRabbitEntity.this.isDawnOrDusk() ? 1.22D : 0.95D;
this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, speed);
}
});
this.goalSelector.addGoal(18, new LookAtPlayerGoal(this, Player.class, 8.0F));
this.goalSelector.addGoal(19, new RandomLookAroundGoal(this));
}
@Nullable
@Override
public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
@Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
long ticks = ClimateManager.getCurrentTicks(level.getLevel());
boolean isWinter = ClimateManager.getSeasonName(ticks).equals("Зима");
Species species = this.getSpecies();
this.setCoatColor(CoatColor.getRandomForSpecies(species, isWinter, this.random));
this.setTemperament(Temperament.getRandom(this.random));
this.setGender(Gender.getRandom(this.random));
int lifespan = 27000 + this.random.nextInt(9001);
this.setMaxLifespanSeconds(lifespan);
if (reason == MobSpawnType.SPAWN_EGG) {
this.setHunger(50.0f);
this.setThirst(50.0f);
this.setAgeSeconds(1800);
} else if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
this.setAgeSeconds(3600 + this.random.nextInt(3600));
} else {
this.setAgeSeconds(1800);
}
if (species == Species.GIANT && this.getAttribute(Attributes.MAX_HEALTH) != null) {
this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(12.0D);
this.setHealth(12.0F);
} else if (species == Species.HARE && this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32D);
}
return data;
}
@Override
public void tick() {
super.tick();
if (!this.level().isClientSide) {
if (this.isPassenger() && this.getVehicle() instanceof Player player && player.isShiftKeyDown() && this.tickCount % 10 == 0) {
this.stopRiding();
}
if (this.standCooldown > 0) this.standCooldown--;
if (this.binkyCooldown > 0) this.binkyCooldown--;
if (this.groomCooldown > 0) this.groomCooldown--;
if (this.chinCooldown > 0) this.chinCooldown--;
if (this.thumpCooldown > 0) this.thumpCooldown--;
if (this.loveModeTicks > 0) {
this.loveModeTicks--;
if (this.loveModeTicks % 12 == 0 && this.level() instanceof ServerLevel serverLevel) {
serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 1, 0.25, 0.2, 0.25, 0.02);
}
if (this.getGender() == Gender.FEMALE && !this.isPregnant() && this.loveModeTicks % 10 == 0) {
var mates = this.level().getEntitiesOfClass(BetterRabbitEntity.class,
this.getBoundingBox().inflate(6.0D),
other -> other != this
&& other.loveModeTicks > 0
&& other.getGender() == Gender.MALE
&& other.getSpecies() == this.getSpecies());
if (!mates.isEmpty()) {
BetterRabbitEntity male = mates.get(0);
if (this.distanceToSqr(male) > 2.2D) {
this.getNavigation().moveTo(male, 1.15D);
male.getNavigation().moveTo(this, 1.15D);
} else {
this.loveModeTicks = 0;
male.loveModeTicks = 0;
this.setPregnant(true);
this.setPregnancySeconds(1080);
this.maxPregnancyStress = this.getStress();
this.fatherColorId = male.getCoatColor().getId();
this.breedCooldownSeconds = 1200;
this.playSound(SoundEvents.RABBIT_AMBIENT, 1.0F, 1.25F);
if (this.level() instanceof ServerLevel serverLevel) {
serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 7, 0.35, 0.25, 0.35, 0.05);
}
}
}
}
}
if (this.freezeTicks > 0) {
this.freezeTicks--;
this.getNavigation().stop();
this.entityData.set(DATA_IDLE_ACTION, 9);
if (this.freezeTicks == 0) {
this.entityData.set(DATA_IDLE_ACTION, 0);
}
}
secondTicker++;
if (secondTicker >= 20) {
secondTicker = 0;
onRealSecondPassed();
}
boolean isMovingNow = !this.getNavigation().isDone() || Double.compare(this.getDeltaMovement().horizontalDistanceSqr(), 0.002D) == 1;
boolean wantsFoodOrWater = Float.compare(this.getHunger(), 80.0f) == -1 || Float.compare(this.getThirst(), 80.0f) == -1;
if (isMovingNow || Float.compare(this.getStress(), 25.0f) != -1 || this.isPassenger() || wantsFoodOrWater) {
if (this.entityData.get(DATA_IDLE_ACTION) == 4) {
this.entityData.set(DATA_IDLE_ACTION, 0);
this.idleActionTimer = 0;
}
}
if (idleActionTimer > 0) {
idleActionTimer--;
if (idleActionTimer == 0 && this.freezeTicks == 0) {
this.entityData.set(DATA_IDLE_ACTION, 0);
}
} else if (!isMovingNow && !this.isPassenger() && this.freezeTicks == 0) {
boolean zoomiesTime = isDawnOrDusk();
int binkyRoll = zoomiesTime ? 20 : 50;
int sleepRoll = isSunnyWarmSpot() ? 35 : 65;
if (this.standCooldown == 0 && this.random.nextInt(40) == 0) {
this.standCooldown = 900 + this.random.nextInt(1800);
this.triggerAction(5, 65);
} else if ((this.binkyCooldown == 0 || zoomiesTime) && Float.compare(this.getStress(), 20.0f) == -1 && Float.compare(this.getHunger(), 65.0f) == 1 && this.random.nextInt(binkyRoll) == 0) {
this.binkyCooldown = zoomiesTime ? 200 : (1200 + this.random.nextInt(2400));
this.triggerAction(7, 22);
Vec3 jumpVec = new Vec3((this.random.nextDouble() - 0.5) * 0.35, 0.36, (this.random.nextDouble() - 0.5) * 0.35);
this.setDeltaMovement(this.getDeltaMovement().add(jumpVec));
this.hurtMarked = true;
} else if (Float.compare(this.getStress(), 25.0f) == -1 && !wantsFoodOrWater && this.random.nextInt(sleepRoll) == 0) {
if (this.random.nextInt(4) != 0) {
this.triggerAction(4, 1800 + this.random.nextInt(1800));
} else {
int action = 1 + this.random.nextInt(3);
this.triggerAction(action, 55);
}
} else if (this.random.nextInt(160) == 0) {
BlockState stateAt = this.level().getBlockState(this.blockPosition());
BlockState below = this.level().getBlockState(this.blockPosition().below());
if (stateAt.getBlock() instanceof TallGrassBlock || stateAt.is(Blocks.DANDELION) || below.is(Blocks.GRASS_BLOCK)) {
this.triggerAction(6, 50);
if (stateAt.getBlock() instanceof TallGrassBlock || stateAt.is(Blocks.DANDELION)) {
if (this.random.nextInt(3) == 0) {
this.level().destroyBlock(this.blockPosition(), false);
this.setHunger(Math.min(100.0f, this.getHunger() + 8.0f));
}
}
} else {
int action = 1 + this.random.nextInt(3);
this.triggerAction(action, 55);
}
}
}
}
}
      private void onRealSecondPassed() {
        int newAge = this.getAgeSeconds() + 1;
        this.setAgeSeconds(newAge);

        if (newAge >= this.getMaxLifespanSeconds()) {
            this.dieFromOldAge();
            return;
        }

        if (this.breedCooldownSeconds > 0) {
            this.breedCooldownSeconds--;
        }

        float localTemp = ClimateManager.getTemperatureAt(this.level(), this.blockPosition());
        long ticks = ClimateManager.getCurrentTicks(this.level());
        String season = ClimateManager.getSeasonName(ticks);

        // Сезонный расход еды и воды: зимой больше еды, меньше воды; летом меньше еды, больше воды
        float hungerLoss = 0.04f;
        float thirstLoss = 0.05f;
        if (Float.compare(localTemp, 2.0f) == -1) {
            hungerLoss = 0.065f;
            thirstLoss = 0.025f;
        } else if (Float.compare(localTemp, 25.0f) == 1) {
            hungerLoss = 0.025f;
            thirstLoss = 0.09f;
        }

        this.setHunger(Math.max(0.0f, this.getHunger() - hungerLoss));
        this.setThirst(Math.max(0.0f, this.getThirst() - thirstLoss));

        // Пар изо рта в мороз (< 0C)
        if (Float.compare(localTemp, 0.0f) == -1 && this.tickCount % 60 == 0 && this.level() instanceof ServerLevel serverLevel) {
            var look = this.getLookAngle();
            serverLevel.sendParticles(ParticleTypes.CLOUD,
                    this.getX() + look.x * 0.25, this.getEyeY() - 0.05, this.getZ() + look.z * 0.25,
                    1, 0.02, 0.01, 0.02, 0.005);
        }

        // Урон от сильного мороза (< -5C): раз в 20 минут (1200 сек) теряет 0.5 HP (1.0F)
        float minComfortTemp = this.getSpecies() == Species.HARE ? -12.0f : -5.0f;
        if (Float.compare(localTemp, minComfortTemp) == -1) {
            this.frostSeconds++;
            if (this.frostSeconds >= 1200) {
                this.frostSeconds = 0;
                this.hurt(this.damageSources().freeze(), 1.0F);
            }
        } else {
            this.frostSeconds = 0;
        }

        // Сезонная линька диких зайцев (зимой белеют, весной сереют)
        if (this.getSpecies() == Species.HARE && this.random.nextInt(120) == 0) {
            if (season.equals("Зима") && this.getCoatColor() != CoatColor.WHITE) {
                this.setCoatColor(CoatColor.WHITE);
            } else if (!season.equals("Зима") && this.getCoatColor() == CoatColor.WHITE) {
                this.setCoatColor(this.random.nextBoolean() ? CoatColor.GRAY : CoatColor.BROWN);
            }
        }

        checkDangerAndThump();
        updateStressAndEnvironment(localTemp);
        handleBreedingAndPregnancy();

        Player nearestPlayer = this.level().getNearestPlayer(this, 6.0D);
        if (nearestPlayer != null && Float.compare(this.getStress(), 50.0f) == -1) {
            float mult = this.getTemperament().getBondingMultiplier();
            float gain = 0.025f * mult;
            if (this.isBaby()) {
                gain *= 2.5f;
            }
            this.setBonding(Math.min(100.0f, this.getBonding() + gain));
            if (Float.compare(this.getBonding(), 50.0f) != -1) {
                this.bondedPlayerUUID = nearestPlayer.getUUID();
            }
        }
    }

    private void checkDangerAndThump() {
        if (this.thumpCooldown > 0) return;

        var threats = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(9.0D),
                e -> e != this && (e instanceof Monster || (e instanceof Player p && !p.isShiftKeyDown() && Float.compare(this.getBonding(), 20.0f) == -1 && p.isSprinting())));

        if (!threats.isEmpty()) {
            this.thumpCooldown = 400;
            this.freezeTicks = 24;
            this.triggerAction(8, 18);
            this.playSound(SoundEvents.RABBIT_ATTACK, 1.0F, 0.7F);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, this.level().getBlockState(this.blockPosition().below())),
                        this.getX(), this.getY() + 0.1, this.getZ(), 6, 0.2, 0.05, 0.2, 0.05
                );
            }
            var allies = this.level().getEntitiesOfClass(BetterRabbitEntity.class, this.getBoundingBox().inflate(10.0D));
            for (BetterRabbitEntity ally : allies) {
                if (ally != this) {
                    ally.addStress(6.0f);
                    if (ally.entityData.get(DATA_IDLE_ACTION) == 4) {
                        ally.triggerAction(5, 45);
                    }
                }
            }
        }
    }

    private void handleBreedingAndPregnancy() {
        if (this.isPregnant()) {
            if (Float.compare(this.getStress(), this.maxPregnancyStress) == 1) {
                this.maxPregnancyStress = this.getStress();
            }
            int pregSec = this.getPregnancySeconds() + 1;
            this.setPregnancySeconds(pregSec);

            if (pregSec >= 1200) {
                giveBirth();
            }
            return;
        }

        if (this.getGender() == Gender.FEMALE
                && this.getAgeSeconds() >= 1800
                && this.breedCooldownSeconds == 0
                && Float.compare(this.getStress(), 38.0f) == -1
                && Float.compare(this.getHunger(), 60.0f) == 1
                && this.random.nextInt(30) == 0) {

            var mates = this.level().getEntitiesOfClass(BetterRabbitEntity.class,
                    this.getBoundingBox().inflate(4.0D),
                    other -> other != this
                            && other.getGender() == Gender.MALE
                            && other.getSpecies() == this.getSpecies()
                            && other.getAgeSeconds() >= 1800
                            && Float.compare(other.getStress(), 38.0f) == -1);

            if (!mates.isEmpty()) {
                BetterRabbitEntity male = mates.get(0);
                this.setPregnant(true);
                this.setPregnancySeconds(0);
                this.maxPregnancyStress = this.getStress();
                this.fatherColorId = male.getCoatColor().getId();
                this.breedCooldownSeconds = 3600;
                this.playSound(SoundEvents.RABBIT_AMBIENT, 1.0F, 1.2F);
            }
        }
    }

    private void giveBirth() {
        this.setPregnant(false);
        this.setPregnancySeconds(0);

        int kits;
        if (Float.compare(this.maxPregnancyStress, 50.0f) == 1) {
            kits = 1 + this.random.nextInt(3);
        } else {
            kits = 4 + this.random.nextInt(5);
        }

        BlockPos pos = this.blockPosition();
        if (!this.level().getBlockState(pos).isAir() && !(this.level().getBlockState(pos).getBlock() instanceof HayBeddingBlock)) {
            pos = pos.above();
        }

        if (this.level().getBlockState(pos).isAir() || this.level().getBlockState(pos).getBlock() instanceof HayBeddingBlock) {
            this.level().setBlock(pos, RabbitBlocks.RABBIT_NEST.get().defaultBlockState(), 3);
            if (this.level().getBlockEntity(pos) instanceof RabbitNestBlockEntity nestBE) {
                nestBE.setupLitter(this, kits, this.getSpecies(), CoatColor.byId(this.fatherColorId));
                this.activeNestPos = pos;
            }
        }
    }

    private boolean isCrampedFast() {
        BlockPos pos = this.blockPosition();
        int blocked = 0;
        if (!this.level().getBlockState(pos.north(2)).getCollisionShape(this.level(), pos.north(2)).isEmpty()) blocked++;
        if (!this.level().getBlockState(pos.south(2)).getCollisionShape(this.level(), pos.south(2)).isEmpty()) blocked++;
        if (!this.level().getBlockState(pos.east(2)).getCollisionShape(this.level(), pos.east(2)).isEmpty()) blocked++;
        if (!this.level().getBlockState(pos.west(2)).getCollisionShape(this.level(), pos.west(2)).isEmpty()) blocked++;
        return blocked >= 3;
    }

    private void updateStressAndEnvironment(float localTemp) {
        float stressDelta = -0.15f;

        if (isCrampedFast()) {
            stressDelta += 0.35f;
        }

        if (Float.compare(localTemp, -5.0f) == -1) {
            stressDelta += 0.25f;
        } else if (Float.compare(localTemp, 29.0f) == 1 && this.level().canSeeSky(this.blockPosition())) {
            stressDelta += 0.25f;
        }

        if (this.chinnedPos != null && this.blockPosition().distSqr(this.chinnedPos) <= 25.0D) {
            stressDelta -= 0.15f;
        }

        BlockState underState = this.level().getBlockState(this.blockPosition());
        if (underState.getBlock() instanceof HayBeddingBlock) {
            int dirt = underState.getValue(HayBeddingBlock.DIRTINESS);
            if (dirt == 0) {
                stressDelta -= 0.25f;
            } else if (dirt >= 2) {
                stressDelta += 0.3f * dirt;
            }
        } else if (underState.getBlock() instanceof RabbitHouseBlock) {
            stressDelta -= 0.45f;
        }

        if (this.level().isRaining() && this.level().canSeeSky(this.blockPosition())) {
            stressDelta += this.level().isThundering() ? 0.45f : 0.2f;
        }

        var nearby = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(7.0D),
                e -> e != this && !(e instanceof Player) && !(e instanceof BetterRabbitEntity));

        for (LivingEntity entity : nearby) {
            if (entity instanceof Monster || Float.compare(entity.getBbWidth(), 0.9F) == 1 || Float.compare(entity.getBbHeight(), 1.2F) == 1) {
                stressDelta += 0.5f;
                break;
            }
        }

        var neighbors = this.level().getEntitiesOfClass(BetterRabbitEntity.class,
                this.getBoundingBox().inflate(5.0D));

        if (neighbors.size() > 5) {
            stressDelta += 0.6f * (neighbors.size() - 5);
            if (this.random.nextInt(25) == 0) {
BetterRabbitEntity target = neighbors.get(this.random.nextInt(neighbors.size()));
if (target != this) {
this.playSound(SoundEvents.RABBIT_ATTACK, 0.6F, 1.1F);
target.addStress(8.0f);
this.addStress(5.0f);
}
}
}
if (Float.compare(this.getHunger(), 20.0f) == -1 || Float.compare(this.getThirst(), 20.0f) == -1) {
stressDelta += 0.3f;
}
this.setStress(Math.max(0.0f, Math.min(100.0f, this.getStress() + stressDelta)));
}
@Override
public boolean hurt(DamageSource source, float amount) {
boolean result = super.hurt(source, amount);
if (result && !this.level().isClientSide) {
this.freezeTicks = 0;
if (source.is(DamageTypeTags.IS_EXPLOSION)) {
this.addStress(55.0f);
} else {
this.addStress(35.0f);
}
}
return result;
}
private void dieFromOldAge() {
if (!this.level().isClientSide) {
BlockPos pos = this.blockPosition();
if (this.level().getBlockState(pos).isAir()) {
this.level().setBlock(pos, RabbitBlocks.DEAD_RABBIT.get().defaultBlockState(), 3);
}
}
this.discard();
}
@Override
public InteractionResult mobInteract(Player player, InteractionHand hand) {
ItemStack stack = player.getItemInHand(hand);
if (stack.isEmpty() && player.isShiftKeyDown()) {
if (!this.level().isClientSide) {
if (this.isPassenger()) {
this.stopRiding();
} else if (player.getPassengers().isEmpty()) {
this.startRiding(player, true);
this.playSound(SoundEvents.RABBIT_AMBIENT, 0.8F, 1.2F);
}
}
return InteractionResult.sidedSuccess(this.level().isClientSide);
}
if (stack.is(RabbitRegistry.HEART_CARROT.get())) {
if (!this.level().isClientSide) {
if (this.isBaby()) {
this.setAgeSeconds(1800);
}
if (this.loveModeTicks == 0) {
if (!player.getAbilities().instabuild) {
stack.shrink(1);
}
this.setPregnant(false);
this.loveModeTicks = 600;
this.setHunger(Math.min(100.0f, this.getHunger() + 20.0f));
this.playSound(SoundEvents.GENERIC_EAT, 0.85F, 1.15F);
if (this.level() instanceof ServerLevel serverLevel) {
serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 5, 0.3, 0.2, 0.3, 0.03);
}
}
}
return InteractionResult.sidedSuccess(this.level().isClientSide);
}
if (isFood(stack)) {
if (!this.level().isClientSide) {
if (!player.getAbilities().instabuild) {
stack.shrink(1);
}
this.setHunger(Math.min(100.0f, this.getHunger() + 25.0f));
float bonus = 2.0f * this.getTemperament().getBondingMultiplier();
this.setBonding(Math.min(100.0f, this.getBonding() + bonus));
this.bondedPlayerUUID = player.getUUID();
this.playSound(SoundEvents.GENERIC_EAT, 0.8F, 1.1F);
}
return InteractionResult.sidedSuccess(this.level().isClientSide);
}
return super.mobInteract(player, hand);
}
@Override
public boolean isFood(ItemStack stack) {
return stack.is(Items.CARROT) || stack.is(Items.GOLDEN_CARROT) || stack.is(Items.DANDELION) || stack.is(Items.WHEAT);
}
@Override
protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
super.dropCustomDeathLoot(source, looting, recentlyHit);
int meatCount = this.getSpecies().getMeatDropCount();
this.spawnAtLocation(new ItemStack(this.isOnFire() ? Items.COOKED_RABBIT : Items.RABBIT, meatCount));
if (Float.compare(this.random.nextFloat(), 0.5f) == -1) {
this.spawnAtLocation(new ItemStack(Items.RABBIT_HIDE, 1));
}
}
@Nullable
@Override
public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
return null;
}
@Override
public boolean isBaby() {
return this.getAgeSeconds() < 1800;
}
public String getGrowthStageName() {
int age = this.getAgeSeconds();
if (age < 1800) return "Крольчонок";
if (age < 5400) return "Молодой";
if (age < 21600) return "Взрослый";
return "Пожилой";
}
public Species getSpecies() { return Species.byId(this.entityData.get(DATA_SPECIES)); }
public void setSpecies(Species species) { this.entityData.set(DATA_SPECIES, species.getId()); }
public CoatColor getCoatColor() { return CoatColor.byId(this.entityData.get(DATA_COLOR)); }
public void setCoatColor(CoatColor color) { this.entityData.set(DATA_COLOR, color.getId()); }
public Temperament getTemperament() { return Temperament.byId(this.entityData.get(DATA_TEMPERAMENT)); }
public void setTemperament(Temperament temperament) { this.entityData.set(DATA_TEMPERAMENT, temperament.getId()); }
public Gender getGender() { return Gender.byId(this.entityData.get(DATA_GENDER)); }
public void setGender(Gender gender) { this.entityData.set(DATA_GENDER, gender.getId()); }
public int getAgeSeconds() { return this.entityData.get(DATA_AGE_SECONDS); }
public void setAgeSeconds(int seconds) { this.entityData.set(DATA_AGE_SECONDS, seconds); }
public int getMaxLifespanSeconds() { return this.entityData.get(DATA_MAX_LIFESPAN_SECONDS); }
public void setMaxLifespanSeconds(int seconds) { this.entityData.set(DATA_MAX_LIFESPAN_SECONDS, seconds); }
public float getStress() { return this.entityData.get(DATA_STRESS); }
public void setStress(float stress) { this.entityData.set(DATA_STRESS, Math.max(0.0f, Math.min(100.0f, stress))); }
public void addStress(float delta) { this.setStress(this.getStress() + delta); }
public float getHunger() { return this.entityData.get(DATA_HUNGER); }
public void setHunger(float hunger) { this.entityData.set(DATA_HUNGER, hunger); }
public float getThirst() { return this.entityData.get(DATA_THIRST); }
public void setThirst(float thirst) { this.entityData.set(DATA_THIRST, thirst); }
public float getBonding() { return this.entityData.get(DATA_BONDING); }
public void setBonding(float bonding) { this.entityData.set(DATA_BONDING, bonding); }
public boolean isPregnant() { return this.entityData.get(DATA_PREGNANT); }
public void setPregnant(boolean pregnant) { this.entityData.set(DATA_PREGNANT, pregnant); }
public int getPregnancySeconds() { return this.entityData.get(DATA_PREGNANCY_SECONDS); }
public void setPregnancySeconds(int seconds) { this.entityData.set(DATA_PREGNANCY_SECONDS, seconds); }
public void setMotherUUID(@Nullable UUID uuid) { this.motherUUID = uuid; }
@Override
public void addAdditionalSaveData(CompoundTag tag) {
super.addAdditionalSaveData(tag);
tag.putString("Species", this.getSpecies().getId());
tag.putString("CoatColor", this.getCoatColor().getId());
tag.putString("Temperament", this.getTemperament().getId());
tag.putString("Gender", this.getGender().getId());
tag.putInt("AgeSeconds", this.getAgeSeconds());
tag.putInt("MaxLifespanSeconds", this.getMaxLifespanSeconds());
tag.putFloat("Stress", this.getStress());
tag.putFloat("Hunger", this.getHunger());
tag.putFloat("Thirst", this.getThirst());
tag.putFloat("Bonding", this.getBonding());
tag.putBoolean("Pregnant", this.isPregnant());
tag.putInt("PregnancySeconds", this.getPregnancySeconds());
tag.putFloat("MaxPregnancyStress", this.maxPregnancyStress);
tag.putInt("BreedCooldown", this.breedCooldownSeconds);
tag.putString("FatherColor", this.fatherColorId);
tag.putInt("FrostSeconds", this.frostSeconds);
if (this.bondedPlayerUUID != null) tag.putUUID("BondedPlayer", this.bondedPlayerUUID);
if (this.motherUUID != null) tag.putUUID("MotherUUID", this.motherUUID);
if (this.activeNestPos != null) tag.putLong("ActiveNestPos", this.activeNestPos.asLong());
if (this.chinnedPos != null) tag.putLong("ChinnedPos", this.chinnedPos.asLong());
}
@Override
public void readAdditionalSaveData(CompoundTag tag) {
super.readAdditionalSaveData(tag);
if (tag.contains("Species")) this.setSpecies(Species.byId(tag.getString("Species")));
if (tag.contains("CoatColor")) this.setCoatColor(CoatColor.byId(tag.getString("CoatColor")));
if (tag.contains("Temperament")) this.setTemperament(Temperament.byId(tag.getString("Temperament")));
if (tag.contains("Gender")) this.setGender(Gender.byId(tag.getString("Gender")));
if (tag.contains("AgeSeconds")) this.setAgeSeconds(tag.getInt("AgeSeconds"));
if (tag.contains("MaxLifespanSeconds")) this.setMaxLifespanSeconds(tag.getInt("MaxLifespanSeconds"));
if (tag.contains("Stress")) this.setStress(tag.getFloat("Stress"));
if (tag.contains("Hunger")) this.setHunger(tag.getFloat("Hunger"));
if (tag.contains("Thirst")) this.setThirst(tag.getFloat("Thirst"));
if (tag.contains("Bonding")) this.setBonding(tag.getFloat("Bonding"));
if (tag.contains("Pregnant")) this.setPregnant(tag.getBoolean("Pregnant"));
if (tag.contains("PregnancySeconds")) this.setPregnancySeconds(tag.getInt("PregnancySeconds"));
if (tag.contains("MaxPregnancyStress")) this.maxPregnancyStress = tag.getFloat("MaxPregnancyStress");
if (tag.contains("BreedCooldown")) this.breedCooldownSeconds = tag.getInt("BreedCooldown");
if (tag.contains("FatherColor")) this.fatherColorId = tag.getString("FatherColor");
if (tag.contains("FrostSeconds")) this.frostSeconds = tag.getInt("FrostSeconds");
if (tag.hasUUID("BondedPlayer")) this.bondedPlayerUUID = tag.getUUID("BondedPlayer");
if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
if (tag.contains("ActiveNestPos")) this.activeNestPos = BlockPos.of(tag.getLong("ActiveNestPos"));
if (tag.contains("ChinnedPos")) this.chinnedPos = BlockPos.of(tag.getLong("ChinnedPos"));
}
@Nullable
@Override
protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }
@Nullable
@Override
protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }
@Nullable
@Override
protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }
@Override
public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
controllers.add(new AnimationController<>(this, "controller", 3, state -> {
int action = this.entityData.get(DATA_IDLE_ACTION);
if (action == 7) return state.setAndContinue(ANIM_BINKY);
if (action == 8) return state.setAndContinue(ANIM_THUMP);
if (action == 9) return state.setAndContinue(ANIM_FREEZE);
if (state.isMoving()) {
return state.setAndContinue(ANIM_WALK);
}
if (action == 1) return state.setAndContinue(ANIM_SCRATCH_EAR);
if (action == 2) return state.setAndContinue(ANIM_WASH_FACE);
if (action == 3) return state.setAndContinue(ANIM_WAG_TAIL);
if (action == 4) return state.setAndContinue(ANIM_REST_SIDE);
if (action == 5) return state.setAndContinue(ANIM_STAND_UP);
if (action == 6) return state.setAndContinue(ANIM_GRAZE);
return state.setAndContinue(ANIM_IDLE);
}));
}
@Override
public AnimatableInstanceCache getAnimatableInstanceCache() {
return this.cache;
}
static class SeekShadeInHeatGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private BlockPos shadePos;
public SeekShadeInHeatGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
float temp = ClimateManager.getTemperatureAt(this.rabbit.level(), this.rabbit.blockPosition());
if (Float.compare(temp, 25.0f) == -1 || !this.rabbit.level().canSeeSky(this.rabbit.blockPosition())) return false;
if (this.rabbit.getRandom().nextInt(30) != 0) return false;
BlockPos origin = this.rabbit.blockPosition();
for (int i = 0; i < 15; i++) {
BlockPos candidate = origin.offset(this.rabbit.getRandom().nextInt(13) - 6, this.rabbit.getRandom().nextInt(3) - 1, this.rabbit.getRandom().nextInt(13) - 6);
if (this.rabbit.level().getBlockState(candidate).isAir() && !this.rabbit.level().canSeeSky(candidate)) {
this.shadePos = candidate;
return true;
}
}
return false;
}
@Override
public void start() {
if (this.shadePos != null) {
this.rabbit.getNavigation().moveTo(this.shadePos.getX() + 0.5, this.shadePos.getY(), this.shadePos.getZ() + 0.5, this.speedModifier);
}
}
}
static class HuddleInColdGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private BetterRabbitEntity companion;
public HuddleInColdGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
float temp = ClimateManager.getTemperatureAt(this.rabbit.level(), this.rabbit.blockPosition());
if (Float.compare(temp, -2.0f) != -1) return false;
if (this.rabbit.getRandom().nextInt(45) != 0) return false;
var list = this.rabbit.level().getEntitiesOfClass(BetterRabbitEntity.class,
this.rabbit.getBoundingBox().inflate(8.0D),
other -> other != this.rabbit && other.isAlive() && Double.compare(other.distanceToSqr(this.rabbit), 3.0D) == 1);
if (list.isEmpty()) return false;
this.companion = list.get(this.rabbit.getRandom().nextInt(list.size()));
return true;
}
@Override
public void start() {
if (this.companion != null) {
this.rabbit.getNavigation().moveTo(this.companion, this.speedModifier);
}
}
}
static class CircleOwnerGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private Player owner;
private int circleTicks;
private double angle;
public CircleOwnerGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (Float.compare(this.rabbit.getBonding(), 60.0f) == -1 || Float.compare(this.rabbit.getStress(), 25.0f) == 1) return false;
if (this.rabbit.bondedPlayerUUID == null) return false;
Player p = this.rabbit.level().getPlayerByUUID(this.rabbit.bondedPlayerUUID);
if (p == null || Double.compare(p.distanceToSqr(this.rabbit), 36.0D) == 1) return false;
if (this.rabbit.getRandom().nextInt(320) != 0) return false;
this.owner = p;
return true;
}
@Override
public void start() {
this.circleTicks = 0;
this.angle = this.rabbit.getRandom().nextDouble() * Math.PI * 2.0;
this.rabbit.playSound(SoundEvents.RABBIT_AMBIENT, 0.8F, 1.35F);
}
@Override
public boolean canContinueToUse() {
return this.owner != null && this.owner.isAlive() && this.circleTicks < 70 && Double.compare(this.rabbit.distanceToSqr(this.owner), 49.0D) == -1;
}
@Override
public void tick() {
this.circleTicks++;
this.angle += 0.25;
double tx = this.owner.getX() + Math.cos(this.angle) * 1.4;
double tz = this.owner.getZ() + Math.sin(this.angle) * 1.4;
this.rabbit.getLookControl().setLookAt(this.owner, 30.0F, 30.0F);
this.rabbit.getNavigation().moveTo(tx, this.owner.getY(), tz, this.speedModifier);
}
}
static class CuriousSniffPlayerGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private Player targetPlayer;
private int sniffTicks;
public CuriousSniffPlayerGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.rabbit.getTemperament() != Temperament.CURIOUS || Float.compare(this.rabbit.getStress(), 30.0f) == 1) return false;
if (this.rabbit.getRandom().nextInt(240) != 0) return false;
Player p = this.rabbit.level().getNearestPlayer(this.rabbit, 7.0D);
if (p == null || p.isSprinting() || Double.compare(p.distanceToSqr(this.rabbit), 4.0D) == -1) return false;
this.targetPlayer = p;
return true;
}
@Override
public void start() {
this.sniffTicks = 0;
this.rabbit.getNavigation().moveTo(this.targetPlayer, this.speedModifier);
}
@Override
public boolean canContinueToUse() {
return this.targetPlayer != null && this.targetPlayer.isAlive() && this.sniffTicks < 50 && !this.targetPlayer.isSprinting();
}
@Override
public void tick() {
this.rabbit.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
if (Double.compare(this.rabbit.distanceToSqr(this.targetPlayer), 3.0D) == -1) {
this.rabbit.getNavigation().stop();
this.sniffTicks++;
this.rabbit.triggerAction(5, 15);
}
}
}
static class MutualGroomGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private BetterRabbitEntity partner;
private int groomTicks;
public MutualGroomGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.rabbit.groomCooldown > 0 || Float.compare(this.rabbit.getStress(), 30.0f) == 1) return false;
if (this.rabbit.getRandom().nextInt(80) != 0) return false;
var list = this.rabbit.level().getEntitiesOfClass(BetterRabbitEntity.class,
this.rabbit.getBoundingBox().inflate(6.0D),
other -> other != this.rabbit && other.isAlive() && Float.compare(other.getStress(), 35.0f) == -1);
if (list.isEmpty()) return false;
this.partner = list.get(this.rabbit.getRandom().nextInt(list.size()));
return true;
}
@Override
public void start() {
this.groomTicks = 0;
this.rabbit.groomCooldown = 1400 + this.rabbit.getRandom().nextInt(2000);
}
@Override
public boolean canContinueToUse() {
return this.partner != null && this.partner.isAlive() && this.groomTicks < 70 && this.rabbit.distanceToSqr(this.partner) < 36.0D;
}
@Override
public void tick() {
this.rabbit.getLookControl().setLookAt(this.partner, 30.0F, 30.0F);
if (this.rabbit.distanceToSqr(this.partner) > 2.2D) {
this.rabbit.getNavigation().moveTo(this.partner, this.speedModifier);
} else {
this.rabbit.getNavigation().stop();
this.groomTicks++;
this.rabbit.triggerAction(6, 10);
if (this.groomTicks % 20 == 0) {
this.rabbit.setStress(Math.max(0.0f, this.rabbit.getStress() - 1.5f));
this.partner.setStress(Math.max(0.0f, this.partner.getStress() - 1.5f));
}
}
}
}
static class ChinMarkGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private BlockPos targetBlock;
private int markTicks;
public ChinMarkGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.rabbit.chinCooldown > 0 || Float.compare(this.rabbit.getStress(), 35.0f) == 1) return false;
if (this.rabbit.getRandom().nextInt(80) != 0) return false;
BlockPos origin = this.rabbit.blockPosition();
for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-5, -1, -5), origin.offset(5, 1, 5))) {
BlockState state = this.rabbit.level().getBlockState(pos);
if (state.getBlock() instanceof RabbitHouseBlock || state.getBlock() instanceof FeederBlock || state.getBlock() instanceof WatererBlock) {
this.targetBlock = pos.immutable();
return true;
}
}
return false;
}
@Override
public void start() {
this.markTicks = 0;
this.rabbit.chinCooldown = 1200 + this.rabbit.getRandom().nextInt(1800);
}
@Override
public boolean canContinueToUse() {
return this.targetBlock != null && this.markTicks < 35;
}
@Override
public void tick() {
this.rabbit.getLookControl().setLookAt(this.targetBlock.getX() + 0.5, this.targetBlock.getY() + 0.3, this.targetBlock.getZ() + 0.5);
if (this.rabbit.blockPosition().distSqr(this.targetBlock) > 2.5D) {
this.rabbit.getNavigation().moveTo(this.targetBlock.getX() + 0.5, this.targetBlock.getY(), this.targetBlock.getZ() + 0.5, this.speedModifier);
} else {
this.rabbit.getNavigation().stop();
this.markTicks++;
this.rabbit.triggerAction(6, 10);
if (this.markTicks == 30) {
this.rabbit.chinnedPos = this.targetBlock;
this.rabbit.setStress(Math.max(0.0f, this.rabbit.getStress() - 3.0f));
}
}
}
}
static class ApproachBondedPlayerGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
private Player targetPlayer;
public ApproachBondedPlayerGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (Float.compare(this.rabbit.getBonding(), 100.0f) == -1 || Float.compare(this.rabbit.getStress(), 40.0f) == 1) return false;
if (this.rabbit.bondedPlayerUUID == null) return false;
Player player = this.rabbit.level().getPlayerByUUID(this.rabbit.bondedPlayerUUID);
if (player == null || Double.compare(player.distanceToSqr(this.rabbit), 144.0D) == 1 || Double.compare(player.distanceToSqr(this.rabbit), 4.0D) == -1) {
return false;
}
this.targetPlayer = player;
return this.rabbit.getRandom().nextInt(60) == 0;
}
@Override
public void start() {
this.rabbit.getNavigation().moveTo(this.targetPlayer, this.speedModifier);
}
@Override
public boolean canContinueToUse() {
return this.targetPlayer != null && this.targetPlayer.isAlive()
&& Double.compare(this.rabbit.distanceToSqr(this.targetPlayer), 3.0D) == 1
&& !this.rabbit.getNavigation().isDone();
}
}
static class GuardNestGoal extends Goal {
private final BetterRabbitEntity rabbit;
private final double speedModifier;
public GuardNestGoal(BetterRabbitEntity rabbit, double speedModifier) {
this.rabbit = rabbit;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.rabbit.activeNestPos == null || Float.compare(this.rabbit.getStress(), 45.0f) == 1) return false;
if (!(this.rabbit.level().getBlockState(this.rabbit.activeNestPos).getBlock() instanceof RabbitNestBlock)) {
this.rabbit.activeNestPos = null;
return false;
}
return this.rabbit.blockPosition().distSqr(this.rabbit.activeNestPos) > 4.0D;
}
@Override
public void start() {
if (this.rabbit.activeNestPos != null) {
this.rabbit.getNavigation().moveTo(
this.rabbit.activeNestPos.getX() + 0.5D,
this.rabbit.activeNestPos.getY(),
this.rabbit.activeNestPos.getZ() + 0.5D,
this.speedModifier
);
}
}
}
static class FollowMotherGoal extends Goal {
private final BetterRabbitEntity baby;
private final double speedModifier;
private BetterRabbitEntity mother;
public FollowMotherGoal(BetterRabbitEntity baby, double speedModifier) {
this.baby = baby;
this.speedModifier = speedModifier;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (!this.baby.isBaby() || this.baby.motherUUID == null) return false;
if (this.baby.level() instanceof ServerLevel serverLevel) {
Entity entity = serverLevel.getEntity(this.baby.motherUUID);
if (entity instanceof BetterRabbitEntity mom && mom.isAlive()) {
double distSq = this.baby.distanceToSqr(mom);
if (Double.compare(distSq, 6.0D) == 1 && Double.compare(distSq, 256.0D) == -1) {
this.mother = mom;
return true;
}
}
}
return false;
}
@Override
public void start() {
this.baby.getNavigation().moveTo(this.mother, this.speedModifier);
}
@Override
public boolean canContinueToUse() {
return this.mother != null && this.mother.isAlive()
&& Double.compare(this.baby.distanceToSqr(this.mother), 4.0D) == 1
&& !this.baby.getNavigation().isDone();
}
}
}
