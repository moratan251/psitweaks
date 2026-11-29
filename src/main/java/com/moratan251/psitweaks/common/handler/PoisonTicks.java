package com.moratan251.psitweaks.common.handler;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * Tells the damage a Poison effect deals from other magic damage. Minecraft 1.20.1 has no poison damage type: Poison
 * hurts with plain magic, like a drunk Potion of Harming. {@code MobEffectPoisonTickMixin} marks the time the effect
 * ticks on the server thread.
 */
public final class PoisonTicks {
    private static int depth;

    private PoisonTicks() {
    }

    public static void begin() {
        depth++;
    }

    public static void end() {
        if (depth > 0) {
            depth--;
        }
    }

    /** Whether {@code source} is the damage of a Poison effect ticking now. */
    public static boolean isPoison(DamageSource source) {
        return depth > 0 && source.is(DamageTypes.MAGIC) && source.getEntity() == null;
    }
}
