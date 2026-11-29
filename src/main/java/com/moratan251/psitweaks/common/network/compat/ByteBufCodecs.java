package com.moratan251.psitweaks.common.network.compat;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The basic 1.21 {@code ByteBufCodecs} Psitweaks uses, written with {@link FriendlyByteBuf} for Forge 1.20.1. */
public final class ByteBufCodecs {
    public static final StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(
            (buffer, value) -> new FriendlyByteBuf(buffer).writeVarInt(value),
            buffer -> new FriendlyByteBuf(buffer).readVarInt());
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(
            (buffer, value) -> new FriendlyByteBuf(buffer).writeVarLong(value),
            buffer -> new FriendlyByteBuf(buffer).readVarLong());
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = StreamCodec.of(
            (buffer, value) -> new FriendlyByteBuf(buffer).writeUtf(value),
            buffer -> new FriendlyByteBuf(buffer).readUtf());

    private ByteBufCodecs() {
    }

    /** Entries of a built-in registry, sent by ID. */
    @SuppressWarnings("unchecked")
    public static <T> StreamCodec<FriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> key) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(key.location());
        if (registry == null) {
            throw new IllegalArgumentException("Unknown built-in registry " + key.location());
        }
        return StreamCodec.of(
                (buffer, value) -> buffer.writeResourceLocation(registry.getKey(value)),
                buffer -> {
                    ResourceLocation id = buffer.readResourceLocation();
                    return registry.get(id);
                });
    }
}
