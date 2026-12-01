package com.moratan251.psitweaks.common.spells.combat;

import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * End Crystals as targets of attack spells ({@link AttackRules}). Vanilla breaks a crystal with any hit it is not immune
 * to, and the crystal then explodes (power 6, breaking blocks) unless an explosion broke it. In the End the dragon fight
 * hears of it as of any other broken crystal: the dragon takes 10 damage when the crystal healing it breaks, and
 * breaking one of the four crystals respawning the dragon stops the respawn.
 * <ul>
 * <li>Who may break one ({@link #canBreak}): an attack whose caster is there, so that the explosion is the caster's;
 *     a crystal made invulnerable (the pillars' while the dragon is being summoned) is left alone.</li>
 * <li>How ({@link #asTheCasters}): the hit always counts as the caster's attack, and fire attacks break it too, though the
 *     crystal shrugs off fire (it sits in fire in the End).</li>
 * <li>The explosion spares whom the attack spares ({@link AttackRules#canHarm}): the caster, the caster's pets and
 *     allies, and players under Safe to Players ({@link #spareTheCastersSide}).</li>
 * <li>Auto-aimed attacks go for the crystals the world made by themselves ({@link #isHostile}), and for placed ones
 *     only when indiscriminate.</li>
 * </ul>
 */
public final class EndCrystals {
    /** The crystal an attack is breaking right now: vanilla sets its explosion off inside {@link EndCrystal#hurt}. */
    private static final ThreadLocal<Blast> BREAKING = new ThreadLocal<>();

    private EndCrystals() {
    }

    /**
     * Whether an attack of {@code caster} may break the crystal: the caster must be there (a gone caster's circles and
     * zones leave crystals alone, as the explosion would be no one's), and the crystal must not be invulnerable.
     */
    public static boolean canBreak(@Nullable LivingEntity caster, EndCrystal crystal) {
        return caster != null && crystal.isAlive() && !crystal.isInvulnerable();
    }

    /**
     * Whether auto-aimed attacks go for the crystal without the indiscriminate input: a crystal the world made, which
     * shows its bedrock base (the pillars' in the End, healing the dragon). A crystal placed from the item has none, as
     * players place them to respawn the dragon or as decoration.
     */
    public static boolean isHostile(EndCrystal crystal) {
        return crystal.showsBottom();
    }

    /**
     * Runs {@code hit}, an attack of {@code caster} breaking the crystal ({@link EndCrystal#hurt} with
     * {@link #asTheCasters}, which {@link #canBreak} allowed), so that the explosion it sets off spares the caster's side
     * ({@link #spareTheCastersSide}). {@link AttackRules#harm} is the way to call it.
     *
     * @return what {@code hit} returned: whether the crystal took the hit
     */
    static boolean whileBreaking(EndCrystal crystal, LivingEntity caster, AttackRules.Options options, BooleanSupplier hit) {
        Blast outer = BREAKING.get();
        BREAKING.set(new Blast(crystal, caster, options));
        try {
            return hit.getAsBoolean();
        } finally {
            if (outer == null) {
                BREAKING.remove();
            } else {
                BREAKING.set(outer);
            }
        }
    }

    /**
     * The hit on the crystal as the caster's attack: {@code source} with the caster as its attacker when it has none, so
     * the explosion and the dragon fight count it as the caster's; a fire hit counts as magic instead, which the crystal
     * is not immune to.
     */
    static DamageSource asTheCasters(EndCrystal crystal, LivingEntity caster, DamageSource source) {
        boolean fire = source.is(DamageTypeTags.IS_FIRE);
        if (!fire && source.getEntity() != null) {
            return source;
        }
        Entity attacker = source.getEntity() != null ? source.getEntity() : caster;
        return fire
                ? new DamageSource(crystal.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.INDIRECT_MAGIC), source.getDirectEntity(), attacker)
                : new DamageSource(source.typeHolder(), source.getDirectEntity(), attacker);
    }

    /**
     * Keeps the explosion of a crystal an attack is breaking ({@link #whileBreaking}) off the creatures the attack spares
     * ({@link AttackRules#canHarm}: the caster, the caster's pets and allies, armour stands, and players under Safe to
     * Players). Everything else is blown as vanilla blows it: other creatures, the dragon, items and other crystals.
     */
    public static void spareTheCastersSide(ExplosionEvent.Detonate event) {
        Blast blast = BREAKING.get();
        if (blast == null || event.getExplosion().getDirectSourceEntity() != blast.crystal()) {
            return;
        }
        event.getAffectedEntities().removeIf(blast::spares);
    }

    private record Blast(EndCrystal crystal, LivingEntity caster, AttackRules.Options options) {
        boolean spares(Entity entity) {
            Entity whole = AttackRules.wholeEntity(entity);
            return whole instanceof LivingEntity && !AttackRules.canHarm(caster, whole, options);
        }
    }
}
