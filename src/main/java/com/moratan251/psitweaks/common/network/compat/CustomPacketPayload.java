package com.moratan251.psitweaks.common.network.compat;

import net.minecraft.resources.ResourceLocation;

/**
 * A Psitweaks message in the shape of the 1.21 payload API. {@link PayloadRegistrar} registers it on the Forge
 * {@code SimpleChannel}, so message classes ported from 1.21.1 keep their {@code TYPE}, {@code STREAM_CODEC} and
 * {@code handle}.
 */
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }

    static <B, T extends CustomPacketPayload> StreamCodec<B, T> codec(StreamCodec.StreamMemberEncoder<B, T> encoder,
                                                                     StreamCodec.StreamDecoder<B, T> decoder) {
        return StreamCodec.ofMember(encoder, decoder);
    }
}
