package com.lotoi.betteranimal.goose.block;

import com.lotoi.betteranimal.breeding.BreedingRegistry;
import com.lotoi.betteranimal.crops.CropRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WoodenTroughBlock extends HorizontalDirectionalBlock {
    // CONTENT: 0 = пусто, 1 = корм, 2 = вода; LEVEL: 0..8
    public static final IntegerProperty CONTENT = IntegerProperty.create("content", 0, 2);
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 8);

    private static final VoxelShape SHAPE_NS = Block.box(-6, 0, 2, 22, 6, 14);
    private static final VoxelShape SHAPE_EW = Block.box(2, 0, -6, 14, 6, 22);

    public WoodenTroughBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(CONTENT, 0)
                .setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONTENT, LEVEL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction dir = state.getValue(FACING);
        return (dir == Direction.EAST || dir == Direction.WEST) ? SHAPE_EW : SHAPE_NS;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        int content = state.getValue(CONTENT);
        int currentLevel = state.getValue(LEVEL);

        if (stack.is(Items.WATER_BUCKET) && (content == 0 || content == 2) && currentLevel < 8) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(CONTENT, 2).setValue(LEVEL, 8), 3);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        boolean isFeed = stack.is(Items.WHEAT_SEEDS) || stack.is(Items.WHEAT) || stack.is(Items.CARROT)
                || stack.is(CropRegistry.CORN_KERNELS.get()) || stack.is(CropRegistry.CORN_COB.get())
                || stack.is(BreedingRegistry.HEART_GRAIN.get());

        if (isFeed && (content == 0 || content == 1) && currentLevel < 8) {
            if (!level.isClientSide) {
                int add = (stack.is(CropRegistry.CORN_COB.get()) || stack.is(Items.WHEAT)) ? 4 : 2;
                int nextLevel = Math.min(8, currentLevel + add);
                level.setBlock(pos, state.setValue(CONTENT, 1).setValue(LEVEL, nextLevel), 3);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.8F, 1.1F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }
}
