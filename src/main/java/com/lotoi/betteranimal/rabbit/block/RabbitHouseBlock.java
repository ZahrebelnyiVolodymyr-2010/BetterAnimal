package com.lotoi.betteranimal.rabbit.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RabbitHouseBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape FLOOR = Block.box(-4, 0, -4, 20, 1, 20);
    private static final VoxelShape ROOF = Block.box(-5, 13, -5, 21, 16, 21);

    private static final VoxelShape WALL_NORTH = Block.box(-4, 1, -4, 20, 13, -2);
    private static final VoxelShape WALL_SOUTH = Block.box(-4, 1, 18, 20, 13, 20);
    private static final VoxelShape WALL_WEST = Block.box(-4, 1, -4, -2, 13, 20);
    private static final VoxelShape WALL_EAST = Block.box(18, 1, -4, 20, 13, 20);

    private static final VoxelShape SHAPE_NORTH = Shapes.or(FLOOR, ROOF, WALL_SOUTH, WALL_WEST, WALL_EAST);
    private static final VoxelShape SHAPE_SOUTH = Shapes.or(FLOOR, ROOF, WALL_NORTH, WALL_WEST, WALL_EAST);
    private static final VoxelShape SHAPE_WEST = Shapes.or(FLOOR, ROOF, WALL_NORTH, WALL_SOUTH, WALL_EAST);
    private static final VoxelShape SHAPE_EAST = Shapes.or(FLOOR, ROOF, WALL_NORTH, WALL_SOUTH, WALL_WEST);

    public RabbitHouseBlock(Properties properties) {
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
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }
}
