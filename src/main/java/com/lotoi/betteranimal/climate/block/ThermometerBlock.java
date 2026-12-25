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

public class ThermometerBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape NORTH_SHAPE = Block.box(6, 2, 14, 10, 15, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(6, 2, 0, 10, 15, 2);
    private static final VoxelShape WEST_SHAPE = Block.box(14, 2, 6, 16, 15, 10);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 2, 6, 2, 15, 10);

    public ThermometerBlock(Properties properties) {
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
            float localTemp = ClimateManager.getTemperatureAt(level, pos);
            float outdoorTemp = Math.round(ClimateManager.getOutdoorBaseTemperature(level, ClimateManager.getCurrentTicks(level)) * 10.0f) / 10.0f;
            boolean enclosed = ClimateManager.isEnclosedRoom(level, pos);

            String locLabel = enclosed ? "В помещении" : (!level.canSeeSky(pos) ? "В тени" : "На улице");
            player.sendSystemMessage(Component.literal(
                    String.format("§b[Градусник] §f%s: §e%.1f°C §7(На открытом воздухе: %.1f°C)", locLabel, localTemp, outdoorTemp)
            ));

            StringBuilder forecast = new StringBuilder("§7Прогноз на неделю: ");
            for (int d = 1; d <= 7; d++) {
                float fTemp = ClimateManager.getForecastDayTemperature(level, d);
                forecast.append(String.format("§f+%dд: §b%.0f°C", d, fTemp));
                if (d < 7) forecast.append(" §8| ");
            }
            player.sendSystemMessage(Component.literal(forecast.toString()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
