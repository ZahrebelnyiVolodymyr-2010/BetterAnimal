package com.lotoi.betteranimal.climate;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SeasonCommand {

    private static int skipDays(ServerLevel level, net.minecraft.commands.CommandSourceStack source, int days) {
        SeasonWorldData data = SeasonWorldData.get(level);
        data.setWorldTicks(data.getWorldTicks() + days * ClimateManager.TICKS_PER_DAY);
        ClimateNetwork.syncToAll(level, data);
        source.sendSuccess(() -> Component.literal("§aПромотано дней: §f" + days + " §7(Сегодня: "
                + ClimateManager.getDayOfMonth(data.getWorldTicks()) + " "
                + ClimateManager.MONTH_NAMES[ClimateManager.getMonthIndex(data.getWorldTicks())] + ")"), true);
        return 1;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("dayskip")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.argument("days", IntegerArgumentType.integer(1, 3650))
                                .executes(ctx -> skipDays(ctx.getSource().getLevel(), ctx.getSource(), IntegerArgumentType.getInteger(ctx, "days"))))
        );

        event.getDispatcher().register(
                Commands.literal("season")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("info").executes(ctx -> {
                            ServerLevel level = ctx.getSource().getLevel();
                            long ticks = ClimateManager.getCurrentTicks(level);
                            int day = ClimateManager.getDayOfMonth(ticks);
                            String month = ClimateManager.MONTH_NAMES[ClimateManager.getMonthIndex(ticks)];
                            int year = ClimateManager.getYear(ticks);
                            String season = ClimateManager.getSeasonName(ticks);
                            String time = ClimateManager.getFormattedTime(ticks);

                            float temp = ctx.getSource().getEntity() instanceof ServerPlayer player
                                    ? ClimateManager.getTemperatureAt(level, player.blockPosition())
                                    : ClimateManager.getOutdoorBaseTemperature(level, ticks);

                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    String.format("§aДата: §f%d %s, Год %d (%s) §7| §eВремя: §f%s §7| §bТемпература: §f%.1f°C",
                                            day, month, year, season, time, temp)
                            ), false);
                            return 1;
                        }))
                        .then(Commands.literal("set")
                                .then(Commands.argument("season", StringArgumentType.word())
                                        .suggests((c, b) -> {
                                            b.suggest("spring");
                                            b.suggest("summer");
                                            b.suggest("autumn");
                                            b.suggest("winter");
                                            return b.buildFuture();
                                        })
                                        .executes(ctx -> {
                                            String s = StringArgumentType.getString(ctx, "season");
                                            ServerLevel level = ctx.getSource().getLevel();
                                            SeasonWorldData data = SeasonWorldData.get(level);
                                            int targetDay = ClimateManager.getStartDayOfSeason(s);
                                            long yearOffset = (data.getWorldTicks() / (ClimateManager.TICKS_PER_DAY * ClimateManager.DAYS_PER_YEAR)) * (ClimateManager.TICKS_PER_DAY * ClimateManager.DAYS_PER_YEAR);
                                            long timeOfDay = data.getWorldTicks() % ClimateManager.TICKS_PER_DAY;
                                            data.setWorldTicks(yearOffset + targetDay * ClimateManager.TICKS_PER_DAY + timeOfDay);
                                            ClimateNetwork.syncToAll(level, data);
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aУстановлен сезон: §f" + ClimateManager.getSeasonName(data.getWorldTicks())), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("setmonth")
                                .then(Commands.argument("month", IntegerArgumentType.integer(1, 12))
                                        .executes(ctx -> {
                                            int m = IntegerArgumentType.getInteger(ctx, "month") - 1;
                                            ServerLevel level = ctx.getSource().getLevel();
                                            SeasonWorldData data = SeasonWorldData.get(level);
                                            int dayOfYear = 0;
                                            for (int i = 0; i < m; i++) dayOfYear += ClimateManager.MONTH_DAYS[i];
                                            long yearOffset = (data.getWorldTicks() / (ClimateManager.TICKS_PER_DAY * ClimateManager.DAYS_PER_YEAR)) * (ClimateManager.TICKS_PER_DAY * ClimateManager.DAYS_PER_YEAR);
                                            long timeOfDay = data.getWorldTicks() % ClimateManager.TICKS_PER_DAY;
                                            data.setWorldTicks(yearOffset + dayOfYear * ClimateManager.TICKS_PER_DAY + timeOfDay);
                                            ClimateNetwork.syncToAll(level, data);
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aУстановлен месяц: §f" + ClimateManager.MONTH_NAMES[m]), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("adddays")
                                .then(Commands.argument("days", IntegerArgumentType.integer(1, 3650))
                                        .executes(ctx -> skipDays(ctx.getSource().getLevel(), ctx.getSource(), IntegerArgumentType.getInteger(ctx, "days")))))
                        .then(Commands.literal("settemp")
                                .then(Commands.argument("celsius", FloatArgumentType.floatArg(-50.0f, 60.0f))
                                        .executes(ctx -> {
                                            float t = FloatArgumentType.getFloat(ctx, "celsius");
                                            ServerLevel level = ctx.getSource().getLevel();
                                            SeasonWorldData data = SeasonWorldData.get(level);
                                            data.setCustomTemperature(t);
                                            ClimateNetwork.syncToAll(level, data);
                                            ctx.getSource().sendSuccess(() -> Component.literal("§bТемпература зафиксирована на: §f" + t + "°C"), true);
                                            return 1;
                                        }))
                                .then(Commands.literal("auto").executes(ctx -> {
                                    ServerLevel level = ctx.getSource().getLevel();
                                    SeasonWorldData data = SeasonWorldData.get(level);
                                    data.clearCustomTemperature();
                                    ClimateNetwork.syncToAll(level, data);
                                    ctx.getSource().sendSuccess(() -> Component.literal("§aВключён естественный расчёт температуры."), true);
                                    return 1;
                                })))
        );
    }
}

