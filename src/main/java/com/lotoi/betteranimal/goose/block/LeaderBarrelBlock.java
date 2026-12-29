package com.lotoi.betteranimal.goose.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LeaderBarrelBlock extends HorizontalDirectionalBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape OUTLINE_SHAPE = Block.box(-2.0D, 0.0D, -2.0D, 18.0D, 18.0D, 18.0D);

    private static final VoxelShape COLLISION_NORTH = Shapes.or(
            Block.box(-2.0D, 0.0D, -2.0D, 18.0D, 1.0D, 18.0D),
            Block.box(-2.0D, 17.0D, -2.0D, 18.0D, 18.0D, 18.0D),
            Block.box(-2.0D, 1.0D, -2.0D, -0.5D, 17.0D, 18.0D),
            Block.box(16.5D, 1.0D, -2.0D, 18.0D, 17.0D, 18.0D),
            Block.box(-0.5D, 1.0D, 16.5D, 16.5D, 17.0D, 18.0D)
    );

    private static final VoxelShape COLLISION_SOUTH = Shapes.or(
            Block.box(-2.0D, 0.0D, -2.0D, 18.0D, 1.0D, 18.0D),
            Block.box(-2.0D, 17.0D, -2.0D, 18.0D, 18.0D, 18.0D),
            Block.box(-2.0D, 1.0D, -2.0D, -0.5D, 17.0D, 18.0D),
            Block.box(16.5D, 1.0D, -2.0D, 18.0D, 17.0D, 18.0D),
            Block.box(-0.5D, 1.0D, -2.0D, 16.5D, 17.0D, -0.5D)
    );

    private static final VoxelShape COLLISION_WEST = Shapes.or(
            Block.box(-2.0D, 0.0D, -2.0D, 18.0D, 1.0D, 18.0D),
            Block.box(-2.0D, 17.0D, -2.0D, 18.0D, 18.0D, 18.0D),
            Block.box(-2.0D, 1.0D, -2.0D, 18.0D, 17.0D, -0.5D),
            Block.box(-2.0D, 1.0D, 16.5D, 18.0D, 17.0D, 18.0D),
            Block.box(16.5D, 1.0D, -0.5D, 18.0D, 17.0D, 16.5D)
    );

    private static final VoxelShape COLLISION_EAST = Shapes.or(
            Block.box(-2.0D, 0.0D, -2.0D, 18.0D, 1.0D, 18.0D),
            Block.box(-2.0D, 17.0D, -2.0D, 18.0D, 18.0D, 18.0D),
            Block.box(-2.0D, 1.0D, -2.0D, 18.0D, 17.0D, -0.5D),
            Block.box(-2.0D, 1.0D, 16.5D, 18.0D, 17.0D, 18.0D),
            Block.box(-2.0D, 1.0D, -0.5D, -0.5D, 17.0D, 16.5D)
    );

    public LeaderBarrelBlock(Properties properties) {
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
        return OUTLINE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> COLLISION_SOUTH;
            case WEST -> COLLISION_WEST;
            case EAST -> COLLISION_EAST;
            default -> COLLISION_NORTH;
        };
    }
}

