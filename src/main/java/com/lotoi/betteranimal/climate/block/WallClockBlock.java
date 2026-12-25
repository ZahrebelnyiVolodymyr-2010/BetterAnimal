package com.lotoi.betteranimal.climate.block;

import com.lotoi.betteranimal.climate.ClimateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WallClockBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape NORTH_SHAPE = Block.box(3, 3, 14, 13, 13, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(3, 3, 0, 13, 13, 2);
    private static final VoxelShape WEST_SHAPE = Block.box(14, 3, 3, 16, 13, 13);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 3, 3, 2, 13, 13);

    public WallClockBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_SHAPE;
            case WEST -> WEST_SHAPE;
            case EAST -> EAST_SHAPE;
            default -> NORTH_SHAPE;
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) {
            long ticks = ClimateManager.getCurrentTicks(level);
            String timeStr = ClimateManager.getFormattedTime(ticks);
            String label = ClimateManager.getTimeOfDayLabel(ticks);
            player.sendSystemMessage(Component.literal("§e[Часы] §fТочное время: §a" + timeStr + " §7(" + label + ")"));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
