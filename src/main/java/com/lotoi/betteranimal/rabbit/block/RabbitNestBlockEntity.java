package com.lotoi.betteranimal.rabbit.block;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.CoatColor;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.Gender;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.Species;
import com.lotoi.betteranimal.rabbit.RabbitDataTypes.Temperament;
import com.lotoi.betteranimal.rabbit.RabbitRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.UUID;

public class RabbitNestBlockEntity extends BlockEntity {
    private int kitCount = 0;
    private int ageTicks = 0;
    private int starveTicks = 0;
    private String speciesId = Species.EUROPEAN.getId();
    private String motherColorId = CoatColor.GRAY.getId();
    private String fatherColorId = CoatColor.GRAY.getId();
    @Nullable
    private UUID motherUUID = null;

    public RabbitNestBlockEntity(BlockPos pos, BlockState state) {
        super(RabbitBlocks.RABBIT_NEST_BE.get(), pos, state);
    }

    public void setupLitter(BetterRabbitEntity mother, int count, Species species, CoatColor fatherColor) {
        this.motherUUID = mother.getUUID();
        this.kitCount = count;
        this.speciesId = species.getId();
        this.motherColorId = mother.getCoatColor().getId();
        this.fatherColorId = fatherColor.getId();
        this.ageTicks = 0;
        this.starveTicks = 0;
        this.setChanged();
        updateBlockState();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RabbitNestBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (be.kitCount == 0) return;

        be.ageTicks++;

        boolean motherFeeds = false;
        if (be.motherUUID != null) {
            Entity entity = serverLevel.getEntity(be.motherUUID);
            if (entity instanceof BetterRabbitEntity mother && mother.isAlive()) {
                double dist = mother.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                if (Double.compare(dist, 16.0D) != 1 && Float.compare(mother.getStress(), 65.0f) == -1) {
                    motherFeeds = true;
                }
            }
        }

        if (motherFeeds) {
            be.starveTicks = Math.max(0, be.starveTicks - 2);
        } else {
            be.starveTicks++;
            if (be.starveTicks >= 12000) {
                be.kitCount--;
                be.starveTicks = 6000;
                be.setChanged();
                be.updateBlockState();
                if (be.kitCount == 0) {
                    level.removeBlock(pos, false);
                    return;
                }
            }
        }

        if (be.ageTicks >= 132000) {
            be.emergeKits(serverLevel, pos);
        }
    }

    private void emergeKits(ServerLevel level, BlockPos pos) {
        Species species = Species.byId(this.speciesId);
        CoatColor mColor = CoatColor.byId(this.motherColorId);
        CoatColor fColor = CoatColor.byId(this.fatherColorId);

        for (int i = 0; i != this.kitCount; i++) {
            BetterRabbitEntity baby = RabbitRegistry.EUROPEAN_RABBIT.get().create(level);
            if (species == Species.GIANT) {
                baby = RabbitRegistry.GIANT_RABBIT.get().create(level);
            } else if (species == Species.HARE) {
                baby = RabbitRegistry.HARE.get().create(level);
            }

            if (baby != null) {
                baby.setSpecies(species);
                baby.setCoatColor(level.random.nextBoolean() ? mColor : fColor);
                baby.setGender(Gender.getRandom(level.random));
                baby.setTemperament(Temperament.getRandom(level.random));
                baby.setAgeSeconds(0);
                baby.setMaxLifespanSeconds(27000 + level.random.nextInt(9001));
                if (this.motherUUID != null) {
                    baby.setMotherUUID(this.motherUUID);
                }
                baby.moveTo(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(baby);
            }
        }
        level.removeBlock(pos, false);
    }

    private void updateBlockState() {
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof RabbitNestBlock) {
                int visual = Math.min(4, Math.max(0, (this.kitCount + 1) / 2));
                this.level.setBlock(this.worldPosition, state.setValue(RabbitNestBlock.KITS, visual), 3);
            }
        }
    }

    public int getKitCount() {
        return this.kitCount;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("KitCount", this.kitCount);
        tag.putInt("AgeTicks", this.ageTicks);
        tag.putInt("StarveTicks", this.starveTicks);
        tag.putString("Species", this.speciesId);
        tag.putString("MotherColor", this.motherColorId);
        tag.putString("FatherColor", this.fatherColorId);
        if (this.motherUUID != null) {
            tag.putUUID("MotherUUID", this.motherUUID);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.kitCount = tag.getInt("KitCount");
        this.ageTicks = tag.getInt("AgeTicks");
        this.starveTicks = tag.getInt("StarveTicks");
        if (tag.contains("Species")) this.speciesId = tag.getString("Species");
        if (tag.contains("MotherColor")) this.motherColorId = tag.getString("MotherColor");
        if (tag.contains("FatherColor")) this.fatherColorId = tag.getString("FatherColor");
        if (tag.hasUUID("MotherUUID")) this.motherUUID = tag.getUUID("MotherUUID");
    }
}
