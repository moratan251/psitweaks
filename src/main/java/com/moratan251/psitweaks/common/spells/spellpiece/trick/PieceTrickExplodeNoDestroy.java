package com.moratan251.psitweaks.common.spells.spellpiece.trick;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;


public class PieceTrickExplodeNoDestroy extends PieceTrick {
    /** The explosion this trick is setting off, read by {@link #keepItems}. */
    private static final ThreadLocal<Blast> BLASTING = new ThreadLocal<>();

    SpellParam<Vector3> position;
    SpellParam<Number> power;

    public PieceTrickExplodeNoDestroy(Spell spell) {
        super(spell);
        this.setStatLabel(EnumSpellStat.POTENCY, (new StatLabel("psi.spellparam.power", true)).max((double)0.5F).mul((double)70.0F).floor());
        this.setStatLabel(EnumSpellStat.COST, (new StatLabel("psi.spellparam.power", true)).max((double)0.5F).mul((double)210.0F).floor());
    }

    public void initParams() {
        this.addParam(this.position = new ParamVector("psi.spellparam.position", SpellParam.BLUE, false, false));
        this.addParam(this.power = new ParamNumber("psi.spellparam.power", SpellParam.RED, false, true));
    }

    public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
        super.addToMetadata(meta);
        Double powerVal = (Double)this.getParamEvaluation(this.power);
        if (powerVal != null && !(powerVal <= (double)0.0F)) {
            powerVal = Math.max((double)0.5F, powerVal);
            meta.addStat(EnumSpellStat.POTENCY, (int)(powerVal * (double)70.0F));
            meta.addStat(EnumSpellStat.COST, (int)(powerVal * (double)210.0F));
        } else {
            throw new SpellCompilationException("psi.spellerror.nonpositivevalue", this.x, this.y);
        }
    }

    public Object execute(SpellContext context) throws SpellRuntimeException {
        Vector3 positionVal = (Vector3)this.getParamValue(context, this.position);
        double powerVal = ((Number)this.getParamValue(context, this.power)).doubleValue();
        if (positionVal == null) {
            throw new SpellRuntimeException("psi.spellerror.nullvector");
        } else if (!context.isInRadius(positionVal)) {
            throw new SpellRuntimeException("psi.spellerror.outsideradius");
        } else {
            Entity source = context.focalPoint;
            Blast outer = BLASTING.get();
            BLASTING.set(new Blast(source, (float)powerVal));
            try {
                source.getCommandSenderWorld().explode(source, positionVal.x, positionVal.y, positionVal.z, (float)powerVal, Level.ExplosionInteraction.NONE);
            } finally {
                if (outer == null) {
                    BLASTING.remove();
                } else {
                    BLASTING.set(outer);
                }
            }
            return null;
        }
    }

    /**
     * Keeps dropped items and experience orbs from being destroyed by this trick's explosion. They are taken out of the
     * entities the explosion hits, so they take no damage, and then pushed as vanilla pushes them. 1.21.1 does the same
     * with {@code ExplosionDamageCalculator.shouldDamageEntity}, which 1.20.1 does not have.
     */
    public static void keepItems(ExplosionEvent.Detonate event) {
        Blast blast = BLASTING.get();
        Explosion explosion = event.getExplosion();
        if (blast == null || explosion.getDirectSourceEntity() != blast.source()) {
            return;
        }
        Vec3 center = explosion.getPosition();
        double diameter = blast.radius() * 2.0;
        event.getAffectedEntities().removeIf(entity -> {
            if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrb)) {
                return false;
            }
            push(entity, center, diameter);
            return true;
        });
    }

    /** The push of {@code Explosion.explode} for an entity that is not living. */
    private static void push(Entity entity, Vec3 center, double diameter) {
        if (entity.ignoreExplosion() || diameter <= 0.0) {
            return;
        }
        double distance = Math.sqrt(entity.distanceToSqr(center)) / diameter;
        if (distance > 1.0) {
            return;
        }
        Vec3 away = new Vec3(entity.getX() - center.x, entity.getEyeY() - center.y, entity.getZ() - center.z);
        double length = away.length();
        if (length == 0.0) {
            return;
        }
        double strength = (1.0 - distance) * Explosion.getSeenPercent(center, entity);
        entity.setDeltaMovement(entity.getDeltaMovement().add(away.scale(strength / length)));
    }

    private record Blast(Entity source, float radius) {
    }
}
