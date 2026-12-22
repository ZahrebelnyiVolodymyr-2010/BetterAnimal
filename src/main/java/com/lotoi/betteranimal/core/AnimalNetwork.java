package com.lotoi.betteranimal.core;

import com.lotoi.betteranimal.BetterAnimalMod;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class AnimalNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BetterAnimalMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        INSTANCE.registerMessage(id++, RenameAnimalPacket.class,
                RenameAnimalPacket::encode,
                RenameAnimalPacket::decode,
                RenameAnimalPacket::handle);
    }

    public static class RenameAnimalPacket {
        private final int entityId;
        private final String newName;

        public RenameAnimalPacket(int entityId, String newName) {
            this.entityId = entityId;
            this.newName = newName;
        }

        public static void encode(RenameAnimalPacket msg, FriendlyByteBuf buf) {
            buf.writeInt(msg.entityId);
            buf.writeUtf(msg.newName, 32);
        }

        public static RenameAnimalPacket decode(FriendlyByteBuf buf) {
            return new RenameAnimalPacket(buf.readInt(), buf.readUtf(32));
        }

        public static void handle(RenameAnimalPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    Entity entity = player.level().getEntity(msg.entityId);
                    if (entity instanceof BetterRabbitEntity rabbit && player.distanceToSqr(rabbit) < 64.0D) {
                        if (msg.newName.isBlank()) {
                            rabbit.setCustomName(null);
                        } else {
                            rabbit.setCustomName(Component.literal(msg.newName.trim()));
                        }
                    }
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
