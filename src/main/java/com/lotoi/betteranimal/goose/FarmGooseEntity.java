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
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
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
    private static final EntityDataAccessor<Boolean> DATA_FLOCK_MOVING = SynchedEntityData.defineId(FarmGooseEntity.class, EntityDataSerializers.BOOLEAN);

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
    private int lastMorningStretchDay = -1;
    private int eggLayCooldownTicks = 0;
    private int foodEggCooldownTicks = 0;
    private int loveModeTicks = 0;
    private int rageTicks = 0;
    private int threatTicks = 0;
    private float hiddenAggression = 15.0f;
    private int actionTimer = 0;
    private int stretchCooldown = 600;
    private boolean wasInWater = false;
    private boolean pondValid = true;
    private int alarmCooldown = 0;
       private int patrolStep = 0;
    private int doorCooldown = 0;


    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.farm_goose.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.farm_goose.walk");
    private static final RawAnimation ANIM_SWIM = RawAnimation.begin().thenLoop("animation.farm_goose.swim");
    private static final RawAnimation ANIM_STRETCH = RawAnimation.begin().thenPlay("animation.farm_goose.stretch_wings");
    private static final RawAnimation ANIM_THREAT = RawAnimation.begin().thenLoop("animation.farm_goose.threat_stance");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenLoop("animation.farm_goose.attack_hiss");
    private static final RawAnimation ANIM_VICTORY = RawAnimation.begin().thenPlay("animation.farm_goose.victory_call");
    private static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenPlay("animation.farm_goose.dive_fish");
    private static final RawAnimation ANIM_PREEN = RawAnimation.begin().thenPlay("animation.farm_goose.preen");
    private static final RawAnimation ANIM_SLEEP = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.sleep_one_leg");
    private static final RawAnimation ANIM_SIT_NEST = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.sit_nest");
    private static final RawAnimation ANIM_SLEEP_TUCKED = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.sleep_tucked");
    private static final RawAnimation ANIM_EAT = RawAnimation.begin().thenLoop("animation.farm_goose.eat_drink");
    private static final RawAnimation ANIM_SHAKE_DRY = RawAnimation.begin().thenPlay("animation.farm_goose.shake_dry");
    private static final RawAnimation ANIM_SWIM_SPLASH = RawAnimation.begin().thenPlay("animation.farm_goose.swim_splash");
    private static final RawAnimation ANIM_LOOK_CURIOUS = RawAnimation.begin().thenPlay("animation.farm_goose.look_curious");
    private static final RawAnimation ANIM_REST_LEG = RawAnimation.begin().thenPlayAndHold("animation.farm_goose.rest_one_leg");
    private static final RawAnimation ANIM_HAPPY_FLAP = RawAnimation.begin().thenPlay("animation.farm_goose.happy_flap");

    public FarmGooseEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setMaxUpStep(1.0F);
        this.stretchCooldown = 400 + this.random.nextInt(900);
        this.foodEggCooldownTicks = 6000 + this.random.nextInt(12000);
        if (this.getNavigation() instanceof GroundPathNavigation groundNav) {
            groundNav.setCanPassDoors(true);
            groundNav.setCanOpenDoors(true);
        }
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
this.entityData.define(DATA_FLOCK_MOVING, false);
}
public void triggerAction(int actionId, int ticks) {
this.entityData.set(DATA_ACTION, actionId);
this.actionTimer = ticks;
}
public void spawnFeatherBurst(ServerLevel level, int count) {
ItemStack feather = new ItemStack(this.getGooseColor() == GooseColor.WHITE ? GooseRegistry.GOOSE_DOWN.get() : Items.FEATHER);
level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, feather),
this.getX(), this.getY() + 0.45D, this.getZ(), count, 0.35D, 0.25D, 0.35D, 0.08D);
}
// Умный маршрут через открытую дверь/калитку сарая (чтобы гуси не лезли на крышу)
    public void navigateSmartTo(BlockPos finalTarget, double speed) {
        if (this.level().isClientSide) return;
        if (this.doorCooldown > 0) {
            this.doorCooldown--;
            this.getNavigation().moveTo(finalTarget.getX() + 0.5, finalTarget.getY(), finalTarget.getZ() + 0.5, speed);
            return;
        }
        boolean curInside = !this.level().canSeeSky(this.blockPosition().above());
        boolean targetInside = !this.level().canSeeSky(finalTarget.above());

        if (curInside != targetInside && this.blockPosition().distSqr(finalTarget) > 9.0D) {
            BlockPos doorPos = findDoorwayBetween(this.blockPosition(), finalTarget, 12);
            if (doorPos != null) {
                if (this.blockPosition().distSqr(doorPos) > 2.5D) {
                    this.getNavigation().moveTo(doorPos.getX() + 0.5, doorPos.getY(), doorPos.getZ() + 0.5, speed);
                    return;
                } else {
                    this.doorCooldown = 50;
                }
            }
        }
        this.getNavigation().moveTo(finalTarget.getX() + 0.5, finalTarget.getY(), finalTarget.getZ() + 0.5, speed);
    }
