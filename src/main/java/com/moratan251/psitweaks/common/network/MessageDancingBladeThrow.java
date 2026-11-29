package com.moratan251.psitweaks.common.network;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.combat.EntityDancingBlade;
import io.netty.buffer.ByteBuf;
import com.moratan251.psitweaks.common.network.compat.StreamCodec;
import com.moratan251.psitweaks.common.network.compat.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.moratan251.psitweaks.common.network.compat.IPayloadContext;

/**
 * Sent when the player left-clicks empty space with a CAD in the main hand while their Dancing Blades are out (the
 * server is never told about such clicks on its own): one of their blades flies off along their line of sight.
 */
public record MessageDancingBladeThrow() implements CustomPacketPayload {
    public static final MessageDancingBladeThrow INSTANCE = new MessageDancingBladeThrow();
    public static final Type<MessageDancingBladeThrow> TYPE = new Type<>(Psitweaks.location("dancing_blade_throw"));
    public static final StreamCodec<ByteBuf, MessageDancingBladeThrow> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MessageDancingBladeThrow message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.level() instanceof ServerLevel level
                    && EntityDancingBlade.canThrowWith(player.getMainHandItem())) {
                EntityDancingBlade.throwOne(level, player);
            }
        });
    }
}
