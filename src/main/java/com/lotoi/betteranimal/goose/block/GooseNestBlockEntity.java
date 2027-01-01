package com.lotoi.betteranimal.goose.block;

import com.lotoi.betteranimal.climate.ClimateManager;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.GooseDataTypes.*;
import com.lotoi.betteranimal.goose.GooseRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GooseNestBlockEntity extends BlockEntity {
    public static final int MAX_EGGS = 4;

    public static class IncubatingEgg {
        public boolean fertilized = true;
        public int ageDays = 0;
        public int incubationDays = 0;
        public boolean rotten = false;
        public GooseColor motherColor = GooseColor.GRAY;
        public GooseColor fatherColor = GooseColor.GRAY;
        @Nullable
        public UUID motherUUID = null;
        @Nullable
        public UUID fatherUUID = null;

        public CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putBoolean("Fertilized", fertilized);
            t.putInt("AgeDays", ageDays);
            t.putInt("IncubationDays", incubationDays);
            t.putBoolean("Rotten", rotten);
            t.putString("MotherColor", motherColor.getId());
            t.putString("FatherColor", fatherColor.getId());
            if (motherUUID != null) t.putUUID("MotherUUID", motherUUID);
            if (fatherUUID != null) t.putUUID("FatherUUID", fatherUUID);
            return t;
        }

        public static IncubatingEgg load(CompoundTag t) {
            IncubatingEgg e = new IncubatingEgg();
            e.fertilized = !t.contains("Fertilized") || t.getBoolean("Fertilized");
            e.ageDays = t.getInt("AgeDays");
            e.incubationDays = t.getInt("IncubationDays");
            e.rotten = t.getBoolean("Rotten");
            e.motherColor = GooseColor.byId(t.getString("MotherColor"));
            e.fatherColor = GooseColor.byId(t.getString("FatherColor"));
            if (t.hasUUID("MotherUUID")) e.motherUUID = t.getUUID("MotherUUID");
            if (t.hasUUID("FatherUUID")) e.fatherUUID = t.getUUID("FatherUUID");
            return e;
        }
    }

    private final List<IncubatingEgg> eggs = new ArrayList<>();
    @Nullable
    private UUID motherUUID = null;
    private boolean sleepingNest = false;
    private int lastDayChecked = -1;

    public GooseNestBlockEntity(BlockPos pos, BlockState state) {
        super(GooseBlocks.GOOSE_NEST_BE.get(), pos, state);
    }

    public int getEggCount() {
        return eggs.size();
    }

    public boolean isSleepingNest() {
        return sleepingNest;
    }

    public void setSleepingNest(boolean sleeping) {
        this.sleepingNest = sleeping;
        setChanged();
    }

    @Nullable
    public UUID getMotherUUID() {
        return motherUUID;
    }

    public void bindMother(FarmGooseEntity mother) {
        this.motherUUID = mother.getUUID();
        setChanged();
    }

    public boolean addFertilizedEgg(FarmGooseEntity mother, GooseColor fatherColor, @Nullable UUID fatherUUID) {
        if (sleepingNest || eggs.size() >= MAX_EGGS) return false;
        this.motherUUID = mother.getUUID();

        IncubatingEgg egg = new IncubatingEgg();
        egg.fertilized = true;
        egg.motherColor = mother.getGooseColor();
        egg.fatherColor = fatherColor;
        egg.motherUUID = mother.getUUID();
        egg.fatherUUID = fatherUUID;
        eggs.add(egg);
        syncBlockState();
        setChanged();
        return true;
    }

    public boolean addUnfertilizedEgg(GooseColor motherColor) {
        if (sleepingNest || eggs.size() >= MAX_EGGS) return false;
        IncubatingEgg egg = new IncubatingEgg();
        egg.fertilized = false;
        egg.motherColor = motherColor;
        egg.fatherColor = motherColor;
        eggs.add(egg);
        syncBlockState();
        setChanged();
        return true;
    }

    public ItemStack takeOneEgg() {
        if (eggs.isEmpty()) return ItemStack.EMPTY;
        eggs.remove(eggs.size() - 1);
        syncBlockState();
        setChanged();
        return new ItemStack(GooseRegistry.GOOSE_EGG.get(), 1);
    }

    public boolean hasRottenEggs() {
        for (IncubatingEgg e : eggs) {
            if (e.rotten) return true;
        }
        return false;
    }

    public void discardRottenEggs() {
        if (eggs.removeIf(e -> e.rotten)) {
            syncBlockState();
            setChanged();
        }
    }

    public List<IncubatingEgg> getEggs() {
        return eggs;
    }
    public boolean isEggAlive(int idx) {
        return idx >= 0 && idx < eggs.size() && !eggs.get(idx).rotten;
    }

    public boolean isEggRotten(int idx) {
        return idx >= 0 && idx < eggs.size() && eggs.get(idx).rotten;
    }

    public float getEggWarmth(int idx) {
        return (idx >= 0 && idx < eggs.size()) ? 1.0F : 0.0F;
    }

    public int getEggRemainingDays(int idx) {
        if (idx < 0 || idx >= eggs.size()) return 0;
        return Math.max(0, 14 - eggs.get(idx).incubationDays);
    }

    public boolean forceHatchNow(ServerLevel serverLevel) {
        if (eggs.isEmpty()) return false;
        for (IncubatingEgg egg : eggs) {
            egg.fertilized = true;
            egg.rotten = false;
            egg.incubationDays = 14;
        }
        FarmGooseEntity gosling = GooseRegistry.FARM_GOOSE.get().create(serverLevel);
        if (gosling != null) {
            IncubatingEgg first = eggs.remove(0);
            gosling.moveTo(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.25, this.worldPosition.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
            gosling.setAgeDays(0);
            gosling.setGooseColor(serverLevel.random.nextBoolean() ? first.motherColor : first.fatherColor);
            gosling.setGooseGender(GooseGender.getRandom(serverLevel.random));
            gosling.setMaxLifespanDays(730 + serverLevel.random.nextInt(71));
            UUID momId = first.motherUUID != null ? first.motherUUID : this.motherUUID;
            if (momId == null) {
                var nearbyFemales = serverLevel.getEntitiesOfClass(FarmGooseEntity.class,
                        new net.minecraft.world.phys.AABB(this.worldPosition).inflate(8.0D),
                        g -> g.getGooseGender() == GooseGender.FEMALE && g.getStage().getId() >= 4);
                if (!nearbyFemales.isEmpty()) {
                    momId = nearbyFemales.get(0).getUUID();
                }
            }
            if (momId != null) {
                gosling.setMotherUUID(momId);
            }
            serverLevel.addFreshEntity(gosling);
            serverLevel.playSound(null, this.worldPosition, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 1.0F, 1.2F);
        }
        syncBlockState();
        setChanged();
        return true;
    }

    private void syncBlockState() {
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof GooseNestBlock) {
                int count = Math.min(MAX_EGGS, eggs.size());
                if (state.getValue(GooseNestBlock.EGGS) != count) {
                    this.level.setBlock(this.worldPosition, state.setValue(GooseNestBlock.EGGS, count), 3);
                }
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GooseNestBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel) || be.eggs.isEmpty()) return;

        long ticks = ClimateManager.getCurrentTicks(serverLevel);
        int currentDay = (int) (ticks / ClimateManager.TICKS_PER_DAY);
        if (be.lastDayChecked == -1) {
            be.lastDayChecked = currentDay;
            return;
        }
        if (currentDay <= be.lastDayChecked) return;

        int daysPassed = currentDay - be.lastDayChecked;
        be.lastDayChecked = currentDay;

        boolean motherSitting = false;
        FarmGooseEntity motherEntity = null;
        if (be.motherUUID != null && serverLevel.getEntity(be.motherUUID) instanceof FarmGooseEntity mom && mom.isAlive()) {
            motherEntity = mom;
            if (mom.blockPosition().distSqr(pos) <= 4.5D) {
                motherSitting = true;
            }
        }

        boolean changed = false;
        var hatched = new ArrayList<IncubatingEgg>();

        for (IncubatingEgg egg : be.eggs) {
            egg.ageDays += daysPassed;
            if (egg.ageDays >= 20 && !egg.rotten) {
                egg.rotten = true;
                changed = true;
            }

            if (egg.fertilized && !egg.rotten && motherSitting) {
                egg.incubationDays += daysPassed;
                changed = true;
                if (egg.incubationDays >= 14) {
                    hatched.add(egg);
                }
            }
        }

        for (IncubatingEgg ready : hatched) {
            be.eggs.remove(ready);
            FarmGooseEntity gosling = GooseRegistry.FARM_GOOSE.get().create(serverLevel);
            if (gosling != null) {
                gosling.moveTo(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360.0F, 0.0F);
                gosling.setAgeDays(0);
                gosling.setGooseColor(serverLevel.random.nextBoolean() ? ready.motherColor : ready.fatherColor);
                gosling.setGooseGender(GooseGender.getRandom(serverLevel.random));
                gosling.setMaxLifespanDays(730 + serverLevel.random.nextInt(71));
                if (motherEntity != null) {
                    gosling.setMotherUUID(motherEntity.getUUID());
                }
                serverLevel.addFreshEntity(gosling);
                serverLevel.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 1.0F, 1.2F);
            }
            changed = true;
        }

        if (changed) {
            be.syncBlockState();
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (IncubatingEgg e : eggs) {
            list.add(e.save());
        }
        tag.put("Eggs", list);
        tag.putBoolean("SleepingNest", sleepingNest);
        tag.putInt("LastDay", lastDayChecked);
        if (motherUUID != null) tag.putUUID("MotherUUID", motherUUID);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        eggs.clear();
        if (tag.contains("Eggs", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Eggs", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                eggs.add(IncubatingEgg.load(list.getCompound(i)));
            }
        }
        sleepingNest = tag.getBoolean("SleepingNest");
        lastDayChecked = tag.getInt("LastDay");
        if (tag.hasUUID("MotherUUID")) motherUUID = tag.getUUID("MotherUUID");
    }
}
