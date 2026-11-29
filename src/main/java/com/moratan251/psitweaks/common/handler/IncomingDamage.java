package com.moratan251.psitweaks.common.handler;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

/**
 * The hit a {@link LivingAttackEvent} is about to deal. Forge fires that event at the very start of
 * {@code LivingEntity#hurt} (for players, of {@code Player#hurt}), before the checks that drop a hit and before a
 * player's damage is scaled by difficulty. This applies those steps the way vanilla does next, so listeners that take
 * or dodge a hit only act on hits that would land, with the amount they would land with.
 */
public final class IncomingDamage {
    private IncomingDamage() {
    }

    /** The amount the hit lands with before blocking, armour and the hurt cooldown, or 0 when it would not land. */
    public static float landingAmount(LivingAttackEvent event) {
        return landingAmount(event.getEntity(), event.getSource(), event.getAmount());
    }

    public static float landingAmount(LivingEntity entity, DamageSource source, float amount) {
        if (entity.level().isClientSide || entity.isInvulnerableTo(source) || entity.isDeadOrDying()) {
            return 0.0F;
        }
        if (source.is(DamageTypeTags.IS_FIRE) && entity.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return 0.0F;
        }
        if (entity instanceof Player player) {
            if (player.getAbilities().invulnerable && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return 0.0F;
            }
            if (source.scalesWithDifficulty()) {
                amount = switch (player.level().getDifficulty()) {
                    case PEACEFUL -> 0.0F;
                    case EASY -> Math.min(amount / 2.0F + 1.0F, amount);
                    case NORMAL -> amount;
                    case HARD -> amount * 3.0F / 2.0F;
                };
            }
        }
        return Math.max(0.0F, amount);
    }
}
