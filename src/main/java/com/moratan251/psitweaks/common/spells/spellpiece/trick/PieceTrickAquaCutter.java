package com.moratan251.psitweaks.common.spells.spellpiece.trick;

import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.spells.SpellSafetyUtils;
import com.moratan251.psitweaks.common.config.PsitweaksConfig;
import com.moratan251.psitweaks.common.entities.EntityAquaCutterProjectile;
import com.moratan251.psitweaks.common.handler.AquaCutterProjectileHandler;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.StatLabel;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;
import com.moratan251.psitweaks.common.spells.SpellSafetyUtils;

/**
 * Fires a water blade from Position along Direction. Both are optional: without Position the blade leaves from the
 * caster's eyes, and without Direction it flies the way the caster looks.
 */
public class PieceTrickAquaCutter extends PieceTrick {

    private static final double MIN_POWER = 0.1;
    private static final float BASE_DAMAGE = 2.0F;
    private static final float DAMAGE_PER_POWER = 3.0F;
    private static final double POTENCY_PER_POWER = 90.0;

    private SpellParam<Vector3> position;
    private SpellParam<Vector3> direction;
    private SpellParam<Number> power;

    public PieceTrickAquaCutter(Spell spell) {
        super(spell);
        setStatLabel(EnumSpellStat.POTENCY, new StatLabel("psi.spellparam.power", true).max(0.1).mul(POTENCY_PER_POWER).floor());
        setStatLabel(EnumSpellStat.COST, new StatLabel("psi.spellparam.power", true).max(0.1).mul(200).add(200).floor());
    }

    @Override
    public void initParams() {
        addParam(position = new ParamVector(SpellParam.GENERIC_NAME_POSITION, SpellParam.BLUE, true, false));
        addParam(direction = new ParamVector(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GREEN, true, false));
        addParam(power = new ParamNumber("psi.spellparam.power", SpellParam.RED, false, true));
    }

    @Override
    public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
        super.addToMetadata(meta);
        Double powerVal = getParamEvaluation(power);
        if (powerVal == null || powerVal <= 0.0) {
            throw new SpellCompilationException(SpellCompilationException.NON_POSITIVE_VALUE, x, y);
        }

        powerVal = Math.max(MIN_POWER, powerVal);
        meta.addStat(EnumSpellStat.POTENCY, (int) (powerVal * POTENCY_PER_POWER));
        meta.addStat(EnumSpellStat.COST, (int) (200 + powerVal * 200));
    }

    @Override
    public Object execute(SpellContext context) throws SpellRuntimeException {
        double powerVal = getParamValue(context, power).doubleValue();
        if (powerVal <= 0.0) {
            throw new SpellRuntimeException(SpellRuntimeException.NON_POSITIVE_VALUE);
        }
        Vec3 from = CombatSpellHelper.optionalPosition(context, getParamValue(context, position));
        Vec3 aim = CombatSpellHelper.optionalDirection(getParamValue(context, direction));

        Level level = context.caster.level();
        if (level.isClientSide) {
            return null;
        }

        float damage = (float) (BASE_DAMAGE + powerVal * DAMAGE_PER_POWER);
        float finalDamage = AttackRules.scale(damage, PsitweaksConfig.COMMON.aquaCutterDamageMultiplier.get(), context.caster);
        float velocity = 1.8F + (float) (powerVal * 0.3);

        EntityAquaCutterProjectile projectile = new EntityAquaCutterProjectile(level, context.caster);
        Vec3 look = aim != null ? aim : context.caster.getLookAngle();
        if (from != null) {
            CombatSpellHelper.placeCentered(projectile, from);
        } else {
            projectile.setPos(context.caster.getX(), context.caster.getEyeY() - 0.1, context.caster.getZ());
        }
        projectile.shoot(look.x, look.y, look.z, velocity, 0.0F);
        projectile.setColor(CombatSpellHelper.spellColor(context.caster));

        CompoundTag data = projectile.getPersistentData();
        data.putBoolean(AquaCutterProjectileHandler.TAG_AQUA_CUTTER, true);
        data.putFloat(AquaCutterProjectileHandler.TAG_AQUA_CUTTER_DAMAGE, finalDamage);
        data.putBoolean(SpellSafetyUtils.NBT_SAFE_TO_PLAYERS, SpellSafetyUtils.hasSafeToPlayers(context));

        level.addFreshEntity(projectile);
        Vec3 soundAt = from != null ? from : context.caster.position();
        level.playSound(null, soundAt.x, soundAt.y, soundAt.z,
                SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.6F, 1.3F);

        if (level instanceof ServerLevel serverLevel) {
            // Spray where the blade leaves: a little in front of the caster's face, or of the position.
            Vec3 muzzle = (from != null ? from : context.caster.getEyePosition()).add(look.scale(0.8));
            serverLevel.sendParticles(ParticleTypes.SPLASH, muzzle.x, muzzle.y, muzzle.z,
                    10, 0.15, 0.15, 0.15, 0.05);
        }

        return null;
    }
}
