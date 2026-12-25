package com.lotoi.betteranimal.climate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class SeasonWorldData extends SavedData {
    private static final String DATA_NAME = "betteranimal_season_data";

    private long worldTicks = 59L * 72000L + 18000L;
    private boolean customTempActive = false;
    private float customTemp = 15.0f;
    private float currentRoomHeat = 0.0f;
    private final Map<Integer, String> calendarNotes = new HashMap<>();

    public static SeasonWorldData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(SeasonWorldData::load, SeasonWorldData::new, DATA_NAME);
    }

    public static SeasonWorldData load(CompoundTag tag) {
        SeasonWorldData data = new SeasonWorldData();
        if (tag.contains("WorldTicks")) {
            data.worldTicks = tag.getLong("WorldTicks");
        }
        data.customTempActive = tag.getBoolean("CustomTempActive");
        data.customTemp = tag.getFloat("CustomTemp");
        data.currentRoomHeat = tag.getFloat("CurrentRoomHeat");
        if (tag.contains("Notes")) {
            CompoundTag notesTag = tag.getCompound("Notes");
            for (String key : notesTag.getAllKeys()) {
                data.calendarNotes.put(Integer.parseInt(key), notesTag.getString(key));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLong("WorldTicks", this.worldTicks);
        tag.putBoolean("CustomTempActive", this.customTempActive);
        tag.putFloat("CustomTemp", this.customTemp);
        tag.putFloat("CurrentRoomHeat", this.currentRoomHeat);
        CompoundTag notesTag = new CompoundTag();
        for (Map.Entry<Integer, String> entry : this.calendarNotes.entrySet()) {
            notesTag.putString(String.valueOf(entry.getKey()), entry.getValue());
        }
        tag.put("Notes", notesTag);
        return tag;
    }

    public long getWorldTicks() {
        return this.worldTicks;
    }

    public void setWorldTicks(long ticks) {
        this.worldTicks = Math.max(0L, ticks);
        this.setDirty();
    }

    public void advanceTick() {
        this.worldTicks++;
        if (this.worldTicks % 100 == 0) {
            this.setDirty();
        }
    }

    public float getCurrentRoomHeat() {
        return this.currentRoomHeat;
    }

    public void setCurrentRoomHeat(float heat) {
        this.currentRoomHeat = Math.max(0.0f, Math.min(28.0f, heat));
        this.setDirty();
    }

    public boolean isCustomTempActive() {
        return this.customTempActive;
    }

    public float getCustomTemp() {
        return this.customTemp;
    }

    public void setCustomTemperature(float temp) {
        this.customTemp = temp;
        this.customTempActive = true;
        this.setDirty();
    }

    public void clearCustomTemperature() {
        this.customTempActive = false;
        this.setDirty();
    }

    public Map<Integer, String> getCalendarNotes() {
        return this.calendarNotes;
    }

    public void setNote(int dayOfYear, String note) {
        if (note == null || note.trim().isEmpty()) {
            this.calendarNotes.remove(dayOfYear);
        } else {
            this.calendarNotes.put(dayOfYear, note.trim());
        }
        this.setDirty();
    }
}