@Nullable
private BlockPos findDoorwayBetween(BlockPos a, BlockPos b, int radius) {
BlockPos mid = new BlockPos((a.getX() + b.getX()) / 2, a.getY(), (a.getZ() + b.getZ()) / 2);
BlockPos best = null;
double bestDist = Double.MAX_VALUE;
for (BlockPos p : BlockPos.betweenClosed(mid.offset(-radius, -2, -radius), mid.offset(radius, 2, radius))) {
BlockState bs = this.level().getBlockState(p);
boolean isDoorOrGate = bs.getBlock() instanceof DoorBlock || bs.getBlock() instanceof FenceGateBlock || bs.is(BlockTags.DOORS);
if (isDoorOrGate) {
double d = a.distSqr(p) + b.distSqr(p);
if (Double.compare(d, bestDist) == -1) {
bestDist = d;
best = p.immutable();
}
}
}
if (best != null) return best;
// Если двери-блока нет, ищем порог-переход между крышей и небом
for (BlockPos p : BlockPos.betweenClosed(mid.offset(-radius, -1, -radius), mid.offset(radius, 1, radius))) {
if (this.level().isEmptyBlock(p) && this.level().isEmptyBlock(p.above()) && !this.level().isEmptyBlock(p.below())) {
boolean pSky = this.level().canSeeSky(p.above());
for (Direction dir : Direction.Plane.HORIZONTAL) {
BlockPos adj = p.relative(dir);
if (this.level().isEmptyBlock(adj) && this.level().canSeeSky(adj.above()) != pSky) {
double d = a.distSqr(p) + b.distSqr(p);
if (Double.compare(d, bestDist) == -1) {
bestDist = d;
best = p.immutable();
}
}
}
}
}
return best;
}
@Override
protected void registerGoals() {
this.goalSelector.addGoal(0, new FloatGoal(this));
this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.3D, 1.45D,
e -> this.getStage().getId() <= 3));
this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.25D, 1.4D,
e -> this.getStage().getId() <= 3 && !isImprintedTo(e) && !e.isShiftKeyDown()));
this.goalSelector.addGoal(3, new GooseHitAndRunAttackGoal(this, 1.35D));
this.goalSelector.addGoal(4, new ProtectGoslingsWallGoal(this, 1.25D));
this.goalSelector.addGoal(5, new NightRoostInNestGoal(this, 1.15D));
this.goalSelector.addGoal(6, new GooseEatAndDrinkGoal(this, 1.15D));
this.goalSelector.addGoal(7, new SitAndTendNestGoal(this, 1.1D));
this.goalSelector.addGoal(8, new GoOutsideDaytimeGoal(this, 1.15D));
this.goalSelector.addGoal(8, new GanderGuardNestGoal(this, 1.15D));
this.goalSelector.addGoal(9, new MotherCareGoslingsGoal(this, 1.1D));
this.goalSelector.addGoal(10, new GatherSticksAndWeaveGoal(this, 1.1D));
this.goalSelector.addGoal(11, new LeaderFlockAndPatrolGoal(this, 1.12D));
this.goalSelector.addGoal(12, new FollowLeaderCrowdGoal(this, 1.14D));
this.goalSelector.addGoal(13, new SeekAndSwimPondGoal(this, 1.12D));
this.goalSelector.addGoal(14, new CautiousHandPeckGoal(this, 1.05D));
this.goalSelector.addGoal(15, new CuriousInspectGoal(this, 1.0D));
this.goalSelector.addGoal(16, new SocialGroomingGoal(this));
this.goalSelector.addGoal(17, new TemptGoal(this, 1.02D,
Ingredient.of(Items.WHEAT_SEEDS, Items.WHEAT, CropRegistry.CORN_KERNELS.get(), CropRegistry.CORN_COB.get(), BreedingRegistry.HEART_GRAIN.get()), false));
this.goalSelector.addGoal(18, new RandomStrollGoal(this, 0.92D));
this.goalSelector.addGoal(19, new LookAtPlayerGoal(this, Player.class, 8.0F));
this.goalSelector.addGoal(20, new RandomLookAroundGoal(this));
}
@Nullable
@Override
public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
@Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
this.setGooseColor(this.random.nextBoolean() ? GooseColor.WHITE : GooseColor.GRAY);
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
this.setGooseColor(this.random.nextBoolean() ? GooseColor.WHITE : GooseColor.GRAY);
this.setGooseGender(GooseGender.getRandom(this.random));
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
if (this.foodEggCooldownTicks > 0) this.foodEggCooldownTicks--;
if (this.stretchCooldown > 0) this.stretchCooldown--;
if (this.alarmCooldown > 0) this.alarmCooldown--;
if (this.loveModeTicks > 0) {
this.loveModeTicks--;
if (this.loveModeTicks % 15 == 0) {
serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.75, this.getZ(), 1, 0.25, 0.2, 0.25, 0.02);
}
}
if (this.getStage() == GooseStage.NEWBORN && this.imprintedPlayerUUID == null && this.tickCount % 10 == 0) {
Player firstSeen = serverLevel.getNearestPlayer(this, 6.0D);
if (firstSeen != null) {
this.imprintedPlayerUUID = firstSeen.getUUID();
this.entityData.set(DATA_HAS_IMPRINT, true);
this.entityData.set(DATA_OWNER_NAME, firstSeen.getName().getString());
serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.5, this.getZ(), 4, 0.2, 0.2, 0.2, 0.02);
}
}
// Утренний подъём в 06:00: выход из сарая через дверь и разминка крыльев на дворе
int hour = ClimateManager.getHour(worldTicks);
if (hour == 6 && this.lastMorningStretchDay != currentDay && this.tickCount % 20 == 0) {
this.lastMorningStretchDay = currentDay;
this.entityData.set(DATA_ACTION, 0);
BlockPos yardPos = findOutdoorYardSpot(serverLevel, 10);
if (yardPos != null) {
this.navigateSmartTo(yardPos, 1.15D);
}
this.triggerAction(2, 45);
this.playSound(GooseRegistry.GOOSE_HONK.get(), 0.9F, 1.0F);
this.playSound(GooseRegistry.GOOSE_WING_FLAP.get(), 0.85F, 1.0F);
}
if (this.tickCount % 10 == 0 && !this.isInWater()) {
Player sprinter = serverLevel.getNearestPlayer(this, 4.5D);
if (sprinter != null && sprinter.isSprinting() && !isImprintedTo(sprinter)) {
Vec3 away = this.position().subtract(sprinter.position()).normalize();
this.getNavigation().moveTo(this.getX() + away.x * 4.5D, this.getY(), this.getZ() + away.z * 4.5D, 1.35D);
this.triggerAction(16, 20);
}
}
if (this.getStage().getId() <= 2 && this.motherUUID != null && this.tickCount % 25 == 0) {
if (serverLevel.getEntity(this.motherUUID) instanceof FarmGooseEntity mom && mom.isAlive() && this.distanceToSqr(mom) <= 25.0D) {
int momAct = mom.entityData.get(DATA_ACTION);
if ((momAct == 9 || momAct == 6) && this.actionTimer == 0) {
this.triggerAction(momAct, 22);
}
}
}
if (this.tickCount % 20 == 0) {
if (this.getAgeDays() >= 2) {
this.setHunger(Math.max(0.0f, this.getHunger() - 0.045f));
this.setThirst(Math.max(0.0f, this.getThirst() - 0.055f));
}
updateFlockAndBehavior(serverLevel, worldTicks);
}
            boolean inWater = this.isInWater();
            if (inWater && this.getStage().getId() <= 2 && !this.learnedSwim) {
                boolean momSwimming = false;
                if (this.motherUUID != null && serverLevel.getEntity(this.motherUUID) instanceof FarmGooseEntity mom && mom.isInWater() && this.distanceToSqr(mom) <= 36.0D) {
                    momSwimming = true;
                }
                if (momSwimming) {
                    if (this.tickCount % 60 == 0) {
                        this.learnedSwim = true;
                    }
                } else {
                    BlockPos shore = findOutdoorYardSpot(serverLevel, 6);
                    if (shore != null) {
                        this.getNavigation().moveTo(shore.getX() + 0.5, shore.getY(), shore.getZ() + 0.5, 1.35D);
                    }
                }
            }
            if (this.wasInWater && !inWater) {
                this.triggerAction(12, 24);
                serverLevel.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.3, this.getZ(), 10, 0.3, 0.2, 0.3, 0.06);
            }
            this.wasInWater = inWater;
