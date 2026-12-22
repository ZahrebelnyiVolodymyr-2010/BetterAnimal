package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.rabbit.RabbitDataTypes.*;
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
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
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

    @Nullable
    private UUID bondedPlayerUUID = null;
    private int secondTicker = 0;
    private int idleActionTimer = 0;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.better_rabbit.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("animation.better_rabbit.walk");
    private static final RawAnimation ANIM_SCRATCH_EAR = RawAnimation.begin().thenPlay("animation.better_rabbit.scratch_ear");
    private static final RawAnimation ANIM_WASH_FACE = RawAnimation.begin().thenPlay("animation.better_rabbit.wash_face");
    private static final RawAnimation ANIM_WAG_TAIL = RawAnimation.begin().thenPlay("animation.better_rabbit.wag_tail");

    public BetterRabbitEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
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
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));

        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.35D, 1.6D,
                entity -> this.getBonding() < 25.0f));

        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Monster.class, 10.0F, 1.4D, 1.7D));

        this.goalSelector.addGoal(4, new TemptGoal(this, 1.05D,
                Ingredient.of(Items.CARROT, Items.GOLDEN_CARROT, Items.DANDELION, Items.WHEAT, Items.APPLE), false));

        this.goalSelector.addGoal(5, new ApproachBondedPlayerGoal(this, 1.1D));

        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F) {
            @Override
            public boolean canUse() {
                float bond = BetterRabbitEntity.this.getBonding();
                return bond >= 25.0f && bond < 50.0f && super.canUse();
            }
        });

        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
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
            this.setAgeSeconds(0);
        }

        if (species == Species.GIANT) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(12.0D);
            this.setHealth(12.0F);
        } else if (species == Species.HARE) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.36D);
        }

        return data;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            secondTicker++;
            if (secondTicker >= 20) {
                secondTicker = 0;
                onRealSecondPassed();
            }

            if (idleActionTimer > 0) {
                idleActionTimer--;
                if (idleActionTimer == 0) {
                    this.entityData.set(DATA_IDLE_ACTION, 0);
                }
            } else if (this.getDeltaMovement().horizontalDistanceSqr() = this.getMaxLifespanSeconds()) {
            this.dieFromOldAge();
            return;
        }

        this.setHunger(Math.max(0.0f, this.getHunger() - 0.04f));
        this.setThirst(Math.max(0.0f, this.getThirst() - 0.05f));

        updateStressAndEnvironment();

        Player nearestPlayer = this.level().getNearestPlayer(this, 6.0D);
        if (nearestPlayer != null && this.getStress() < 50.0f) {
            float mult = this.getTemperament().getBondingMultiplier();
            float gain = 0.025f * mult;
            if (this.isBaby()) {
                gain *= 2.5f;
            }
            this.setBonding(Math.min(100.0f, this.getBonding() + gain));
            if (this.getBonding() >= 50.0f) {
                this.bondedPlayerUUID = nearestPlayer.getUUID();
            }
        }
    }
          private void updateStressAndEnvironment() {
        float stressDelta = -0.15f;

        if (this.level().isThundering() && this.level().canSeeSky(this.blockPosition())) {
            stressDelta += 0.4f;
        }

        List<LivingEntity> nearby = this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(7.0D),
                e -> e != this && !(e instanceof Player) && !(e instanceof BetterRabbitEntity));

        for (LivingEntity entity : nearby) {
            if (entity instanceof Monster || entity.getBbWidth() > 0.9F || entity.getBbHeight() > 1.2F) {
                stressDelta += 0.5f;
                break;
            }
        }

        List<BetterRabbitEntity> neighbors = this.level().getEntitiesOfClass(BetterRabbitEntity.class,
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

        if (this.getHunger() (this, "controller", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            int action = this.entityData.get(DATA_IDLE_ACTION);
            if (action == 1) return state.setAndContinue(ANIM_SCRATCH_EAR);
            if (action == 2) return state.setAndContinue(ANIM_WASH_FACE);
            if (action == 3) return state.setAndContinue(ANIM_WAG_TAIL);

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
        }

        @Override
        public boolean canUse() {
            if (this.rabbit.getBonding() < 100.0f || this.rabbit.getStress() > 40.0f) return false;
            if (this.rabbit.bondedPlayerUUID == null) return false;

            Player player = this.rabbit.level().getPlayerByUUID(this.rabbit.bondedPlayerUUID);
            if (player == null || player.distanceToSqr(this.rabbit) > 144.0D || player.distanceToSqr(this.rabbit) < 4.0D) {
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
&& this.rabbit.distanceToSqr(this.targetPlayer) > 3.0D
&& !this.rabbit.getNavigation().isDone();
}
}
}

