package com.lotoi.betteranimal.climate.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClimateClientHooks {
    public static void openCalendarScreen() {
        CalendarScreen.open();
    }
}
