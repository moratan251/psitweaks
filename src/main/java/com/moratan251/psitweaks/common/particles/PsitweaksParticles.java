package com.moratan251.psitweaks.common.particles;

import com.mojang.serialization.Codec;
import com.moratan251.psitweaks.Psitweaks;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/** Psitweaks の粒の種類。見た目はクライアント側（{@code PsitweaksParticleProviders}）で決める。 */
public final class PsitweaksParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, Psitweaks.MOD_ID);

    /** 色を付けた雲（バニラの雲と同じ見た目と動き）。熱乱流で乱流領域の煙をオレンジにするのに使う。 */
    public static final RegistryObject<ParticleType<TintedParticleOption>> TINTED_CLOUD =
            PARTICLE_TYPES.register("tinted_cloud", () -> new ParticleType<TintedParticleOption>(false, TintedParticleOption.DESERIALIZER) {
                private final Codec<TintedParticleOption> codec = TintedParticleOption.codec(this);

                @Override
                public @NotNull Codec<TintedParticleOption> codec() {
                    return codec;
                }
            });

    private PsitweaksParticles() {
    }

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}
