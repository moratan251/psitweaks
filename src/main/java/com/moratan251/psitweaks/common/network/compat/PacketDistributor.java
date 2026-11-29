package com.moratan251.psitweaks.common.network.compat;

import com.moratan251.psitweaks.common.handler.NetworkHandler;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

/**
 * The 1.21 {@code PacketDistributor} send helpers for {@link CustomPacketPayload} messages, sent over Psitweaks'
 * Forge channel.
 */
public final class PacketDistributor {
    private PacketDistributor() {
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.sendToServer(payload);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), payload);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload);
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                payload);
    }

    public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunk, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(
                () -> level.getChunk(chunk.x, chunk.z)), payload);
    }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z,
                                         double radius, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.NEAR.with(
                () -> new net.minecraftforge.network.PacketDistributor.TargetPoint(excluded, x, y, z, radius, level.dimension())),
                payload);
    }

    public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload) {
        NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.DIMENSION.with(level::dimension), payload);
    }
}
