package com.moratan251.psitweaks.common.handler;

import com.moratan251.psitweaks.common.registries.PsitweaksTags;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Damage in {@code #minecraft:no_knockback} does not knock the target back. Minecraft 1.20.1 has no such tag: its
 * {@code LivingEntity#hurt} knocks back on every damage with an attacker except explosions. {@code
 * LivingEntityNoKnockbackMixin} marks the hits in progress and skips the knockback of the marked ones.
 */
public final class NoKnockbackHits {
    private static final ThreadLocal<Deque<Hit>> HITS = ThreadLocal.withInitial(ArrayDeque::new);

    private NoKnockbackHits() {
    }

    public static void begin(LivingEntity entity, DamageSource source) {
        HITS.get().push(new Hit(entity, source.is(PsitweaksTags.DamageTypes.NO_KNOCKBACK)));
    }

    /** Ends the latest hit on {@code entity}, and any hit above it that an exception left open. */
    public static void end(LivingEntity entity) {
        Deque<Hit> hits = HITS.get();
        if (hits.stream().noneMatch(hit -> hit.entity() == entity)) {
            return;
        }
        Hit popped;
        do {
            popped = hits.pop();
        } while (popped.entity() != entity);
    }

    /** Whether the knockback {@code entity} is about to take comes from a hit that must not knock it back. */
    public static boolean suppresses(LivingEntity entity) {
        Hit hit = HITS.get().peek();
        return hit != null && hit.entity() == entity && hit.noKnockback();
    }

    private record Hit(LivingEntity entity, boolean noKnockback) {
    }
}
