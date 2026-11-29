package com.moratan251.psitweaks.common.attachments;

import com.mojang.serialization.Codec;
import com.moratan251.psitweaks.common.network.compat.StreamCodec;
import io.netty.buffer.ByteBuf;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

/**
 * A kind of data kept on entities, in the shape of the 1.21 attachment type. A type with a codec is saved with the
 * entity; a type with a stream codec is sent to the clients that see the entity. See {@link PsitweaksAttachments}.
 */
public final class AttachmentType<T> {
    private final ResourceLocation id;
    private final Supplier<T> defaultValue;
    @Nullable
    private final Codec<T> codec;
    private final Predicate<T> shouldSave;
    @Nullable
    private final StreamCodec<? super ByteBuf, T> streamCodec;

    private AttachmentType(Builder<T> builder) {
        this.id = builder.id;
        this.defaultValue = builder.defaultValue;
        this.codec = builder.codec;
        this.shouldSave = builder.shouldSave;
        this.streamCodec = builder.streamCodec;
    }

    public static <T> Builder<T> builder(ResourceLocation id, Supplier<T> defaultValue) {
        return new Builder<>(id, defaultValue);
    }

    public ResourceLocation id() {
        return id;
    }

    public T defaultValue() {
        return defaultValue.get();
    }

    @Nullable
    public Codec<T> codec() {
        return codec;
    }

    public boolean shouldSave(T value) {
        return codec != null && shouldSave.test(value);
    }

    @Nullable
    public StreamCodec<? super ByteBuf, T> streamCodec() {
        return streamCodec;
    }

    public static final class Builder<T> {
        private final ResourceLocation id;
        private final Supplier<T> defaultValue;
        private Codec<T> codec;
        private Predicate<T> shouldSave = value -> true;
        private StreamCodec<? super ByteBuf, T> streamCodec;

        private Builder(ResourceLocation id, Supplier<T> defaultValue) {
            this.id = id;
            this.defaultValue = defaultValue;
        }

        public Builder<T> serialize(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(Codec<T> codec, Predicate<T> shouldSave) {
            this.codec = codec;
            this.shouldSave = shouldSave;
            return this;
        }

        public Builder<T> sync(StreamCodec<? super ByteBuf, T> streamCodec) {
            this.streamCodec = streamCodec;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(this);
        }
    }
}
