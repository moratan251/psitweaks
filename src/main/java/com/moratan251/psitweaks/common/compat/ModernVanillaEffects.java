package com.moratan251.psitweaks.common.compat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Stand-ins for the sounds and particles that vanilla added after 1.20.1 (wind charges, the mace, gusts, white smoke, sponges).
 * The names match the vanilla fields the 1.21.1 code uses, so the effects keep the same place in the code.
 */
public final class ModernVanillaEffects {
    public static final SoundEvent WIND_CHARGE_BURST = SoundEvents.FIREWORK_ROCKET_BLAST;
    public static final SoundEvent BREEZE_WIND_CHARGE_BURST = SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
    /** Trick: Air Bullet's launch, in place of the Breeze's burst and the Wind Charge throw that 1.21.1 plays together. */
    public static final SoundEvent AIR_BULLET_LAUNCH = SoundEvents.PLAYER_ATTACK_SWEEP;
    public static final SoundEvent MACE_SMASH_GROUND = SoundEvents.ANVIL_LAND;
    public static final SoundEvent MACE_SMASH_GROUND_HEAVY = SoundEvents.GENERIC_EXPLODE;
    public static final SoundEvent SPONGE_ABSORB = SoundEvents.BUCKET_FILL;
    public static final SoundEvent WET_SPONGE_DRIES = SoundEvents.FIRE_EXTINGUISH;

    public static final SimpleParticleType GUST = ParticleTypes.EXPLOSION;
    public static final SimpleParticleType SMALL_GUST = ParticleTypes.POOF;
    public static final SimpleParticleType GUST_EMITTER_LARGE = ParticleTypes.EXPLOSION;
    public static final SimpleParticleType WHITE_SMOKE = ParticleTypes.CLOUD;

    private ModernVanillaEffects() {
    }
}
