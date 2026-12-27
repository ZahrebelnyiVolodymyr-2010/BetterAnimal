package com.lotoi.betteranimal.goose.block;

import com.lotoi.betteranimal.climate.ClimateManager;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.*;
import com.lotoi.betteranimal.goose.GooseRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class GooseNestBlockEntity extends BlockEntity {
    public static final int MAX_EGGS = 20;

    private int eggCount = 0;
    private final int[] eggTicks = new int[MAX_EGGS];
    private final int[] eggTargetTicks = new int[MAX_EGGS];
    private final float[] eggWarmth = new float[MAX_EGGS];
    private final boolean[] eggAlive = new boolean[MAX_EGGS];
    private final boolean[] eggRotten = new boolean[MAX_EGGS];

    private String motherColorId = GooseColor.GRAY.getId();
    private String fatherColorId = GooseColor.GRAY.getId();
    private UUID motherUUID = null;
    private UUID fatherUUID = null;
    private boolean sleepingNest = false;

    public GooseNestBlockEntity(BlockPos pos, BlockState state) {
        super(GooseBlocks.GOOSE_NEST_BE.get(), pos, state);
    }

    public boolean isSleepingNest() {
        return this.sleepingNest;
    }

    public void setSleepingNest(boolean sleeping) {
        this.sleepingNest = sleeping;
        sync();
    }

    public void bindMother(FarmGooseEntity mother) {
        this.motherUUID = mother.getUUID();
        this.motherColorId = mother.getGooseColor().getId();
        sync();
    }

    public boolean addFertilizedEgg(FarmGooseEntity mother, GooseColor fatherColor, @Nullable UUID fatherId) {
        if (this.eggCount >= MAX_EGGS) return false;
        int idx = this.eggCount;
        this.eggCount++;
        this.motherUUID = mother.getUUID();
        this.motherColorId = mother.getGooseColor().getId();
        this.fatherColorId = fatherColor.getId();
        if (fatherId != null) this.fatherUUID = fatherId;

        int incubationDays = 28 + mother.getRandom().nextInt(7); // 28 - 34 дня
        this.eggTicks[idx] = 0;
        this.eggTargetTicks[idx] = (int) (incubationDays * ClimateManager.TICKS_PER_DAY);
        this.eggWarmth[idx] = 85.0f;
        this.eggAlive[idx] = true;
        this.eggRotten[idx] = false;
        this.sleepingNest = false;
        sync();
        return true;
    }

    public void discardRottenEggs() {
        int write = 0;
        for (int read = 0; read < this.eggCount; read++) {
            if (!this.eggRotten[read] && this.eggAlive[read]) {
                this.eggTicks[write] = this.eggTicks[read];
                this.eggTargetTicks[write] = this.eggTargetTicks[read];
                this.eggWarmth[write] = this.eggWarmth[read];
                this.eggAlive[write] = this.eggAlive[read];
                this.eggRotten[write] = false;
                write++;
            }
        }
        for (int i = write; i < MAX_EGGS; i++) {
            this.eggTicks[i] = 0;
            this.eggTargetTicks[i] = 0;
            this.eggWarmth[i] = 0.0f;
            this.eggAlive[i] = false;
            this.eggRotten[i] = false;
        }
        this.eggCount = write;
        sync();
    }

    public boolean hasRottenEggs() {
        for (int i = 0; i < this.eggCount; i++) {
            if (this.eggRotten[i] || !this.eggAlive[i]) return true;
        }
        return false;
    }

    public boolean forceHatchNow(ServerLevel level) {
        if (this.eggCount <= 0) return false;
        boolean any = false;
        for (int i = 0; i < this.eggCount; i++) {
            if (this.eggAlive[i] && !this.eggRotten[i]) {
                spawnGosling(level, this.worldPosition);
                any = true;
            }
        }
        this.eggCount = 0;
        for (int i = 0; i < MAX_EGGS; i++) {
            this.eggAlive[i] = false;
            this.eggRotten[i] = false;
        }
        sync();
        return any;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GooseNestBlockEntity be) {
        if (level.isClientSide || be.eggCount <= 0) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean motherSitting = be.isMotherSitting(serverLevel, pos);
        boolean changed = false;
        boolean hatchedAny = false;

        for (int i = 0; i < be.eggCount; i++) {
            if (!be.eggAlive[i] || be.eggRotten[i]) continue;

            be.eggTicks[i]++;

            if (be.eggTicks[i] % 20 == 0) {
                if (serverLevel.random.nextInt(90000) == 0) {
                    be.eggAlive[i] = false;
                    be.eggRotten[i] = true;
                    changed = true;
                    continue;
                }

                if (motherSitting) {
                    be.eggWarmth[i] = Math.min(100.0f, be.eggWarmth[i] + 0.45f);
                } else {
                    be.eggWarmth[i] = Math.max(0.0f, be.eggWarmth[i] - 0.12f);
                }

                if (Float.compare(be.eggWarmth[i], 0.0f) <= 0) {
                    be.eggAlive[i] = false;
                    be.eggRotten[i] = true;
                    changed = true;
                    continue;
                }
            }

            if (be.eggTicks[i] >= be.eggTargetTicks[i]) {
                be.spawnGosling(serverLevel, pos);
                be.eggAlive[i] = false;
                hatchedAny = true;
                changed = true;
            }
        }

        if (hatchedAny) {
            be.compactAliveEggs();
        }

        if (changed || (level.getGameTime() % 60 == 0)) {
            be.sync();
        }
    }

    private void compactAliveEggs() {
        int write = 0;
        for (int read = 0; read < this.eggCount; read++) {
            if (this.eggAlive[read] || this.eggRotten[read]) {
                this.eggTicks[write] = this.eggTicks[read];
                this.eggTargetTicks[write] = this.eggTargetTicks[read];
                this.eggWarmth[write] = this.eggWarmth[read];
                this.eggAlive[write] = this.eggAlive[read];
                this.eggRotten[write] = this.eggRotten[read];
                write++;
            }
        }
        this.eggCount = write;
    }

    private boolean isMotherSitting(ServerLevel level, BlockPos pos) {
        if (this.motherUUID != null) {
            Entity e = level.getEntity(this.motherUUID);
            if (e instanceof FarmGooseEntity goose && goose.isAlive()) {
                return goose.blockPosition().distSqr(pos) <= 4.0D;
            }
        }
        var females = level.getEntitiesOfClass(FarmGooseEntity.class,
                this.getRenderBoundingBox().inflate(1.5D),
                g -> g.isAlive() && g.getGooseGender() == GooseGender.FEMALE);
        return !females.isEmpty();
    }

    private void spawnGosling(ServerLevel level, BlockPos pos) {
        FarmGooseEntity baby = GooseRegistry.FARM_GOOSE.get().create(level);
        if (baby != null) {
            GooseColor mc = GooseColor.byId(this.motherColorId);
            GooseColor fc = GooseColor.byId(this.fatherColorId);
            baby.setGooseColor(level.random.nextBoolean() ? mc : fc);
            baby.setGooseGender(GooseGender.getRandom(level.random));
            baby.setAgeDays(0);
            baby.setMaxLifespanDays(730 + level.random.nextInt(71));
            if (this.motherUUID != null) {
                baby.setMotherUUID(this.motherUUID);
            }
            double ox = (level.random.nextDouble() - 0.5) * 0.6;
            double oz = (level.random.nextDouble() - 0.5) * 0.6;
            baby.moveTo(pos.getX() + 0.5 + ox, pos.getY() + 0.3, pos.getZ() + 0.5 + oz, level.random.nextFloat() * 360F, 0F);
            level.addFreshEntity(baby);

            level.playSound(null, pos, SoundEvents.CHICKEN_EGG, SoundSource.NEUTRAL, 1.0F, 1.35F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.04);
        }
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) {
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof GooseNestBlock) {
                int visualEggs = Math.min(4, (this.eggCount + 4) / 5);
                if (this.eggCount == 0) visualEggs = 0;
                if (state.getValue(GooseNestBlock.EGGS) != visualEggs) {
                    this.level.setBlock(this.worldPosition, state.setValue(GooseNestBlock.EGGS, visualEggs), 3);
                }
            }
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public int getEggCount() { return this.eggCount; }
    public float getEggWarmth(int idx) { return (idx >= 0 && idx < MAX_EGGS) ? this.eggWarmth[idx] : 0.0f; }
    public boolean isEggAlive(int idx) { return (idx >= 0 && idx < MAX_EGGS) && this.eggAlive[idx]; }
    public boolean isEggRotten(int idx) { return (idx >= 0 && idx < MAX_EGGS) && this.eggRotten[idx]; }
    public int getEggRemainingDays(int idx) {
        if (idx < 0 || idx >= MAX_EGGS) return 0;
        int remTicks = Math.max(0, this.eggTargetTicks[idx] - this.eggTicks[idx]);
return (int) Math.ceil((double) remTicks / (double) ClimateManager.TICKS_PER_DAY);
}
@Nullable
public UUID getMotherUUID() { return this.motherUUID; }
@Nullable
public UUID getFatherUUID() { return this.fatherUUID; }
@Override
protected void saveAdditional(CompoundTag tag) {
super.saveAdditional(tag);
tag.putInt("EggCount", this.eggCount);
tag.putString("MotherColor", this.motherColorId);
tag.putString("FatherColor", this.fatherColorId);
tag.putBoolean("SleepingNest", this.sleepingNest);
for (int i = 0; i < MAX_EGGS; i++) {
tag.putInt("ETicks_" + i, this.eggTicks[i]);
tag.putInt("ETarget_" + i, this.eggTargetTicks[i]);
tag.putFloat("EWarmth_" + i, this.eggWarmth[i]);
tag.putBoolean("EAlive_" + i, this.eggAlive[i]);
tag.putBoolean("ERotten_" + i, this.eggRotten[i]);
}
if (this.motherUUID != null) tag.putUUID("MotherUUID", this.motherUUID);
if (this.fatherUUID != null) tag.putUUID("FatherUUID", this.fatherUUID);
}
@Override
public void load(CompoundTag tag) {
super.load(tag);
this.eggCount = Math.max(0, Math.min(MAX_EGGS, tag.getInt("EggCount")));
if (tag.contains("MotherColor")) this.motherColorId = tag.getString("MotherColor");
if (tag.contains("FatherColor")) this.fatherColorId = tag.getString("FatherColor");
this.sleepingNest = tag.getBoolean("SleepingNest");
for (int i = 0; i < MAX_EGGS; i++) {
this.eggTicks[i] = tag.getInt("ETicks_" + i);
this.eggTargetTicks[i] = tag.getInt("ETarget_" + i);
this.eggWarmth[i] = tag.getFloat("EWarmth_" + i);
this.eggAlive[i] = tag.getBoolean("EAlive_" + i);
this.eggRotten[i] = tag.getBoolean("ERotten_" + i);
}
if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
if (tag.hasUUID("FatherUUID")) this.fatherUUID = tag.getUUID("FatherUUID");
}
@Override
public CompoundTag getUpdateTag() {
CompoundTag tag = new CompoundTag();
saveAdditional(tag);
return tag;
}
@Nullable
@Override
public Packet getUpdatePacket() {
return ClientboundBlockEntityDataPacket.create(this);
}
}
