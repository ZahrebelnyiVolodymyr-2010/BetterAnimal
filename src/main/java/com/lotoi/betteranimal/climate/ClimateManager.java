package com.lotoi.betteranimal.climate;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Mod.EventBusSubscriber(modid = BetterAnimalMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClimateManager {
    public static final long TICKS_PER_DAY = 72000L;
    public static final int DAYS_PER_YEAR = 365;
    public static final int[] MONTH_DAYS = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
    public static final String[] MONTH_NAMES = {
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    };

    private static long lastForcedVanillaDayTime = -1L;
    private static long clientSyncedTicks = 59L * TICKS_PER_DAY + 18000L;
    private static boolean clientCustomTempActive = false;
    private static float clientCustomTemp = 15.0f;
    private static float clientRoomHeat = 0.0f;
    private static final Map<Integer, String> clientNotes = new HashMap<>();

    public static void updateClientState(long ticks, boolean customActive, float customTemp, float roomHeat, Map<Integer, String> notes) {
        clientSyncedTicks = ticks;
        clientCustomTempActive = customActive;
        clientCustomTemp = customTemp;
        clientRoomHeat = roomHeat;
        clientNotes.clear();
        clientNotes.putAll(notes);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            if (Minecraft.getInstance().level != null) {
                long dayTick = ticks % TICKS_PER_DAY;
                long vanillaTime = (dayTick * 24000L) / TICKS_PER_DAY;
                Minecraft.getInstance().level.setDayTime(vanillaTime);
            }
        });
    }

    public static Map<Integer, String> getClientNotes() {
        return clientNotes;
    }

    public static long getCurrentTicks(Level level) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            return SeasonWorldData.get(serverLevel).getWorldTicks();
        }
        return clientSyncedTicks;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide) return;
        if (!(event.level instanceof ServerLevel serverLevel)) return;
        if (serverLevel.dimension() != Level.OVERWORLD) return;

        if (serverLevel.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            serverLevel.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, serverLevel.getServer());
        }

        SeasonWorldData data = SeasonWorldData.get(serverLevel);

        // Отслеживаем команды /time set и /time add
        long actualVanillaTime = serverLevel.getDayTime();
        if (lastForcedVanillaDayTime != -1L && Math.abs(actualVanillaTime - lastForcedVanillaDayTime) > 2L) {
            long vanillaMod = ((actualVanillaTime % 24000L) + 24000L) % 24000L;
            // В Minecraft 0 тиков = 06:00 утра, 6000 = 12:00 дня, 13000 = 19:00 вечера, 18000 = 00:00 ночи
            long shiftedVanilla = (vanillaMod + 6000L) % 24000L;
            long newDayTick = (shiftedVanilla * TICKS_PER_DAY) / 24000L;
            long currentDayBase = (data.getWorldTicks() / TICKS_PER_DAY) * TICKS_PER_DAY;
            data.setWorldTicks(currentDayBase + newDayTick);
        }

        data.advanceTick();

        long ticks = data.getWorldTicks();
        long dayTick = ticks % TICKS_PER_DAY;
        // Переводим наши 0..72000 (где 0 = 00:00, 18000 = 06:00, 36000 = 12:00) обратно в тики солнца Minecraft (где 0 = 06:00, 6000 = 12:00)
        long shiftedBack = (dayTick - 18000L + TICKS_PER_DAY) % TICKS_PER_DAY;
        long targetVanillaTime = (shiftedBack * 24000L) / TICKS_PER_DAY;

        serverLevel.setDayTime(targetVanillaTime);
        lastForcedVanillaDayTime = targetVanillaTime;

        // Плавный нагрев и остывание помещений (обновляется каждые 5 секунд = 100 тиков)
        if (ticks % 100 == 0) {
            updateGradualRoomHeat(serverLevel, data);
        }

        if (ticks % 20 == 0) {
            ClimateNetwork.syncToAll(serverLevel, data);
        }

        handleWeatherSnowAndMelt(serverLevel, ticks);
        handleSeasonalAtmosphere(serverLevel, ticks);
    }

    private static void updateGradualRoomHeat(ServerLevel level, SeasonWorldData data) {
        float maxDetectedTarget = 0.0f;
        for (ServerPlayer player : level.players()) {
            if (isEnclosedRoom(level, player.blockPosition())) {
                float target = calculateTargetRoomHeating(level, player.blockPosition());
                if (Float.compare(target, maxDetectedTarget) == 1) {
                    maxDetectedTarget = target;
                }
            }
        }

        float current = data.getCurrentRoomHeat();
        if (Float.compare(current, maxDetectedTarget) == -1) {
            data.setCurrentRoomHeat(Math.min(maxDetectedTarget, current + 0.5f));
        } else if (Float.compare(current, maxDetectedTarget) == 1) {
            data.setCurrentRoomHeat(Math.max(maxDetectedTarget, current - 0.4f));
        }
    }

    private static void handleWeatherSnowAndMelt(ServerLevel level, long ticks) {
        if (level.players().isEmpty()) return;
        float baseTemp = getOutdoorBaseTemperature(level, ticks);

        for (ServerPlayer player : level.players()) {
            for (int i = 0; i < 6; i++) {
                int rx = player.getBlockX() + level.random.nextInt(48) - 24;
                int rz = player.getBlockZ() + level.random.nextInt(48) - 24;
                BlockPos topPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(rx, 0, rz));
                BlockPos belowPos = topPos.below();
                BlockState state = level.getBlockState(topPos);
                BlockState belowState = level.getBlockState(belowPos);

                if (level.isRaining() && Float.compare(baseTemp, 0.0f) == -1) {
                    if (state.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(level, topPos)) {
                        level.setBlockAndUpdate(topPos, Blocks.SNOW.defaultBlockState());
                    }
                    if (belowState.is(Blocks.WATER)) {
                        level.setBlockAndUpdate(belowPos, Blocks.ICE.defaultBlockState());
                    }
                } else if (Float.compare(baseTemp, 2.5f) == 1) {
                    if (state.is(Blocks.SNOW)) {
                        level.removeBlock(topPos, false);
                    }
                    if (belowState.is(Blocks.ICE)) {
                        level.setBlockAndUpdate(belowPos, Blocks.WATER.defaultBlockState());
                    }
                }
            }

            if (ticks % 45 == 0 && Float.compare(getTemperatureAt(level, player.blockPosition()), 0.0f) == -1) {
                var look = player.getLookAngle();
                level.sendParticles(ParticleTypes.CLOUD,
                        player.getX() + look.x * 0.35, player.getEyeY() - 0.15, player.getZ() + look.z * 0.35,
                        1, 0.03, 0.02, 0.03, 0.01);
            }
        }
    }

    private static void handleSeasonalAtmosphere(ServerLevel level, long ticks) {
        int dayOfYear = getDayOfYear(ticks);
        int hour = getHour(ticks);
        String season = getSeasonName(ticks);

        if ((dayOfYear == 364 || dayOfYear == 0) && (hour >= 22 || hour <= 2) && ticks % 160 == 0) {
            for (ServerPlayer player : level.players()) {
                double fx = player.getX() + (level.random.nextDouble() - 0.5) * 40.0;
                double fz = player.getZ() + (level.random.nextDouble() - 0.5) * 40.0;
                FireworkRocketEntity rocket = new FireworkRocketEntity(level, fx, player.getY() + 12.0, fz, new ItemStack(Items.FIREWORK_ROCKET));
                level.addFreshEntity(rocket);
            }
        }

        if (season.equals("Лето") && hour >= 20 && hour <= 23 && ticks % 15 == 0) {
            for (ServerPlayer player : level.players()) {
                double px = player.getX() + (level.random.nextDouble() - 0.5) * 20.0;
                double py = player.getY() + level.random.nextDouble() * 3.0;
                double pz = player.getZ() + (level.random.nextDouble() - 0.5) * 20.0;
                level.sendParticles(ParticleTypes.GLOW, px, py, pz, 1, 0.1, 0.1, 0.1, 0.01);
            }
        }

        if (ticks % 240 == 0) {
            for (ServerPlayer player : level.players()) {
                if (season.equals("Весна") && hour >= 6 && hour <= 11 && level.random.nextInt(3) == 0) {
                    level.playSound(null, player.blockPosition(), SoundEvents.PARROT_AMBIENT, SoundSource.AMBIENT, 0.35F, 1.4F);
} else if (season.equals("Зима") && level.isRaining() && level.random.nextInt(2) == 0) {
level.playSound(null, player.blockPosition(), SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, 0.25F, 0.6F);
}
}
}
}
public static int getYear(long totalTicks) {
return (int) (totalTicks / (TICKS_PER_DAY * DAYS_PER_YEAR)) + 1;
}
public static int getDayOfYear(long totalTicks) {
return (int) ((totalTicks / TICKS_PER_DAY) % DAYS_PER_YEAR);
}
public static int getMonthIndex(long totalTicks) {
int day = getDayOfYear(totalTicks);
int acc = 0;
for (int m = 0; m < 12; m++) {
if (day < acc + MONTH_DAYS[m]) return m;
acc += MONTH_DAYS[m];
}
return 11;
}
public static int getDayOfMonth(long totalTicks) {
int day = getDayOfYear(totalTicks);
int acc = 0;
for (int m = 0; m < 12; m++) {
if (day < acc + MONTH_DAYS[m]) return (day - acc) + 1;
acc += MONTH_DAYS[m];
}
return 31;
}
public static String getSeasonName(long totalTicks) {
int month = getMonthIndex(totalTicks);
if (month == 11 || month <= 1) return "Зима";
if (month <= 4) return "Весна";
if (month <= 7) return "Лето";
return "Осень";
}
public static String getHolidayName(int dayOfYear) {
return switch (dayOfYear) {
case 0, 364 -> "Новый год";
case 78 -> "Весеннее равноденствие";
case 171 -> "Летнее солнцестояние";
case 264 -> "Осеннее равноденствие";
case 320 -> "Праздник урожая";
case 354 -> "Зимнее солнцестояние";
default -> "";
};
}
public static int getHour(long totalTicks) {
long dayTick = totalTicks % TICKS_PER_DAY;
return (int) ((dayTick * 24L) / TICKS_PER_DAY);
}
public static int getMinute(long totalTicks) {
long dayTick = totalTicks % TICKS_PER_DAY;
long totalMinutes = (dayTick * 1440L) / TICKS_PER_DAY;
return (int) (totalMinutes % 60L);
}
public static String getFormattedTime(long totalTicks) {
return String.format("%02d:%02d", getHour(totalTicks), getMinute(totalTicks));
}
public static String getTimeOfDayLabel(long totalTicks) {
int h = getHour(totalTicks);
if (h >= 5 && h < 11) return "Утро";
if (h >= 11 && h < 17) return "День";
if (h >= 17 && h < 22) return "Вечер";
return "Ночь";
}
public static float getOutdoorBaseTemperature(Level level, long totalTicks) {
if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
SeasonWorldData data = SeasonWorldData.get(serverLevel);
if (data.isCustomTempActive()) return data.getCustomTemp();
} else if (clientCustomTempActive) {
return clientCustomTemp;
}
int dayOfYear = getDayOfYear(totalTicks);
double yearAngle = (2.0 * Math.PI * (dayOfYear - 110)) / 365.0;
float seasonalTemp = 8.0f + 19.0f * (float) Math.sin(yearAngle);
long dayTick = totalTicks % TICKS_PER_DAY;
double dayFraction = (double) dayTick / (double) TICKS_PER_DAY;
double dayAngle = 2.0 * Math.PI * (dayFraction - 0.375);
float dailySwing = 5.5f * (float) Math.sin(dayAngle);
Random dayRng = new Random((totalTicks / TICKS_PER_DAY) * 7919L);
float dayNoise = (dayRng.nextFloat() - 0.5f) * 5.0f;
float weatherMod = level.isRaining() ? (level.isThundering() ? -4.0f : -2.5f) : 0.0f;
return seasonalTemp + dailySwing + dayNoise + weatherMod;
}
public static float getTemperatureAt(Level level, BlockPos pos) {
long ticks = getCurrentTicks(level);
float temp = getOutdoorBaseTemperature(level, ticks);
if (!level.canSeeSky(pos)) {
temp -= 3.5f;
}
if (isEnclosedRoom(level, pos)) {
float accumulatedHeat = !level.isClientSide && level instanceof ServerLevel serverLevel
? SeasonWorldData.get(serverLevel).getCurrentRoomHeat()
: clientRoomHeat;
temp += accumulatedHeat;
}
return Math.round(temp * 10.0f) / 10.0f;
}
public static boolean isEnclosedRoom(Level level, BlockPos pos) {
if (level.canSeeSky(pos)) return false;
int walls = 0;
for (int d = 1; d <= 6; d++) {
if (!level.getBlockState(pos.north(d)).getCollisionShape(level, pos.north(d)).isEmpty()) { walls++; break; }
}
for (int d = 1; d <= 6; d++) {
if (!level.getBlockState(pos.south(d)).getCollisionShape(level, pos.south(d)).isEmpty()) { walls++; break; }
}
for (int d = 1; d <= 6; d++) {
if (!level.getBlockState(pos.east(d)).getCollisionShape(level, pos.east(d)).isEmpty()) { walls++; break; }
}
for (int d = 1; d <= 6; d++) {
if (!level.getBlockState(pos.west(d)).getCollisionShape(level, pos.west(d)).isEmpty()) { walls++; break; }
}
return walls >= 3;
}
public static float calculateTargetRoomHeating(Level level, BlockPos center) {
float heat = 0.0f;
for (BlockPos p : BlockPos.betweenClosed(center.offset(-5, -2, -5), center.offset(5, 3, 5))) {
BlockState state = level.getBlockState(p);
if (state.getBlock() instanceof AbstractFurnaceBlock && state.getValue(AbstractFurnaceBlock.LIT)) {
heat += 14.0f;
} else if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
heat += 11.0f;
} else if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.LAVA)) {
heat += 16.0f;
}
}
return Math.min(28.0f, heat);
}
public static float getForecastDayTemperature(Level level, int daysAhead) {
long currentTicks = getCurrentTicks(level);
long futureDayStart = ((currentTicks / TICKS_PER_DAY) + daysAhead) * TICKS_PER_DAY + (TICKS_PER_DAY / 2L);
float realFuture = getOutdoorBaseTemperature(level, futureDayStart);
long seed = (currentTicks / TICKS_PER_DAY) * 31L + daysAhead * 997L;
Random rng = new Random(seed);
float maxError = 1.5f + (daysAhead * 0.45f);
float error = (rng.nextFloat() * 2.0f - 1.0f) * maxError;
return Math.round((realFuture + error) * 10.0f) / 10.0f;
}
public static int getStartDayOfSeason(String season) {
return switch (season.toLowerCase()) {
case "spring" -> 59;
case "summer" -> 151;
case "autumn" -> 243;
case "winter" -> 334;
default -> 59;
};
}
}
