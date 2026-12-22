package com.lotoi.betteranimal.rabbit.block;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class RabbitCageBlockEntity extends BlockEntity {
    private int foodLevel = 0;
    private int waterLevel = 0;
    private int beddingDirtiness = 0;
    private int tickCounter = 0;

    public RabbitCageBlockEntity(BlockPos pos, BlockState state) {
        super(RabbitBlocks.RABBIT_CAGE_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RabbitCageBlockEntity be) {
        if (level.isClientSide) return;

        be.tickCounter++;
        if (be.tickCounter < 20) return;
        be.tickCounter = 0;

        if (!(state.getBlock() instanceof RabbitCageBlock cageBlock)) return;
        int capacity = cageBlock.getCapacity();
        boolean hasBedding = state.getValue(RabbitCageBlock.HAS_BEDDING);

        List<BetterRabbitEntity> inside = level.getEntitiesOfClass(BetterRabbitEntity.class, new AABB(pos).inflate(0.2D, 0.5D, 0.2D));

        if (inside.size() > capacity) {
            for (BetterRabbitEntity r : inside) {
                r.addStress(1.2f);
            }
        }

        for (BetterRabbitEntity r : inside) {
            if (be.foodLevel > 0 && Float.compare(r.getHunger(), 75.0f) < 0) {
                be.foodLevel--;
                r.setHunger(Math.min(100.0f, r.getHunger() + 25.0f));
                be.setChanged();
            }
            if (be.waterLevel > 0 && Float.compare(r.getThirst(), 75.0f) < 0) {
                be.waterLevel--;
                r.setThirst(Math.min(100.0f, r.getThirst() + 30.0f));
                be.setChanged();
            }

            if (hasBedding) {
                if (be.beddingDirtiness < 2) {
                    r.setStress(Math.max(0.0f, r.getStress() - 0.5f));
                } else {
                    r.addStress(0.4f);
                }
            } else {
                r.addStress(0.25f);
            }
        }

        if (hasBedding && !inside.isEmpty() && be.beddingDirtiness < 3 && level.random.nextInt(180) == 0) {
            be.beddingDirtiness++;
            level.setBlock(pos, state.setValue(RabbitCageBlock.DIRTINESS, be.beddingDirtiness), 3);
            be.setChanged();
        }
    }

    public int getFoodLevel() { return this.foodLevel; }
    public void addFood(int amount) {
        this.foodLevel = Math.min(12, this.foodLevel + amount);
        this.setChanged();
    }

    public int getWaterLevel() { return this.waterLevel; }
    public void addWater(int amount) {
        this.waterLevel = Math.min(12, this.waterLevel + amount);
        this.setChanged();
    }

    public int getBeddingDirtiness() { return this.beddingDirtiness; }
    public void resetBeddingDirtiness() {
        this.beddingDirtiness = 0;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("FoodLevel", this.foodLevel);
        tag.putInt("WaterLevel", this.waterLevel);
        tag.putInt("BeddingDirtiness", this.beddingDirtiness);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.foodLevel = tag.getInt("FoodLevel");
        this.waterLevel = tag.getInt("WaterLevel");
        this.beddingDirtiness = tag.getInt("BeddingDirtiness");
    }
}