if (this.threatTicks > 0) {
this.threatTicks--;
this.triggerAction(10, 8);
this.getNavigation().stop();
if (this.getTarget() != null) {
this.getLookControl().setLookAt(this.getTarget(), 30.0F, 30.0F);
}
if (this.threatTicks == 0) {
this.rageTicks = 160 + this.random.nextInt(80);
this.playSound(GooseRegistry.GOOSE_HISS.get(), 0.75F, 1.0F);
}
} else if (this.rageTicks > 0) {
this.rageTicks--;
this.triggerAction(3, 10);
if (this.rageTicks == 0) {
this.setTarget(null);
this.triggerAction(4, 35);
this.playSound(GooseRegistry.GOOSE_HONK.get(), 1.0F, 0.92F);
}
} else if (this.getStage().getId() >= 4 && this.tickCount % 40 == 0) {
float delta = (this.random.nextFloat() - 0.46f) * (this.getGooseGender() == GooseGender.MALE ? 4.2f : 2.0f);
if (this.daysWithoutWalk >= 3) delta += 3.0f;
this.hiddenAggression = Math.max(0.0f, Math.min(100.0f, this.hiddenAggression + delta));
if (Float.compare(this.hiddenAggression, 88.0f) == 1 && this.random.nextInt(14) == 0) {
Player near = serverLevel.getNearestPlayer(this, 6.0D);
if (near != null && !near.isCreative() && !near.isSpectator() && !isImprintedTo(near) && !near.isShiftKeyDown()) {
this.hiddenAggression = 25.0f;
this.setTarget(near);
this.threatTicks = 32;
this.playSound(GooseRegistry.GOOSE_HISS.get(), 0.75F, 1.0F);
}
}
}
if (this.actionTimer > 0) {
this.actionTimer--;
if (this.actionTimer == 0) {
this.entityData.set(DATA_ACTION, 0);
}
} else if (this.onGround() && !inWater && this.stretchCooldown == 0 && this.random.nextInt(50) == 0) {
this.stretchCooldown = 800 + this.random.nextInt(1200);
this.triggerAction(2, 45);
this.playSound(GooseRegistry.GOOSE_WING_FLAP.get(), 0.85F, 1.0F);
} else if (this.onGround() && !inWater && serverLevel.isRainingAt(this.blockPosition()) && this.random.nextInt(140) == 0) {
this.triggerAction(16, 25);
this.playSound(GooseRegistry.GOOSE_WING_FLAP.get(), 0.7F, 1.1F);
}
float temp = ClimateManager.getTemperatureAt(serverLevel, this.blockPosition());
if (hour >= 12 && hour <= 16 && Float.compare(temp, 26.0f) == 1 && !serverLevel.canSeeSky(this.blockPosition())
&& this.actionTimer == 0 && this.getNavigation().isDone() && !inWater) {
this.triggerAction(15, 80);
}
}
}
@Nullable
private BlockPos findOutdoorYardSpot(ServerLevel level, int radius) {
for (int i = 0; i < 16; i++) {
BlockPos cand = this.blockPosition().offset(this.random.nextInt(radius * 2) - radius, 0, this.random.nextInt(radius * 2) - radius);
if (level.canSeeSky(cand.above()) && level.isEmptyBlock(cand) && !level.isEmptyBlock(cand.below())) {
return cand;
}
}
return null;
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

        grudgeDays.entrySet().removeIf(entry -> {
            entry.setValue(entry.getValue() - days);
            return entry.getValue() <= 0;
        });

        if (level.canSeeSky(this.blockPosition())) {
            this.daysWithoutWalk = 0;
        } else {
            this.daysWithoutWalk += days;
        }

        int month = ClimateManager.getMonthIndex(worldTicks);
        if ((month == 2 || month == 7) && this.getStage().getId() >= 4 && this.random.nextInt(4) == 0) {
            ItemEntity down = new ItemEntity(level, this.getX(), this.getY() + 0.3, this.getZ(), new ItemStack(GooseRegistry.GOOSE_DOWN.get()));
            level.addFreshEntity(down);
        }
    }

    private void updateFlockAndBehavior(ServerLevel level, long worldTicks) {
        var flock = level.getEntitiesOfClass(FarmGooseEntity.class, this.getBoundingBox().inflate(32.0D), LivingEntity::isAlive);
        var adults = new ArrayList<FarmGooseEntity>();
        var males = new ArrayList<FarmGooseEntity>();
        int femalesCount = 0;

        for (FarmGooseEntity g : flock) {
            if (g.getStage().getId() >= 4) {
                adults.add(g);
                if (g.getGooseGender() == GooseGender.MALE) {
                    males.add(g);
                } else {
                    femalesCount++;
                }
            }
        }

        if (this.getStage().getId() >= 4 && this.getGooseGender() == GooseGender.MALE) {
            FarmGooseEntity oldestMale = this;
            for (FarmGooseEntity m : males) {
                if (m.getAgeDays() > oldestMale.getAgeDays()) {
                    oldestMale = m;
                }
            }
            this.entityData.set(DATA_IS_LEADER, oldestMale == this);

            if (adults.size() > 15 && this.getAgeDays() < 95 && this.homeBarrelPos != null) {
                this.homeBarrelPos = null;
                this.pasturePos = null;
                this.pondPos = null;
            }

            int month = ClimateManager.getMonthIndex(worldTicks);
            if ((month == 1 || month == 2) && males.size() > femalesCount && males.size() > 1 && this.random.nextInt(25) == 0) {
                for (FarmGooseEntity rival : males) {
                    if (rival != this && rival.getAgeDays() < this.getAgeDays()) {
                        this.setTarget(rival);
                        this.threatTicks = 25;
                        break;
                    }
                }
            }
        } else {
            this.entityData.set(DATA_IS_LEADER, false);
        }

        if (this.homeBarrelPos == null || !(level.getBlockState(this.homeBarrelPos).getBlock() instanceof LeaderBarrelBlock)) {
            this.homeBarrelPos = findNearbyBarrel(level, this.blockPosition(), 28);
        }

        // Ночной дозор вожака в бочке + реакция на хищников (лисы, волки, зомби/монстры)
        int hour = ClimateManager.getHour(worldTicks);
        boolean isNight = (hour >= 19) || !(hour >= 6);
        if (this.alarmCooldown == 0) {
            double watchRadius = (this.isLeader() && isNight) ? 10.0D : 12.0D;
            var threats = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(watchRadius),
                    e -> e instanceof Monster || e instanceof Fox || e instanceof Wolf);
            if (!threats.isEmpty()) {
                this.alarmCooldown = 140;
                this.triggerAction(3, 35);
                this.playSound(GooseRegistry.GOOSE_HONK.get(), 1.25F, 1.15F);
                for (BetterRabbitEntity rabbit : level.getEntitiesOfClass(BetterRabbitEntity.class, this.getBoundingBox().inflate(8.0D))) {
                    rabbit.addStress(12.0f);
                }
            }
        }

        float stressDelta = -0.2f;
        if (flock.size() < 3) stressDelta += 0.45f;
        if (this.daysWithoutWalk >= 3) stressDelta += 0.4f;
        if (this.pondPos != null && !this.pondValid) stressDelta += 0.3f;
        this.setStress(Math.max(0.0f, Math.min(100.0f, this.getStress() + stressDelta)));

        if (this.getGooseGender() == GooseGender.FEMALE && this.getStage().getId() >= 4) {
            int month = ClimateManager.getMonthIndex(worldTicks);
            boolean breedingSeason = (month == 1 || month == 2 || month == 3);
            if (this.eggLayCooldownTicks == 0 && (breedingSeason || this.loveModeTicks > 0)
                    && Float.compare(this.getStress(), 45.0f) == -1 && Float.compare(this.getHunger(), 50.0f) == 1) {
                FarmGooseEntity mate = males.isEmpty() ? null : males.get(0);
                if (mate != null || this.loveModeTicks > 0) {
                    tryLayEgg(level, mate, true);
                    return;
                }
            }

            float temp = ClimateManager.getTemperatureAt(level, this.blockPosition());
            if (this.foodEggCooldownTicks == 0 && Float.compare(temp, -5.0f) == 1 && Float.compare(this.getHunger(), 45.0f) == 1) {
                tryLayEgg(level, null, false);
            }
        }
    }

    private void tryLayEgg(ServerLevel level, @Nullable FarmGooseEntity mate, boolean fertilized) {
        if (this.clutchNestPos == null || !(level.getBlockEntity(this.clutchNestPos) instanceof GooseNestBlockEntity)) {
            this.clutchNestPos = findClutchNest(level);
        }

        if (this.clutchNestPos != null && level.getBlockEntity(this.clutchNestPos) instanceof GooseNestBlockEntity nestBE) {
            boolean laid;
            if (fertilized) {
                GooseColor fatherColor = mate != null ? mate.getGooseColor() : this.getGooseColor();
                UUID fatherId = mate != null ? mate.getUUID() : null;
                laid = nestBE.addFertilizedEgg(this, fatherColor, fatherId);
                if (laid) {
                    this.mateUUID = fatherId;
                    this.loveModeTicks = 0;
                    this.eggLayCooldownTicks = 36000;
                }
            } else {
                laid = nestBE.addUnfertilizedEgg(this.getGooseColor());
                if (laid) {
                    this.foodEggCooldownTicks = 30000 + this.random.nextInt(12000);
                }
            }
            if (laid) {
                this.playSound(SoundEvents.CHICKEN_EGG, 0.9F, 0.88F);
            }
        } else if (!fertilized) {
            ItemEntity eggDrop = new ItemEntity(level, this.getX(), this.getY() + 0.2, this.getZ(), new ItemStack(GooseRegistry.GOOSE_EGG.get()));
            level.addFreshEntity(eggDrop);
            this.foodEggCooldownTicks = 32000 + this.random.nextInt(12000);
            this.playSound(SoundEvents.CHICKEN_EGG, 0.9F, 0.88F);
        }
    }

    // Кладочное гнездо (не путается со спальными гнёздами!)
    @Nullable
    private BlockPos findClutchNest(ServerLevel level) {
        BlockPos origin = this.homeBarrelPos != null ? this.homeBarrelPos : this.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-15, -3, -15), origin.offset(15, 4, 15))) {
            if (level.getBlockEntity(p) instanceof GooseNestBlockEntity nest && !nest.isSleepingNest() && nest.getEggCount() < GooseNestBlockEntity.MAX_EGGS) {
                if (nest.getMotherUUID() == null || nest.getMotherUUID().equals(this.getUUID())) {
                    return p.immutable();
                }
            }
        }
        return null;
    }

    @Nullable
    private BlockPos findNearbyBarrel(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -4, -radius), center.offset(radius, 4, radius))) {
            if (level.getBlockState(p).getBlock() instanceof LeaderBarrelBlock) {
                return p.immutable();
            }
        }
        return null;
    }

    @Nullable
    public BlockPos findDistantWater(Level level, BlockPos origin) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int dx = -64; dx <= 64; dx += 4) {
            for (int dz = -64; dz <= 64; dz += 4) {
                for (int dy = -24; dy <= 16; dy += 2) {
                    BlockPos check = origin.offset(dx, dy, dz);
                    if (level.getFluidState(check).is(FluidTags.WATER)) {
                        double dSq = origin.distSqr(check);
                        if (Double.compare(dSq, bestDistSq) == -1) {
                            bestDistSq = dSq;
                            best = check.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    public boolean isPondBigEnough(Level level, BlockPos waterCenter) {
        int waterBlocks = 0;
        for (int dx = -7; dx <= 7; dx += 2) {
            for (int dz = -7; dz <= 7; dz += 2) {
                BlockPos check = waterCenter.offset(dx, 0, dz);
                if (level.getFluidState(check).is(FluidTags.WATER)) {
                    waterBlocks += 4;
                }
            }
        }
        return waterBlocks >= 120;
    }

    public boolean canSwimInCurrentSeason(Level level) {
        long ticks = ClimateManager.getCurrentTicks(level);
        int month = ClimateManager.getMonthIndex(ticks);
        if (month >= 11 || month <= 1) return false;
        float temp = ClimateManager.getTemperatureAt(level, this.blockPosition());
        if (Float.compare(temp, 4.0f) == -1) return false;
        if (Float.compare(temp, 10.0f) == -1) return this.random.nextInt(3) == 0;
return true;
}
@Override
public boolean hurt(DamageSource source, float amount) {
boolean res = super.hurt(source, amount);
if (res && !this.level().isClientSide) {
this.addStress(22.0f);
if (this.level() instanceof ServerLevel sl) {
this.spawnFeatherBurst(sl, 8);
}
            if (source.getEntity() instanceof LivingEntity attacker) {
                if (attacker instanceof Player p && (p.isCreative() || p.isSpectator())) {
                    return res;
                }
                if (attacker instanceof Player p) {
                    this.grudgeDays.put(p.getUUID(), 5);
                }

if (Float.compare(this.getHealth(), 5.0f) == -1 && attacker instanceof FarmGooseEntity) {
this.setTarget(null);
this.rageTicks = 0;
Vec3 run = this.position().subtract(attacker.position()).normalize();
this.getNavigation().moveTo(this.getX() + run.x * 8.0D, this.getY(), this.getZ() + run.z * 8.0D, 1.35D);
} else {
this.setTarget(attacker);
this.threatTicks = 20;
}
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
sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.75, this.getZ(), 6, 0.3, 0.2, 0.3, 0.03);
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
public boolean isFlockMoving() { return this.entityData.get(DATA_FLOCK_MOVING); }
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
if (this.sleepNestPos != null) tag.putLong("SleepNest", this.sleepNestPos.asLong());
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
if (tag.contains("SleepNest")) this.sleepNestPos = BlockPos.of(tag.getLong("SleepNest"));
}
@Nullable
@Override
protected SoundEvent getAmbientSound() {
if (this.isBaby()) return GooseRegistry.GOOSE_GOSLING.get();
if (this.isInWater()) return GooseRegistry.GOOSE_SWIM.get();
return GooseRegistry.GOOSE_HONK.get();
}
@Override
public float getVoicePitch() {
if (this.isBaby()) return 0.95F + this.random.nextFloat() * 0.15F;
return this.getGooseGender() == GooseGender.MALE ? 0.92F + this.random.nextFloat() * 0.08F : 1.04F + this.random.nextFloat() * 0.08F;
}
@Nullable
@Override
protected SoundEvent getHurtSound(DamageSource source) {
return this.isBaby() ? GooseRegistry.GOOSE_GOSLING.get() : GooseRegistry.GOOSE_HISS.get();
}
@Nullable
@Override
protected SoundEvent getDeathSound() {
return this.isBaby() ? GooseRegistry.GOOSE_GOSLING.get() : GooseRegistry.GOOSE_DEATH.get();
}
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
if (act == 10) return state.setAndContinue(ANIM_THREAT);
if (act == 11) return state.setAndContinue(ANIM_SLEEP_TUCKED);
if (act == 12) return state.setAndContinue(ANIM_SHAKE_DRY);
if (act == 13) return state.setAndContinue(ANIM_SWIM_SPLASH);
if (act == 14) return state.setAndContinue(ANIM_LOOK_CURIOUS);
if (act == 15) return state.setAndContinue(ANIM_REST_LEG);
if (act == 16) return state.setAndContinue(ANIM_HAPPY_FLAP);
if (this.isInWater()) return state.setAndContinue(ANIM_SWIM);
if (state.isMoving()) return state.setAndContinue(ANIM_WALK);
return state.setAndContinue(ANIM_IDLE);
}));
}
@Override
public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }
static class GooseHitAndRunAttackGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
private int hitCooldown = 0;
public GooseHitAndRunAttackGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
        @Override
        public boolean canUse() {
            if (this.goose.getStage().getId() <= 3 || this.goose.threatTicks > 0) return false;
            LivingEntity target = this.goose.getTarget();
            if (target instanceof Player p && (p.isCreative() || p.isSpectator())) {
                this.goose.setTarget(null);
                this.goose.rageTicks = 0;
                return false;
            }
            return target != null && target.isAlive();
        }
@Override
public void tick() {
LivingEntity target = this.goose.getTarget();
if (target == null) return;
this.goose.getLookControl().setLookAt(target, 30.0F, 30.0F);
if (this.hitCooldown > 0) {
this.hitCooldown--;
return;
}
double distSq = this.goose.distanceToSqr(target);
if (distSq > 2.2D) {
this.goose.getNavigation().moveTo(target, this.speed);
} else {
this.goose.doHurtTarget(target);
this.goose.playSound(GooseRegistry.GOOSE_HISS.get(), 0.75F, 1.05F);
this.hitCooldown = 22;
Vec3 back = this.goose.position().subtract(target.position()).normalize();
double sideX = -back.z * (this.goose.random.nextBoolean() ? 1.2 : -1.2);
double sideZ = back.x * (this.goose.random.nextBoolean() ? 1.2 : -1.2);
this.goose.getNavigation().moveTo(this.goose.getX() + back.x * 1.8 + sideX, this.goose.getY(), this.goose.getZ() + back.z * 1.8 + sideZ, this.speed);
}
}
}
static class ProtectGoslingsWallGoal extends Goal {
private final FarmGooseEntity adult;
private final double speed;
private LivingEntity threat;
private FarmGooseEntity baby;
public ProtectGoslingsWallGoal(FarmGooseEntity adult, double speed) {
this.adult = adult;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
if (this.adult.getStage().getId() <= 3) return false;
var babies = this.adult.level().getEntitiesOfClass(FarmGooseEntity.class, this.adult.getBoundingBox().inflate(10.0D),
g -> g.getStage().getId() <= 2);
if (babies.isEmpty()) return false;
var threats = this.adult.level().getEntitiesOfClass(LivingEntity.class, this.adult.getBoundingBox().inflate(10.0D),
e -> e instanceof Fox || e instanceof Wolf || e instanceof Monster);
if (threats.isEmpty()) return false;
this.baby = babies.get(0);
this.threat = threats.get(0);
return true;
}
@Override
public void tick() {
if (this.baby == null || this.threat == null) return;
Vec3 mid = this.baby.position().lerp(this.threat.position(), 0.45D);
this.adult.getNavigation().moveTo(mid.x, mid.y, mid.z, this.speed);
this.adult.triggerAction(10, 10);
if (Double.compare(this.adult.distanceToSqr(this.threat), 9.0D) == -1) {
this.adult.setTarget(this.threat);
this.adult.rageTicks = 120;
}
}
}
// Ночной сон с 19:30 до 06:00: каждый гусь занимает свободное спальное гнездо в радиусе 15 блоков и спит с головой под крылом
static class NightRoostInNestGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
public NightRoostInNestGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
}
@Override
public boolean canUse() {
if (this.goose.isLeader() || this.goose.rageTicks > 0) return false;
long ticks = ClimateManager.getCurrentTicks(this.goose.level());
int hour = ClimateManager.getHour(ticks);
boolean isNight = (hour >= 19) || !(hour >= 6);
if (!isNight) return false;
if (this.goose.sleepNestPos == null || !(this.goose.level().getBlockEntity(this.goose.sleepNestPos) instanceof GooseNestBlockEntity)) {
this.goose.sleepNestPos = findFreeSleepNest();
}
return this.goose.sleepNestPos != null;
}
@Override
public boolean canContinueToUse() {
if (this.goose.rageTicks > 0 || this.goose.sleepNestPos == null) return false;
long ticks = ClimateManager.getCurrentTicks(this.goose.level());
int hour = ClimateManager.getHour(ticks);
return (hour >= 19) || !(hour >= 6);
}
@Nullable
private BlockPos findFreeSleepNest() {
BlockPos center = this.goose.homeBarrelPos != null ? this.goose.homeBarrelPos : this.goose.blockPosition();
var others = this.goose.level().getEntitiesOfClass(FarmGooseEntity.class, this.goose.getBoundingBox().inflate(24.0D), g -> g != this.goose);
BlockPos best = null;
double bestDist = Double.MAX_VALUE;
for (BlockPos p : BlockPos.betweenClosed(center.offset(-15, -3, -15), center.offset(15, 4, 15))) {
if (this.goose.level().getBlockEntity(p) instanceof GooseNestBlockEntity nest) {
if (nest.getEggCount() > 0 && !this.goose.getUUID().equals(nest.getMotherUUID())) continue;
boolean taken = false;
for (FarmGooseEntity other : others) {
if (p.equals(other.sleepNestPos) || p.equals(other.clutchNestPos)) {
taken = true;
break;
}
}
if (!taken) {
double d = this.goose.blockPosition().distSqr(p);
if (Double.compare(d, bestDist) == -1) {
bestDist = d;
best = p.immutable();
}
}
}
}
return best;
}
@Override
public void tick() {
if (this.goose.sleepNestPos == null) return;
if (this.goose.blockPosition().distSqr(this.goose.sleepNestPos) > 1.4D) {
this.goose.navigateSmartTo(this.goose.sleepNestPos, this.speed);
} else {
this.goose.getNavigation().stop();
this.goose.setDeltaMovement(Vec3.ZERO);
this.goose.triggerAction(11, 20);
}
}
}
// Приоритетный поиск кормушек: 1) Корыто (WoodenTroughBlock) -> 2) Трава/зерно -> 3) Кроличьи кормушки (только если корыт нет)
static class GooseEatAndDrinkGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
private BlockPos targetPos;
private ItemEntity targetGrain;
private boolean isDrinkMode;
private int actionTicks;
public GooseEatAndDrinkGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.goose.getAgeDays() <= 1) return false;
boolean needFood = Float.compare(this.goose.getHunger(), 78.0f) == -1;
boolean needWater = Float.compare(this.goose.getThirst(), 78.0f) == -1;
if (!needFood && !needWater) return false;
if (this.goose.getStage().getId() <= 2) {
if (needFood && !this.goose.learnedEat) return checkMotherTeaching(true);
if (needWater && !this.goose.learnedDrink) return checkMotherTeaching(false);
}
this.isDrinkMode = needWater && (!needFood || Float.compare(this.goose.getThirst(), this.goose.getHunger()) == -1);
this.targetGrain = null;
this.targetPos = findBestSource(this.isDrinkMode);
if (this.targetPos == null && !this.isDrinkMode) {
var grains = this.goose.level().getEntitiesOfClass(ItemEntity.class, this.goose.getBoundingBox().inflate(8.0D),
e -> this.goose.isFood(e.getItem()));
if (!grains.isEmpty()) {
this.targetGrain = grains.get(0);
return true;
}
}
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
private BlockPos findBestSource(boolean drink) {
BlockPos origin = this.goose.blockPosition();
BlockPos bestTrough = null;
double bestTroughDist = Double.MAX_VALUE;
BlockPos bestSecondary = null;
double bestSecDist = Double.MAX_VALUE;
BlockPos bestRabbitBowl = null;
double bestRabbitDist = Double.MAX_VALUE;
for (BlockPos p : BlockPos.betweenClosed(origin.offset(-16, -3, -16), origin.offset(16, 3, 16))) {
BlockState s = this.goose.level().getBlockState(p);
double d = origin.distSqr(p);
// Приоритет 1: Продолговатое корыто для гусей
if (s.getBlock() instanceof WoodenTroughBlock) {
int c = s.getValue(WoodenTroughBlock.CONTENT);
int lvl = s.getValue(WoodenTroughBlock.LEVEL);
if (lvl > 0 && ((drink && c == 2) || (!drink && c == 1))) {
if (Double.compare(d, bestTroughDist) == -1) {
bestTroughDist = d;
bestTrough = p.immutable();
}
}
continue;
}
// Приоритет 2: Открытая вода, трава или спелые посевы
if (drink && s.getFluidState().is(FluidTags.WATER)) {
if (Double.compare(d, bestSecDist) == -1) {
bestSecDist = d;
bestSecondary = p.immutable();
}
} else if (!drink && (s.getBlock() instanceof TallGrassBlock || (s.getBlock() instanceof CropBlock crop && crop.isMaxAge(s)))) {
if (Double.compare(d, bestSecDist) == -1) {
bestSecDist = d;
bestSecondary = p.immutable();
}
}
// Приоритет 3 (самый последний): Кроличьи кормушки/поилки — только если корыт нет вообще!
if (drink && s.getBlock() instanceof WatererBlock && s.getValue(WatererBlock.LEVEL) > 0) {
if (Double.compare(d, bestRabbitDist) == -1) {
bestRabbitDist = d;
bestRabbitBowl = p.immutable();
}
} else if (!drink && s.getBlock() instanceof FeederBlock && s.getValue(FeederBlock.LEVEL) > 0) {
if (Double.compare(d, bestRabbitDist) == -1) {
bestRabbitDist = d;
bestRabbitBowl = p.immutable();
}
}
}
if (bestTrough != null) return bestTrough;
if (bestSecondary != null) return bestSecondary;
return bestRabbitBowl;
}
@Override
public void start() {
this.actionTicks = 0;
if (this.targetGrain != null) {
this.goose.getNavigation().moveTo(this.targetGrain, this.speed);
} else if (this.targetPos != null) {
this.goose.navigateSmartTo(this.targetPos, this.speed);
}
}
@Override
public boolean canContinueToUse() {
return (this.targetPos != null || (this.targetGrain != null && this.targetGrain.isAlive())) && this.actionTicks <= 36;
}
@Override
public void tick() {
if (this.targetGrain != null && this.targetGrain.isAlive()) {
if (this.goose.distanceToSqr(this.targetGrain) > 1.8D) {
this.goose.getNavigation().moveTo(this.targetGrain, this.speed);
return;
}
this.goose.getNavigation().stop();
this.goose.triggerAction(9, 15);
this.targetGrain.getItem().shrink(1);
if (this.targetGrain.getItem().isEmpty()) this.targetGrain.discard();
this.goose.setHunger(Math.min(100.0f, this.goose.getHunger() + 25.0f));
this.actionTicks = 37;
return;
}
if (this.targetPos == null) return;
if (this.goose.blockPosition().distSqr(this.targetPos) > 2.8D) {
this.goose.navigateSmartTo(this.targetPos, this.speed);
return;
}
this.goose.getNavigation().stop();
this.goose.triggerAction(9, 10);
this.actionTicks++;
if (this.actionTicks == 28) {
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
if (s.getBlock() instanceof TallGrassBlock || s.getBlock() instanceof CropBlock) {
this.goose.level().destroyBlock(this.targetPos, false);
}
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
if (Float.compare(this.goose.getHunger(), 40.0f) == -1 || Float.compare(this.goose.getThirst(), 40.0f) == -1) return false;
return this.goose.level().getBlockEntity(this.goose.clutchNestPos) instanceof GooseNestBlockEntity nest && nest.getEggCount() > 0;
}
@Override
public void tick() {
if (this.goose.blockPosition().distSqr(this.goose.clutchNestPos) > 1.6D) {
this.goose.navigateSmartTo(this.goose.clutchNestPos, this.speed);
} else {
this.goose.getNavigation().stop();
long ticks = ClimateManager.getCurrentTicks(this.goose.level());
int hour = ClimateManager.getHour(ticks);
boolean isNight = (hour >= 21) || !(hour >= 6);
this.goose.triggerAction(isNight ? 11 : 8, 15);
if (this.goose.tickCount % 60 == 0 && this.goose.level().getBlockEntity(this.goose.clutchNestPos) instanceof GooseNestBlockEntity nest) {
if (nest.hasRottenEggs()) {
this.goose.triggerAction(9, 20);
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
            if (this.gander.isLeader() || this.gander.getGooseGender() != GooseGender.MALE || this.gander.getStage().getId() <= 3) return false;
            long ticks = ClimateManager.getCurrentTicks(this.gander.level());
            int hour = ClimateManager.getHour(ticks);
            if (hour >= 7 && hour <= 18) return false;

            var females = this.gander.level().getEntitiesOfClass(FarmGooseEntity.class, this.gander.getBoundingBox().inflate(14.0D),
                    f -> f.getGooseGender() == GooseGender.FEMALE && f.clutchNestPos != null);
            if (females.isEmpty()) return false;
            this.guardPos = females.get(0).clutchNestPos;
            return this.guardPos != null;
        }

        @Override
        public void tick() {
            if (this.gander.blockPosition().distSqr(this.guardPos) > 9.0D) {
                this.gander.navigateSmartTo(this.guardPos.offset(1, 0, 1), this.speed);
            }
            Player intruder = this.gander.level().getNearestPlayer(this.gander, 3.5D);
            if (intruder != null && !intruder.isCreative() && !intruder.isSpectator() && !this.gander.isImprintedTo(intruder) && !intruder.isShiftKeyDown()) {
                this.gander.setTarget(intruder);
                this.gander.threatTicks = 25;
            }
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
// Плетение спальных гнёзд в радиусе 15 блоков от бочки вожака, пока гнёзд меньше чем взрослых гусей в стае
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
if (this.goose.getGooseGender() != GooseGender.FEMALE || this.goose.getStage().getId() <= 3) return false;
if (this.goose.getRandom().nextInt(90) != 0) return false;
BlockPos center = this.goose.homeBarrelPos != null ? this.goose.homeBarrelPos : this.goose.blockPosition();
int sleepNests = 0;
for (BlockPos p : BlockPos.betweenClosed(center.offset(-15, -3, -15), center.offset(15, 4, 15))) {
if (this.goose.level().getBlockEntity(p) instanceof GooseNestBlockEntity be && be.isSleepingNest()) {
sleepNests++;
}
}
int flockAdults = this.goose.level().getEntitiesOfClass(FarmGooseEntity.class, this.goose.getBoundingBox().inflate(24.0D),
g -> g.getStage().getId() >= 4 && !g.isLeader()).size();
return sleepNests <= flockAdults - 1;
}
@Override
public void tick() {
if (this.goose.sticksCollected <= 3) {
if (this.goose.random.nextInt(100) <= 18) {
this.goose.sticksCollected++;
this.goose.triggerAction(9, 15);
}
} else {
BlockPos center = this.goose.homeBarrelPos != null ? this.goose.homeBarrelPos : this.goose.blockPosition();
BlockPos target = findFreeFloorSpotNear(center, 6);
if (target == null) {
this.goose.sticksCollected = 0;
return;
}
if (this.goose.blockPosition().distSqr(target) > 2.5D) {
this.goose.navigateSmartTo(target, this.speed);
} else if (this.goose.level().isEmptyBlock(target)) {
this.goose.level().setBlock(target, GooseBlocks.GOOSE_NEST.get().defaultBlockState(), 3);
if (this.goose.level().getBlockEntity(target) instanceof GooseNestBlockEntity be) {
be.setSleepingNest(true);
}
this.goose.sticksCollected = 0;
}
}
}
@Nullable
private BlockPos findFreeFloorSpotNear(BlockPos center, int r) {
for (int i = 0; i < 20; i++) {
BlockPos cand = center.offset(this.goose.random.nextInt(r * 2 + 1) - r, 0, this.goose.random.nextInt(r * 2 + 1) - r);
if (this.goose.level().isEmptyBlock(cand) && !this.goose.level().isEmptyBlock(cand.below())) {
return cand;
}
}
return null;
}
}
static class LeaderFlockAndPatrolGoal extends Goal {
private final FarmGooseEntity leader;
private final double speed;
public LeaderFlockAndPatrolGoal(FarmGooseEntity leader, double speed) {
this.leader = leader;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
        @Override
        public boolean canUse() {
            if (!this.leader.isLeader()) return false;
            long ticks = ClimateManager.getCurrentTicks(this.leader.level());
            int hour = ClimateManager.getHour(ticks);
            boolean isDay = (hour >= 6) && (hour <= 18);
            if (isDay && !this.leader.level().canSeeSky(this.leader.blockPosition().above())) {
                return true;
            }
            return this.leader.getRandom().nextInt(25) == 0;
        }
@Override
public void start() {
long ticks = ClimateManager.getCurrentTicks(this.leader.level());
int hour = ClimateManager.getHour(ticks);
boolean isNight = (hour >= 19) || !(hour >= 6);
if (isNight && this.leader.homeBarrelPos != null) {
this.leader.entityData.set(DATA_FLOCK_MOVING, true);
if (this.leader.blockPosition().distSqr(this.leader.homeBarrelPos) <= 1.5D) {
this.leader.getNavigation().stop();
this.leader.setDeltaMovement(Vec3.ZERO);
this.leader.triggerAction(11, 100);
} else {
BlockState bState = this.leader.level().getBlockState(this.leader.homeBarrelPos);
if (bState.getBlock() instanceof LeaderBarrelBlock) {
BlockPos front = this.leader.homeBarrelPos.relative(bState.getValue(LeaderBarrelBlock.FACING));
if (this.leader.blockPosition().distSqr(front) > 2.0D && this.leader.blockPosition().distSqr(this.leader.homeBarrelPos) > 2.0D) {
this.leader.navigateSmartTo(front, this.speed * 1.15);
} else {
this.leader.getNavigation().moveTo(this.leader.homeBarrelPos.getX() + 0.5, this.leader.homeBarrelPos.getY() + 0.2, this.leader.homeBarrelPos.getZ() + 0.5, this.speed);
}
}
}
return;
}
boolean isDayWalk = (hour >= 10) && (hour <= 17);
if (isDayWalk && this.leader.canSwimInCurrentSeason(this.leader.level())) {
if (this.leader.pondPos == null) {
BlockPos searchOrigin = this.leader.homeBarrelPos != null ? this.leader.homeBarrelPos : this.leader.blockPosition();
this.leader.pondPos = this.leader.findDistantWater(this.leader.level(), searchOrigin);
if (this.leader.pondPos != null) {
this.leader.pondValid = this.leader.isPondBigEnough(this.leader.level(), this.leader.pondPos);
}
}
if (this.leader.pondPos != null) {
this.leader.entityData.set(DATA_FLOCK_MOVING, true);
moveStepByStepToward(this.leader.pondPos, this.speed * 1.15);
return;
}
}
this.leader.entityData.set(DATA_FLOCK_MOVING, false);
if (this.leader.homeBarrelPos != null) {
int[][] corners = {{-10, -10}, {10, -10}, {10, 10}, {-10, 10}};
int[] c = corners[this.leader.patrolStep % 4];
this.leader.patrolStep++;
BlockPos patrolTarget = this.leader.homeBarrelPos.offset(c[0], 0, c[1]);
this.leader.navigateSmartTo(patrolTarget, this.speed * 0.9);
}
}
private void moveStepByStepToward(BlockPos dest, double spd) {
Vec3 cur = this.leader.position();
Vec3 target = Vec3.atCenterOf(dest);
double dist = cur.distanceTo(target);
if (dist > 14.0D) {
Vec3 step = cur.add(target.subtract(cur).normalize().scale(14.0D));
this.leader.navigateSmartTo(BlockPos.containing(step), spd);
} else {
this.leader.navigateSmartTo(dest, spd);
}
}
}
    static class FollowLeaderCrowdGoal extends Goal {
        private final FarmGooseEntity member;
        private final double speed;
        private FarmGooseEntity leader;

        public FollowLeaderCrowdGoal(FarmGooseEntity member, double speed) {
            this.member = member;
            this.speed = speed;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.member.isLeader() || this.member.getStage().getId() <= 2) return false;
            long ticks = ClimateManager.getCurrentTicks(this.member.level());
            int hour = ClimateManager.getHour(ticks);
            boolean isNight = (hour >= 19) || !(hour >= 6);
            if (isNight) return false;

            var leaders = this.member.level().getEntitiesOfClass(FarmGooseEntity.class, this.member.getBoundingBox().inflate(48.0D), FarmGooseEntity::isLeader);
            if (leaders.isEmpty()) return false;
            FarmGooseEntity l = leaders.get(0);

            double maxDistSq = l.isFlockMoving() ? 16.0D : 81.0D;
            if (this.member.distanceToSqr(l) > maxDistSq) {
                this.leader = l;
                return true;
            }
            return false;
        }

        @Override
        public void tick() {
            if (this.leader != null) {
                double angle = ((this.member.getId() * 2.1) + (this.member.tickCount * 0.01)) % (Math.PI * 2);
                double radius = 2.0D + (this.member.getId() % 4) * 1.1D;
                BlockPos crowdDest = BlockPos.containing(this.leader.getX() + Math.cos(angle) * radius, this.leader.getY(), this.leader.getZ() + Math.sin(angle) * radius);
                this.member.navigateSmartTo(crowdDest, this.speed);
            }
        }
    }

    static class SeekAndSwimPondGoal extends Goal {
        private final FarmGooseEntity goose;
        private final double speed;
        private BlockPos waterTarget;
        private boolean wantsToSwimToday;

        public SeekAndSwimPondGoal(FarmGooseEntity goose, double speed) {
            this.goose = goose;
            this.speed = speed;
            this.wantsToSwimToday = (goose.getId() % 100) < 58;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.goose.getStage().getId() <= 2 && !this.goose.learnedSwim) return false;
            if (this.goose.isInWater()) {
                return this.goose.getRandom().nextInt(55) == 0;
            }
            if (!this.goose.canSwimInCurrentSeason(this.goose.level())) return false;

            if (!this.wantsToSwimToday && !this.goose.level().isRainingAt(this.goose.blockPosition())) {
                if (this.goose.getRandom().nextInt(220) == 0 && this.goose.actionTimer == 0) {
                    this.goose.triggerAction(this.goose.random.nextBoolean() ? 6 : 15, 50);
                }
                return false;
            }

            boolean raining = this.goose.level().isRainingAt(this.goose.blockPosition());
            if (this.goose.getRandom().nextInt(raining ? 60 : 160) != 0) return false;

            this.waterTarget = this.goose.findDistantWater(this.goose.level(), this.goose.blockPosition());
            return this.waterTarget != null;
        }

        @Override
        public void start() {
            if (this.goose.isInWater()) {
                if (this.goose.random.nextBoolean()) {
                    this.goose.triggerAction(13, 28);
                    this.goose.playSound(GooseRegistry.GOOSE_SWIM.get(), 0.85F, 1.0F);
                    if (this.goose.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SPLASH, this.goose.getX(), this.goose.getY() + 0.35, this.goose.getZ(), 14, 0.4, 0.2, 0.4, 0.08);
                    }
                } else {
                    this.goose.triggerAction(5, 34);
                    this.goose.setHunger(Math.min(100.0f, this.goose.getHunger() + 18.0f));
                }
            } else if (this.waterTarget != null) {
                this.goose.triggerAction(16, 22);
                Vec3 cur = this.goose.position();
                Vec3 dest = Vec3.atCenterOf(this.waterTarget);
                Vec3 step = cur.distanceTo(dest) > 14.0D ? cur.add(dest.subtract(cur).normalize().scale(14.0D)) : dest;
                this.goose.navigateSmartTo(BlockPos.containing(step), this.speed);
            }
        }
    }

    static class CautiousHandPeckGoal extends Goal {
        private final FarmGooseEntity goose;
        private final double speed;
        private Player feeder;
        private int peckTimer = 0;

        public CautiousHandPeckGoal(FarmGooseEntity goose, double speed) {
            this.goose = goose;
            this.speed = speed;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player p = this.goose.level().getNearestPlayer(this.goose, 8.0D);
            if (p == null) return false;
            if (this.goose.isFood(p.getMainHandItem()) || this.goose.isFood(p.getOffhandItem())) {
                this.feeder = p;
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            this.peckTimer = 0;
        }

        @Override
        public void tick() {
            if (this.feeder == null) return;
            this.goose.getLookControl().setLookAt(this.feeder, 30.0F, 30.0F);
            double distSq = this.goose.distanceToSqr(this.feeder);
            double desiredDistSq = this.feeder.isShiftKeyDown() ? 2.2D : 4.2D;

            if (distSq > desiredDistSq + 0.8D) {
                this.goose.getNavigation().moveTo(this.feeder, this.speed);
            } else {
                this.goose.getNavigation().stop();
                this.peckTimer++;
                if (this.peckTimer == 15) {
                    this.goose.triggerAction(9, 14);
                    Vec3 stepBack = this.goose.position().subtract(this.feeder.position()).normalize().scale(0.8D);
                    this.goose.getNavigation().moveTo(this.goose.getX() + stepBack.x, this.goose.getY(), this.goose.getZ() + stepBack.z, this.speed);
                }
            }
        }
    }

    static class CuriousInspectGoal extends Goal {
        private final FarmGooseEntity goose;
        private final double speed;
        private ItemEntity shinyItem;
        private BlockPos chestPos;
        private int inspectTicks;

        public CuriousInspectGoal(FarmGooseEntity goose, double speed) {
            this.goose = goose;
            this.speed = speed;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.goose.getRandom().nextInt(90) != 0) return false;
            var items = this.goose.level().getEntitiesOfClass(ItemEntity.class, this.goose.getBoundingBox().inflate(7.0D),
                    e -> e.getItem().is(Items.GOLD_NUGGET) || e.getItem().is(Items.IRON_NUGGET) || e.getItem().is(Items.EMERALD) || e.getItem().is(Items.DIAMOND));
            if (!items.isEmpty()) {
                this.shinyItem = items.get(0);
                this.chestPos = null;
                return true;
            }
            BlockPos origin = this.goose.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-6, -1, -6), origin.offset(6, 2, 6))) {
                if (this.goose.level().getBlockEntity(p) instanceof ChestBlockEntity chest && chest.getOpenNess(0.5F) > 0.1F) {
                    this.chestPos = p.immutable();
                    this.shinyItem = null;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            this.inspectTicks = 0;
        }

        @Override
        public boolean canContinueToUse() {
            return (this.inspectTicks <= 44) && ((this.shinyItem != null && this.shinyItem.isAlive()) || this.chestPos != null);
        }

        @Override
        public void tick() {
            this.inspectTicks++;
            if (this.shinyItem != null && this.shinyItem.isAlive()) {
                if (this.goose.distanceToSqr(this.shinyItem) > 2.0D) {
                    this.goose.getNavigation().moveTo(this.shinyItem, this.speed);
                } else {
                    this.goose.getNavigation().stop();
                    this.goose.triggerAction(14, 30);
                    if (this.inspectTicks == 30) {
                        Vec3 push = new Vec3((this.goose.random.nextDouble() - 0.5) * 0.35, 0.18, (this.goose.random.nextDouble() - 0.5) * 0.35);
                        this.shinyItem.setDeltaMovement(push);
                    }
                }
            } else if (this.chestPos != null) {
                if (this.goose.blockPosition().distSqr(this.chestPos) > 2.5D) {
                    this.goose.navigateSmartTo(this.chestPos, this.speed);
                } else {
                    this.goose.getNavigation().stop();
                    this.goose.triggerAction(14, 30);
                }
            }
        }
    }

    static class SocialGroomingGoal extends Goal {
        private final FarmGooseEntity goose;
        private FarmGooseEntity partner;
        private int groomTicks;

        public SocialGroomingGoal(FarmGooseEntity goose) {
            this.goose = goose;
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.goose.getStage().getId() <= 3 || this.goose.getRandom().nextInt(140) != 0) return false;
            var mates = this.goose.level().getEntitiesOfClass(FarmGooseEntity.class, this.goose.getBoundingBox().inflate(2.5D),
g -> g != this.goose && g.getStage().getId() >= 4 && g.getGooseGender() != this.goose.getGooseGender());
if (mates.isEmpty()) return false;
this.partner = mates.get(0);
return true;
}
@Override
public void start() {
this.groomTicks = 0;
this.goose.triggerAction(6, 40);
if (this.partner != null) {
this.partner.triggerAction(6, 40);
}
}
@Override
public boolean canContinueToUse() {
return this.partner != null && this.partner.isAlive() && this.groomTicks <= 39;
}
@Override
public void tick() {
this.groomTicks++;
if (this.partner != null) {
this.goose.getLookControl().setLookAt(this.partner, 30.0F, 30.0F);
this.goose.setStress(Math.max(0.0f, this.goose.getStress() - 0.15f));
}
}
}
static class MotherCareGoslingsGoal extends Goal {
private final FarmGooseEntity mother;
private final double speed;
private FarmGooseEntity lostBaby;
public MotherCareGoslingsGoal(FarmGooseEntity mother, double speed) {
this.mother = mother;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
}
@Override
public boolean canUse() {
if (this.mother.getGooseGender() != GooseGender.FEMALE || this.mother.getStage().getId() <= 3) return false;
var babies = this.mother.level().getEntitiesOfClass(FarmGooseEntity.class, this.mother.getBoundingBox().inflate(18.0D),
g -> g.getStage().getId() <= 2 && (this.mother.getUUID().equals(g.motherUUID) || g.motherUUID == null));
if (babies.isEmpty()) return false;
for (FarmGooseEntity b : babies) {
if (b.motherUUID == null) {
b.setMotherUUID(this.mother.getUUID());
}
if (this.mother.distanceToSqr(b) > 16.0D) {
this.lostBaby = b;
return true;
}
}
return false;
}
@Override
public void tick() {
if (this.lostBaby != null && this.lostBaby.isAlive()) {
this.mother.getLookControl().setLookAt(this.lostBaby, 30.0F, 30.0F);
this.mother.getNavigation().moveTo(this.lostBaby, this.speed);
if (this.mother.tickCount % 40 == 0) {
this.mother.playSound(GooseRegistry.GOOSE_HONK.get(), 0.85F, 1.12F);
}
}
}
}
static class GoOutsideDaytimeGoal extends Goal {
private final FarmGooseEntity goose;
private final double speed;
private BlockPos outsideTarget;
public GoOutsideDaytimeGoal(FarmGooseEntity goose, double speed) {
this.goose = goose;
this.speed = speed;
this.setFlags(EnumSet.of(Goal.Flag.MOVE));
}
@Override
public boolean canUse() {
long ticks = ClimateManager.getCurrentTicks(this.goose.level());
int hour = ClimateManager.getHour(ticks);
boolean isDay = (hour >= 6) && (hour <= 18);
if (!isDay) return false;
if (this.goose.level().canSeeSky(this.goose.blockPosition().above())) return false;
if (this.goose.getRandom().nextInt(25) != 0) return false;
if (this.goose.level() instanceof ServerLevel sl) {
this.outsideTarget = this.goose.findOutdoorYardSpot(sl, 14);
}
return this.outsideTarget != null;
}
@Override
public void start() {
if (this.outsideTarget != null) {
this.goose.navigateSmartTo(this.outsideTarget, this.speed);
}
}
@Override
public boolean canContinueToUse() {
return this.outsideTarget != null
&& !this.goose.level().canSeeSky(this.goose.blockPosition().above())
&& !this.goose.getNavigation().isDone();
}
}
}
}
