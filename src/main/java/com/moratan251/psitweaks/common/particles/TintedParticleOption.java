package com.moratan251.psitweaks.common.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

/** A particle with an RGB color, for particle types whose look is tinted per spawn. */
public record TintedParticleOption(ParticleType<TintedParticleOption> type, float red, float green, float blue)
        implements ParticleOptions {

    @SuppressWarnings("deprecation")
    public static final ParticleOptions.Deserializer<TintedParticleOption> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public @NotNull TintedParticleOption fromCommand(@NotNull ParticleType<TintedParticleOption> type, @NotNull StringReader reader)
                throws CommandSyntaxException {
            reader.expect(' ');
            float red = reader.readFloat();
            reader.expect(' ');
            float green = reader.readFloat();
            reader.expect(' ');
            float blue = reader.readFloat();
            return new TintedParticleOption(type, red, green, blue);
        }

        @Override
        public @NotNull TintedParticleOption fromNetwork(@NotNull ParticleType<TintedParticleOption> type, @NotNull FriendlyByteBuf buffer) {
            return new TintedParticleOption(type, buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
        }
    };

    public static TintedParticleOption create(ParticleType<TintedParticleOption> type, float red, float green, float blue) {
        return new TintedParticleOption(type, red, green, blue);
    }

    public static Codec<TintedParticleOption> codec(ParticleType<TintedParticleOption> type) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("r").forGetter(TintedParticleOption::red),
                Codec.FLOAT.fieldOf("g").forGetter(TintedParticleOption::green),
                Codec.FLOAT.fieldOf("b").forGetter(TintedParticleOption::blue)
        ).apply(instance, (red, green, blue) -> new TintedParticleOption(type, red, green, blue)));
    }

    public float getRed() {
        return red;
    }

    public float getGreen() {
        return green;
    }

    public float getBlue() {
        return blue;
    }

    @Override
    public @NotNull ParticleType<?> getType() {
        return type;
    }

    @Override
    public void writeToNetwork(@NotNull FriendlyByteBuf buffer) {
        buffer.writeFloat(red);
        buffer.writeFloat(green);
        buffer.writeFloat(blue);
    }

    @Override
    public @NotNull String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f", BuiltInRegistries.PARTICLE_TYPE.getKey(type), red, green, blue);
    }
}
