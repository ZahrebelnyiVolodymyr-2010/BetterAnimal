package com.lotoi.betteranimal.climate;

import com.lotoi.betteranimal.BetterAnimalMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ClimateNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BetterAnimalMod.MODID, "climate"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    public static void register() {
        int id = 0;
        INSTANCE.registerMessage(id++, SyncClimatePacket.class, SyncClimatePacket::encode, SyncClimatePacket::decode, SyncClimatePacket::handle);
        INSTANCE.registerMessage(id++, SetNotePacket.class, SetNotePacket::encode, SetNotePacket::decode, SetNotePacket::handle);
    }

    public static void syncToAll(ServerLevel level, SeasonWorldData data) {
        INSTANCE.send(PacketDistributor.ALL.noArg(),
                new SyncClimatePacket(data.getWorldTicks(), data.isCustomTempActive(), data.getCustomTemp(), data.getCurrentRoomHeat(), data.getCalendarNotes()));
    }

    public static class SyncClimatePacket {
        private final long ticks;
        private final boolean customActive;
        private final float customTemp;
        private final float roomHeat;
        private final Map<Integer, String> notes;

        public SyncClimatePacket(long ticks, boolean customActive, float customTemp, float roomHeat, Map<Integer, String> notes) {
            this.ticks = ticks;
            this.customActive = customActive;
            this.customTemp = customTemp;
            this.roomHeat = roomHeat;
            this.notes = new HashMap<>(notes);
        }

        public static void encode(SyncClimatePacket msg, FriendlyByteBuf buf) {
            buf.writeLong(msg.ticks);
            buf.writeBoolean(msg.customActive);
            buf.writeFloat(msg.customTemp);
            buf.writeFloat(msg.roomHeat);
            buf.writeInt(msg.notes.size());
            for (Map.Entry<Integer, String> entry : msg.notes.entrySet()) {
                buf.writeInt(entry.getKey());
                buf.writeUtf(entry.getValue(), 64);
            }
        }

        public static SyncClimatePacket decode(FriendlyByteBuf buf) {
            long ticks = buf.readLong();
            boolean customActive = buf.readBoolean();
            float customTemp = buf.readFloat();
            float roomHeat = buf.readFloat();
            int size = buf.readInt();
            Map<Integer, String> notes = new HashMap<>();
            for (int i = 0; i < size; i++) {
                notes.put(buf.readInt(), buf.readUtf(64));
            }
            return new SyncClimatePacket(ticks, customActive, customTemp, roomHeat, notes);
        }

        public static void handle(SyncClimatePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClimateManager.updateClientState(msg.ticks, msg.customActive, msg.customTemp, msg.roomHeat, msg.notes));
            ctx.get().setPacketHandled(true);
        }
    }

    public static class SetNotePacket {
        private final int dayOfYear;
        private final String note;

        public SetNotePacket(int dayOfYear, String note) {
            this.dayOfYear = dayOfYear;
            this.note = note;
        }

        public static void encode(SetNotePacket msg, FriendlyByteBuf buf) {
            buf.writeInt(msg.dayOfYear);
            buf.writeUtf(msg.note, 64);
        }

        public static SetNotePacket decode(FriendlyByteBuf buf) {
            return new SetNotePacket(buf.readInt(), buf.readUtf(64));
        }

        public static void handle(SetNotePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null && player.level() instanceof ServerLevel serverLevel) {
                    SeasonWorldData data = SeasonWorldData.get(serverLevel);
                    data.setNote(msg.dayOfYear, msg.note);
                    syncToAll(serverLevel, data);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
