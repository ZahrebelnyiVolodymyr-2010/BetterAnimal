package com.lotoi.betteranimal.core.client;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlockEntity;
import com.lotoi.betteranimal.rabbit.client.RabbitNestScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientHooks {
    public static void openInspectScreen(BetterRabbitEntity rabbit) {
        AnimalInspectScreen.open(rabbit);
    }

    public static void openNestScreen(RabbitNestBlockEntity nest) {
        RabbitNestScreen.open(nest);
    }
}
