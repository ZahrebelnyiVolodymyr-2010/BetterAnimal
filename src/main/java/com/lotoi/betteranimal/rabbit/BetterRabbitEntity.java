package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.rabbit.RabbitDataTypes.*;
import com.lotoi.betteranimal.rabbit.block.HayBeddingBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitBlocks;
import com.lotoi.betteranimal.rabbit.block.RabbitHouseBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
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
import net.minecraft.world.level.block.state.BlockState;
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
    private String fatherColorId = CoatColor.GRAY.getId();
    private float maxPregnancyStress = 0.0f;
    private int breedCooldownSeconds = 0;

    private int secondTicker = 0;
    private int idleActionTimer = 0;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.better_rabbit.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.better_rabbit.walk");
    private static final RawAnimation ANIM_SCRATCH_EAR = RawAnimation.begin().thenPlay("animation.better_rabbit.scratch_ear");
    private static final RawAnimation ANIM_WASH_FACE = RawAnimation.begin().thenPlay("animation.better_rabbit.wash_face");
    private static final RawAnimation ANIM_WAG_TAIL = RawAnimation.begin().thenPlay("animation.better_rabbit.wag_tail");
    private static final RawAnimation ANIM_REST_SIDE = RawAnimation.begin().thenPlayAndHold("animation.better_rabbit.rest_side");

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

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.45D));

        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.25D, 1.4D,
                entity -> Float.compare(this.getBonding(), 25.0f) == -1 && !entity.isShiftKeyDown()));

        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.35D, 1.5D));
        this.goalSelector.addGoal(4, new RabbitCareGoals.HideInHouseGoal(this, 1.15D, 8));
        this.goalSelector.addGoal(5, new GuardNestGoal(this, 1.05D));
        this.goalSelector.addGoal(6, new FollowMotherGoal(this, 1.15D));
        this.goalSelector.addGoal(7, new RabbitCareGoals.EatFromFeederGoal(this, 1.05D, 8));
        this.goalSelector.addGoal(8, new RabbitCareGoals.DrinkFromWatererGoal(this, 1.05D, 8));

        this.goalSelector.addGoal(9, new TemptGoal(this, 1.05D,
                Ingredient.of(Items.CARROT, Items.GOLDEN_CARROT, Items.DANDELION, Items.WHEAT, Items.APPLE), false));

        this.goalSelector.addGoal(10, new ApproachBondedPlayerGoal(this, 1.05D));
        this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.95D) {
            @Override
            public boolean canUse() {
                if (BetterRabbitEntity.this.entityData.get(DATA_IDLE_ACTION) == 4 && Float.compare(BetterRabbitEntity.this.getStress(), 25.0f) == -1) {
                    return false;
                }
                return super.canUse();
            }
        });
        this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(13, new RandomLookAroundGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);

        boolean isSnowy = level.getBiome(this.blockPosition()).is(BiomeTags.SPAWNS_SNOW_FOXES);
        Species species = this.getSpecies();

        this.setCoatColor(CoatColor.getRandomForSpecies(species, isSnowy, this.random));
        this.setTemperament(Temperament.getRandom(this.random));
        this.setGender(Gender.getRandom(this.random));

        int lifespan = 27000 + this.random.nextInt(9001);
        this.setMaxLifespanSeconds(lifespan);

        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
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
secondTicker++;
if (secondTicker >= 20) {
secondTicker = 0;
onRealSecondPassed();
}
boolean isMovingNow = !this.getNavigation().isDone() || Double.compare(this.getDeltaMovement().horizontalDistanceSqr(), 0.002D) == 1;
if (isMovingNow || Float.compare(this.getStress(), 25.0f) != -1 || this.isPassenger()) {
if (this.entityData.get(DATA_IDLE_ACTION) == 4) {
this.entityData.set(DATA_IDLE_ACTION, 0);
this.idleActionTimer = 0;
}
}
if (idleActionTimer > 0) {
idleActionTimer--;
if (idleActionTimer == 0) {
this.entityData.set(DATA_IDLE_ACTION, 0);
}
} else if (!isMovingNow && !this.isPassenger()) {
if (Float.compare(this.getStress(), 25.0f) == -1 && this.random.nextInt(45) == 0) {
if (this.random.nextInt(4) != 0) {
this.entityData.set(DATA_IDLE_ACTION, 4);
this.idleActionTimer = 1800 + this.random.nextInt(1800);
} else {
int action = 1 + this.random.nextInt(3);
this.entityData.set(DATA_IDLE_ACTION, action);
this.idleActionTimer = 55;
}
} else if (this.random.nextInt(180) == 0) {
int action = 1 + this.random.nextInt(3);
this.entityData.set(DATA_IDLE_ACTION, action);
this.idleActionTimer = 55;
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
this.setHunger(Math.max(0.0f, this.getHunger() - 0.04f));
this.setThirst(Math.max(0.0f, this.getThirst() - 0.05f));
updateStressAndEnvironment();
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

    private void updateStressAndEnvironment() {
        float stressDelta = -0.15f;

        if (isCrampedFast()) {
            stressDelta += 0.35f;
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

        if (this.level().isThundering() && this.level().canSeeSky(this.blockPosition())) {
            stressDelta += 0.4f;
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
        if (this.bondedPlayerUUID != null) {
            tag.putUUID("BondedPlayer", this.bondedPlayerUUID);
        }
        if (this.motherUUID != null) {
            tag.putUUID("MotherUUID", this.motherUUID);
        }
        if (this.activeNestPos != null) {
            tag.putLong("ActiveNestPos", this.activeNestPos.asLong());
        }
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
if (tag.hasUUID("BondedPlayer")) this.bondedPlayerUUID = tag.getUUID("BondedPlayer");
if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
if (tag.contains("ActiveNestPos")) this.activeNestPos = BlockPos.of(tag.getLong("ActiveNestPos"));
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
if (state.isMoving()) {
return state.setAndContinue(ANIM_WALK);
}
int action = this.entityData.get(DATA_IDLE_ACTION);
if (action == 1) return state.setAndContinue(ANIM_SCRATCH_EAR);
if (action == 2) return state.setAndContinue(ANIM_WASH_FACE);
if (action == 3) return state.setAndContinue(ANIM_WAG_TAIL);
if (action == 4) return state.setAndContinue(ANIM_REST_SIDE);
return state.setAndContinue(ANIM_IDLE);
}));
}
@Override
public AnimatableInstanceCache getAnimatableInstanceCache() {
return this.cache;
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
