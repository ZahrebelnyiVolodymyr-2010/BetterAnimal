package com.lotoi.betteranimal.rabbit.block;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.*;
import com.lotoi.betteranimal.rabbit.RabbitRegistry;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class RabbitNestBlockEntity extends BlockEntity {
    public static final int MAX_INCUBATION_TICKS = 18000; // 15 реальных минут

    private int ticksPassed = 0;
    private int kitsCount = 4;
    private final float[] kitHealth = new float[8];
    private final boolean[] kitAlive = new boolean[8];

    private String speciesId = Species.EUROPEAN.getId();
    private String motherColorId = CoatColor.GRAY.getId();
    private String fatherColorId = CoatColor.GRAY.getId();
    private UUID motherUUID = null;

    public RabbitNestBlockEntity(BlockPos pos, BlockState state) {
        super(RabbitBlockEntities.RABBIT_NEST.get(), pos, state);
        for (int i = 0; i < 8; i++) {
            kitHealth[i] = 75.0f;
            kitAlive[i] = i < 4;
        }
    }

    public void setupLitter(BetterRabbitEntity mother, int kitsCount, Species species, CoatColor fatherColor) {
        this.motherUUID = mother.getUUID();
        this.kitsCount = Math.max(1, Math.min(8, kitsCount));
        this.speciesId = species.getId();
        this.motherColorId = mother.getCoatColor().getId();
        this.fatherColorId = fatherColor.getId();
        this.ticksPassed = 0;

        for (int i = 0; i < 8; i++) {
            if (i < this.kitsCount) {
                this.kitAlive[i] = true;
                this.kitHealth[i] = 70.0f + (mother.getRandom().nextFloat() * 15.0f);
            } else {
                this.kitAlive[i] = false;
                this.kitHealth[i] = 0.0f;
            }
        }
        syncAndUpdateVisuals();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RabbitNestBlockEntity be) {
        if (level.isClientSide) return;

        be.ticksPassed++;

        if (be.ticksPassed % 20 == 0 && level instanceof ServerLevel serverLevel) {
            boolean motherNear = be.isMotherNear(serverLevel, pos);
            boolean changed = false;
            int aliveCount = 0;

            for (int i = 0; i < be.kitsCount; i++) {
                if (!be.kitAlive[i]) continue;

                // Маленький шанс гибели до рождения (около 4% за все 15 минут)
                if (serverLevel.random.nextInt(22000) == 0) {
                    be.kitAlive[i] = false;
                    be.kitHealth[i] = 0.0f;
                    changed = true;
                    continue;
                }

                if (motherNear) {
                    be.kitHealth[i] = Math.min(100.0f, be.kitHealth[i] + 0.35f);
                } else {
                    be.kitHealth[i] = Math.max(0.0f, be.kitHealth[i] - 0.14f);
                }

                if (Float.compare(be.kitHealth[i], 0.0f) <= 0) {
                    be.kitAlive[i] = false;
                    changed = true;
                } else {
                    aliveCount++;
                }
            }

            if (aliveCount == 0) {
                level.setBlock(pos, RabbitBlocks.HAY_BEDDING.get().defaultBlockState().setValue(HayBeddingBlock.DIRTINESS, 2), 3);
                return;
            }

            if (changed || be.ticksPassed % 40 == 0) {
                be.syncAndUpdateVisuals();
            }
        }

        if (be.ticksPassed >= MAX_INCUBATION_TICKS) {
            be.spawnKitsAndReplace((ServerLevel) level, pos);
        }
    }

    private boolean isMotherNear(ServerLevel level, BlockPos pos) {
        if (this.motherUUID != null) {
            Entity mom = level.getEntity(this.motherUUID);
            if (mom instanceof BetterRabbitEntity rabbit && rabbit.isAlive()) {
                return rabbit.blockPosition().distSqr(pos) <= 12.25D;
            }
        }
        var females = level.getEntitiesOfClass(BetterRabbitEntity.class,
                this.getRenderBoundingBox().inflate(3.5D),
                r -> r.isAlive() && !r.isBaby() && r.getGender() == Gender.FEMALE);
        return !females.isEmpty();
    }

    private void syncAndUpdateVisuals() {
        this.setChanged();
        if (this.level != null) {
            int alive = getAliveCount();
            int visualKits = Math.min(4, alive);
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof RabbitNestBlock && state.getValue(RabbitNestBlock.KITS) != visualKits) {
                this.level.setBlock(this.worldPosition, state.setValue(RabbitNestBlock.KITS, visualKits), 3);
            }
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    private void spawnKitsAndReplace(ServerLevel level, BlockPos pos) {
        Species species = Species.byId(this.speciesId);
        CoatColor motherColor = CoatColor.byId(this.motherColorId);
        CoatColor fatherColor = CoatColor.byId(this.fatherColorId);

        EntityType<BetterRabbitEntity> type = RabbitRegistry.EUROPEAN_RABBIT.get();
        if (species == Species.GIANT) type = RabbitRegistry.GIANT_RABBIT.get();
        else if (species == Species.HARE) type = RabbitRegistry.HARE.get();

        int spawned = 0;
        for (int i = 0; i < this.kitsCount; i++) {
            if (!this.kitAlive[i]) continue;
            BetterRabbitEntity baby = type.create(level);
            if (baby != null) {
                baby.setSpecies(species);
                baby.setAgeSeconds(0);
                baby.setMaxLifespanSeconds(27000 + level.random.nextInt(9001));
                baby.setTemperament(Temperament.getRandom(level.random));
                baby.setGender(Gender.getRandom(level.random));
                baby.setCoatColor(CoatColor.inheritColor(species, motherColor, fatherColor, level.random));
                if (this.motherUUID != null) {
                    baby.setMotherUUID(this.motherUUID);
                }

                double ox = (level.random.nextDouble() - 0.5) * 0.7;
                double oz = (level.random.nextDouble() - 0.5) * 0.7;
                baby.moveTo(pos.getX() + 0.5 + ox, pos.getY() + 0.25, pos.getZ() + 0.5 + oz, level.random.nextFloat() * 360F, 0F);
                level.addFreshEntity(baby);
                spawned++;
            }
        }

        if (spawned > 0) {
            level.playSound(null, pos, SoundEvents.RABBIT_AMBIENT, SoundSource.NEUTRAL, 1.0F, 1.5F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 10, 0.35, 0.25, 0.35, 0.05);
        }
        level.setBlock(pos, RabbitBlocks.HAY_BEDDING.get().defaultBlockState(), 3);
    }

    public int getKitsCount() { return this.kitsCount; }
    public float getKitHealth(int index) { return (index >= 0 && index < 8) ? this.kitHealth[index] : 0.0f; }
    public boolean isKitAlive(int index) { return (index >= 0 && index < 8) && this.kitAlive[index]; }
    public int getTicksPassed() { return this.ticksPassed; }

    public int getAliveCount() {
        int c = 0;
        for (int i = 0; i < this.kitsCount; i++) {
            if (this.kitAlive[i]) c++;
        }
        return c;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("TicksPassed", this.ticksPassed);
        tag.putInt("KitsCount", this.kitsCount);
        tag.putString("Species", this.speciesId);
        tag.putString("MotherColor", this.motherColorId);
        tag.putString("FatherColor", this.fatherColorId);
        for (int i = 0; i < 8; i++) {
            tag.putFloat("KitHealth_" + i, this.kitHealth[i]);
            tag.putBoolean("KitAlive_" + i, this.kitAlive[i]);
        }
        if (this.motherUUID != null) {
            tag.putUUID("MotherUUID", this.motherUUID);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.ticksPassed = tag.getInt("TicksPassed");
        if (tag.contains("KitsCount")) this.kitsCount = Math.max(1, Math.min(8, tag.getInt("KitsCount")));
        if (tag.contains("Species")) this.speciesId = tag.getString("Species");
        if (tag.contains("MotherColor")) this.motherColorId = tag.getString("MotherColor");
        if (tag.contains("FatherColor")) this.fatherColorId = tag.getString("FatherColor");
        for (int i = 0; i < 8; i++) {
            if (tag.contains("KitHealth_" + i)) this.kitHealth[i] = tag.getFloat("KitHealth_" + i);
            if (tag.contains("KitAlive_" + i)) this.kitAlive[i] = tag.getBoolean("KitAlive_" + i);
        }
        if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
