package com.lotoi.betteranimal.rabbit;

import com.lotoi.betteranimal.rabbit.block.FeederBlock;
import com.lotoi.betteranimal.rabbit.block.RabbitHouseBlock;
import com.lotoi.betteranimal.rabbit.block.WatererBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class RabbitCareGoals {

    public static class EatFromFeederGoal extends MoveToBlockGoal {
        private final BetterRabbitEntity rabbit;
        private int eatTicks = 0;

        public EatFromFeederGoal(BetterRabbitEntity rabbit, double speedModifier, int searchRange) {
            super(rabbit, speedModifier, searchRange, 3);
            this.rabbit = rabbit;
        }

        @Override
        public double acceptedDistance() {
            return 1.65D;
        }

        @Override
        public boolean canUse() {
            if (Float.compare(this.rabbit.getHunger(), 80.0f) != -1) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return Float.compare(this.rabbit.getHunger(), 95.0f) == -1 && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            this.eatTicks = 0;
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return 10;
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
                this.rabbit.getNavigation().stop();
                this.rabbit.getLookControl().setLookAt(this.blockPos.getX() + 0.5, this.blockPos.getY() + 0.25, this.blockPos.getZ() + 0.5);
                this.rabbit.triggerAction(6, 10);
                this.eatTicks++;

                if (this.eatTicks % 5 == 0 && this.rabbit.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.CARROT)),
                            this.blockPos.getX() + 0.5, this.blockPos.getY() + 0.35, this.blockPos.getZ() + 0.5,
                            4, 0.12, 0.08, 0.12, 0.03
                    );
                }

                if (this.eatTicks >= 30) {
                    this.eatTicks = 0;
                    BlockState state = this.rabbit.level().getBlockState(this.blockPos);
                    if (state.getBlock() instanceof FeederBlock) {
                        int food = state.getValue(FeederBlock.LEVEL);
                        if (food > 0) {
                            this.rabbit.level().setBlock(this.blockPos, state.setValue(FeederBlock.LEVEL, food - 1), 3);
                            this.rabbit.setHunger(Math.min(100.0f, this.rabbit.getHunger() + 25.0f));
                            this.rabbit.playSound(SoundEvents.GENERIC_EAT, 0.85F, 1.15F);
                        }
                    }
                }
            }
        }
    }

    public static class DrinkFromWatererGoal extends MoveToBlockGoal {
        private final BetterRabbitEntity rabbit;
        private int drinkTicks = 0;

        public DrinkFromWatererGoal(BetterRabbitEntity rabbit, double speedModifier, int searchRange) {
            super(rabbit, speedModifier, searchRange, 3);
            this.rabbit = rabbit;
        }

        @Override
        public double acceptedDistance() {
            return 1.65D;
        }

        @Override
        public boolean canUse() {
            if (Float.compare(this.rabbit.getThirst(), 80.0f) != -1) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return Float.compare(this.rabbit.getThirst(), 95.0f) == -1 && super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            this.drinkTicks = 0;
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return 10;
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
                this.rabbit.getNavigation().stop();
                this.rabbit.getLookControl().setLookAt(this.blockPos.getX() + 0.5, this.blockPos.getY() + 0.25, this.blockPos.getZ() + 0.5);
                this.rabbit.triggerAction(6, 10);
                this.drinkTicks++;

                if (this.drinkTicks % 5 == 0 && this.rabbit.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.SPLASH,
                            this.blockPos.getX() + 0.5, this.blockPos.getY() + 0.35, this.blockPos.getZ() + 0.5,
                            5, 0.12, 0.08, 0.12, 0.04
                    );
                }

                if (this.drinkTicks >= 30) {
                    this.drinkTicks = 0;
                    BlockState state = this.rabbit.level().getBlockState(this.blockPos);
                    if (state.getBlock() instanceof WatererBlock) {
                        int water = state.getValue(WatererBlock.LEVEL);
                        if (water > 0) {
                            this.rabbit.level().setBlock(this.blockPos, state.setValue(WatererBlock.LEVEL, water - 1), 3);
                            this.rabbit.setThirst(Math.min(100.0f, this.rabbit.getThirst() + 30.0f));
                            this.rabbit.playSound(SoundEvents.GENERIC_DRINK, 0.85F, 1.15F);
                        }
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
        public double acceptedDistance() {
            return 1.0D;
        }

        private boolean isHungryOrThirsty() {
            return Float.compare(this.rabbit.getHunger(), 50.0f) == -1 || Float.compare(this.rabbit.getThirst(), 50.0f) == -1;
        }

        private boolean needsShelterNow() {
            if (isHungryOrThirsty()) return false;
            boolean badWeather = this.rabbit.level().isRaining() && this.rabbit.level().canSeeSky(this.rabbit.blockPosition());
            return Float.compare(this.rabbit.getStress(), 25.0f) == 1 || this.rabbit.level().isNight() || badWeather;
        }

        @Override
        public boolean canUse() {
            return needsShelterNow() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (isHungryOrThirsty()) return false;
            boolean badWeather = this.rabbit.level().isRaining() && this.rabbit.level().canSeeSky(this.rabbit.blockPosition());
            boolean stillNeeds = Float.compare(this.rabbit.getStress(), 5.0f) == 1 || this.rabbit.level().isNight() || badWeather;
            return stillNeeds && isHouseFreeForRabbit(this.blockPos) && super.canContinueToUse();
        }

        @Override
        protected int nextStartTick(PathfinderMob mob) {
            return 35 + mob.getRandom().nextInt(35);
        }

        private boolean isHouseFreeForRabbit(BlockPos pos) {
            AABB checkBox = new AABB(pos).inflate(1.1D);
            var occupants = this.rabbit.level().getEntitiesOfClass(BetterRabbitEntity.class, checkBox,
                    other -> other != this.rabbit && other.isAlive());
            return occupants.isEmpty();
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            if (!(level.getBlockState(pos).getBlock() instanceof RabbitHouseBlock)) return false;
            return isHouseFreeForRabbit(pos);
        }

        @Override
        public void tick() {
            super.tick();
            if (this.isReachedTarget() && !this.rabbit.level().isClientSide) {
                this.rabbit.getNavigation().stop();
                this.rabbit.setStress(Math.max(0.0f, this.rabbit.getStress() - 0.5f));
            }
        }
    }
}
