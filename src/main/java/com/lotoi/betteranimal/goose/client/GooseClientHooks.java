package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.goose.FarmGooseEntity;
import com.lotoi.betteranimal.goose.block.GooseNestBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GooseClientHooks {
    public static void openGooseNestScreen(GooseNestBlockEntity nest) {
        GooseNestScreen.open(nest);
    }

    public static void openGooseInspectScreen(FarmGooseEntity goose) {
        GooseInspectScreen.open(goose);
    }
}
