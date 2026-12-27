package com.lotoi.betteranimal.goose;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.common.ForgeSpawnEggItem;

import java.util.function.Supplier;

public class GooseSpawnEggItem extends ForgeSpawnEggItem {
    private final int stageId;

    public GooseSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, int stageId, Properties props) {
        super(type, backgroundColor, highlightColor, props);
        this.stageId = stageId;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            FarmGooseEntity goose = GooseRegistry.FARM_GOOSE.get().create(serverLevel);
            if (goose != null) {
                goose.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, serverLevel.random.nextFloat() * 360F, 0F);
                goose.configureFromSpawnEgg(this.stageId);
                serverLevel.addFreshEntity(goose);
                if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.SUCCESS;
    }
}
