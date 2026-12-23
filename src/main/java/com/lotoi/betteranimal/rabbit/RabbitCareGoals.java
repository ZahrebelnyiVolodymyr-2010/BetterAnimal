package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.rabbit.block.FeederBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitHouseBlock;
import com.lotoi.betteranimal.rabbit.block.WatererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

public class RabbitCareGoals {

    public static class EatFromFeederGoal extends MoveToBlockGoal {
        private final BetterRabbitEntity rabbit;

        public EatFromFeederGoal(BetterRabbitEntity rabbit, double speedModifier, int searchRange) {
            super(rabbit, speedModifier, searchRange, 3);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            if (Float.compare(this.rabbit.getHunger(), 70.0f) != -1) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return Float.compare(this.rabbit.getHunger(), 95.0f) == -1 && super.canContinueToUse();
        }

        @Override
        protected int nextStartTick(net.minecraft.world.entity.PathfinderMob mob) {
            return 40 + mob.getRandom().nextInt(40);
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof FeederBlock && state.getValue(FeederBlock.LEVEL) > 0;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget() && !this.rabbit.level().isClientSide) {
                BlockState state = this.rabbit.level().getBlockState(this.blockPos);
                if (state.getBlock() instanceof FeederBlock) {
                    int food = state.getValue(FeederBlock.LEVEL);
                    if (food > 0) {
                        this.rabbit.level().setBlock(this.blockPos, state.setValue(FeederBlock.LEVEL, food - 1), 3);
                        this.rabbit.setHunger(Math.min(100.0f, this.rabbit.getHunger() + 25.0f));
                        this.rabbit.playSound(SoundEvents.GENERIC_EAT, 0.8F, 1.1F);
                    }
                }
            }
        }
    }

    public static class DrinkFromWatererGoal extends MoveToBlockGoal {
        private final BetterRabbitEntity rabbit;

        public DrinkFromWatererGoal(BetterRabbitEntity rabbit, double speedModifier, int searchRange) {
            super(rabbit, speedModifier, searchRange, 3);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            if (Float.compare(this.rabbit.getThirst(), 70.0f) != -1) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return Float.compare(this.rabbit.getThirst(), 95.0f) == -1 && super.canContinueToUse();
        }

        @Override
        protected int nextStartTick(net.minecraft.world.entity.PathfinderMob mob) {
            return 40 + mob.getRandom().nextInt(40);
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof WatererBlock && state.getValue(WatererBlock.LEVEL) > 0;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget() && !this.rabbit.level().isClientSide) {
                BlockState state = this.rabbit.level().getBlockState(this.blockPos);
                if (state.getBlock() instanceof WatererBlock) {
                    int water = state.getValue(WatererBlock.LEVEL);
                    if (water > 0) {
                        this.rabbit.level().setBlock(this.blockPos, state.setValue(WatererBlock.LEVEL, water - 1), 3);
                        this.rabbit.setThirst(Math.min(100.0f, this.rabbit.getThirst() + 30.0f));
                        this.rabbit.playSound(SoundEvents.GENERIC_DRINK, 0.8F, 1.1F);
                    }
                }
            }
        }
    }

    public static class HideInHouseGoal extends MoveToBlockGoal {
        private final BetterRabbitEntity rabbit;

        public HideInHouseGoal(BetterRabbitEntity rabbit, double speedModifier, int searchRange) {
            super(rabbit, speedModifier, searchRange, 3);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            boolean needsShelter = Float.compare(this.rabbit.getStress(), 25.0f) == 1 || this.rabbit.level().isNight();
            return needsShelter && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            boolean needsShelter = Float.compare(this.rabbit.getStress(), 5.0f) == 1 || this.rabbit.level().isNight();
            return needsShelter && super.canContinueToUse();
        }

        @Override
        protected int nextStartTick(net.minecraft.world.entity.PathfinderMob mob) {
            return 50 + mob.getRandom().nextInt(50);
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            return level.getBlockState(pos).getBlock() instanceof RabbitHouseBlock;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget() && !this.rabbit.level().isClientSide) {
                this.rabbit.setStress(Math.max(0.0f, this.rabbit.getStress() - 0.5f));
            }
        }
    }
}
