package com.lotoi.betteranimal.core;

import com.lotoi.betteranimal.core.client.ClientHooks;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.client.GooseClientHooks;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class MagnifyingGlassItem extends Item {
    public MagnifyingGlassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof BetterRabbitEntity rabbit) {
            if (player.level().isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openInspectScreen(rabbit));
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        if (target instanceof FarmGooseEntity goose) {
            if (player.level().isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GooseClientHooks.openGooseInspectScreen(goose));
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }
}
