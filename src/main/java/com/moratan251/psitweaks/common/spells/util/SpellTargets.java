package com.moratan251.psitweaks.common.spells.util;

import com.moratan251.psitweaks.common.compat.PsiCapabilities;
import com.moratan251.psitweaks.common.spells.combat.Parades;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import vazkii.psi.api.spell.ISpellImmune;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * The target check of Psitweaks' tricks, the same as Psi's {@code verifyEntity} on 1.21.1. Psi 1.20.1 treats every
 * entity that cannot change dimension as immune, so a vehicle with a passenger (a ridden boat or horse) is refused while
 * a removed entity passes. Here, as on 1.21.1, a target is immune when it opts out of spells, when it is a boss that
 * cannot change dimension, when it rides something, when it sleeps, or when it is gone or dead.
 */
public final class SpellTargets {
    private SpellTargets() {
    }

    public static void verify(SpellContext context, @Nullable Entity entity) throws SpellRuntimeException {
        if (entity == null) {
            throw new SpellRuntimeException(SpellRuntimeException.NULL_TARGET);
        }
        if (Parades.decoyFacing(entity, context.caster) != null) {
            throw new SpellRuntimeException(Parades.ERROR_DISGUISED);
        }
        if (isImmune(entity)) {
            throw new SpellRuntimeException(SpellRuntimeException.IMMUNE_TARGET);
        }
    }

    private static boolean isImmune(Entity entity) {
        if (!entity.isAlive() || entity.isPassenger()) {
            return true;
        }
        if (entity instanceof LivingEntity living && living.isSleeping()) {
            return true;
        }
        // An entity that refuses to change dimension for its own reason (such as the Wither), not for riding.
        if (!entity.canChangeDimensions() && !entity.isVehicle()) {
            return true;
        }
        ISpellImmune immune = PsiCapabilities.spellImmune(entity);
        return immune != null && immune.isImmune();
    }
}
