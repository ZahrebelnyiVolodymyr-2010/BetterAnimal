package com.lotoi.betteranimal.goose;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.goose.block.GooseNestBlockEntity;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class GooseCommand {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("goose")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("hatch").executes(ctx -> {
                            if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                            ServerLevel level = ctx.getSource().getLevel();
                            BlockPos origin = player.blockPosition();
                            int hatchedNests = 0;

                            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-12, -4, -12), origin.offset(12, 4, 12))) {
                                if (level.getBlockEntity(pos) instanceof GooseNestBlockEntity nestBE) {
                                    if (nestBE.forceHatchNow(level)) {
                                        hatchedNests++;
                                    }
                                }
                            }

                            final int total = hatchedNests;
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    total > 0 ? "§aВылупление запущено в гнёздах: §f" + total : "§cРядом (в радиусе 12 блоков) нет гусиных гнёзд с яйцами."
                            ), true);
                            return total;
                        }))
        );
    }
}
