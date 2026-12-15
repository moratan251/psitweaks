package com.moratan251.psitweaks.common.spells.spellpiece.trick;


import com.moratan251.psitweaks.common.entities.EntityTimeAccelerator;
import com.moratan251.psitweaks.common.spells.SpellBlockProtection;
import com.moratan251.psitweaks.common.spells.combat.CombatTrickStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;

import java.util.Optional;
import java.util.UUID;

public class PieceTrickTimeAccelerate extends PieceTrick {

    public static final String ERROR_OTHER_OWNER = "psitweaks.spellerror.time_accelerate_other_owner";
    private static final int MAX_POWER = 9;

    private SpellParam<Vector3> position;
    private SpellParam<Number> power;
    private SpellParam<Number> timeSeconds;

    public PieceTrickTimeAccelerate(Spell spell) {
        super(spell);

        // UI にも詠唱時と同じ威力上限を表示する。
        this.setStatLabel(EnumSpellStat.COST, new StatLabel(2).pow(new StatLabel("psi.spellparam.power", true).min(MAX_POWER))
                .mul("psi.spellparam.time", true).mul(4).floor());
        this.setStatLabel(EnumSpellStat.POTENCY, new StatLabel("psi.spellparam.power", true).min(MAX_POWER).mul(150).add(50).floor());
    }

    @Override
    public void initParams() {
        addParam(position = new ParamVector(SpellParam.GENERIC_NAME_POSITION, SpellParam.BLUE, false, false));
        addParam(power = new ParamNumber("psi.spellparam.power", SpellParam.RED, false, false)); // 整数想定
        addParam(timeSeconds = new ParamNumber("psi.spellparam.time", SpellParam.GREEN, false, false)); // 秒（整数）
    }

    @Override
    public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
        super.addToMetadata(meta);

        Double poweVal = (Double) getParamEvaluation(power);
        Double timeVal = (Double) getParamEvaluation(timeSeconds);

        if (poweVal == null || poweVal <= 0 || poweVal.intValue() != poweVal) {
            throw new SpellCompilationException(SpellCompilationException.NON_POSITIVE_INTEGER, x, y);
        }
        if (timeVal == null || timeVal <= 0 || timeVal.intValue() != timeVal) {
            throw new SpellCompilationException(SpellCompilationException.NON_POSITIVE_INTEGER, x, y);
        }

        int boundedPower = Math.min(MAX_POWER, poweVal.intValue());
        int seconds = timeVal.intValue();

        // ざっくり：倍率と秒数に比例して重くなるのでコストも比例
        meta.addStat(EnumSpellStat.COST, CombatTrickStats.stat(4.0 * (1 << boundedPower) * seconds));
        meta.addStat(EnumSpellStat.POTENCY, CombatTrickStats.stat(50.0 + boundedPower * 150.0));
    }

    @Override
    public Object execute(SpellContext context) throws SpellRuntimeException {
        Vector3 posVec = getParamValue(context, position);
        Number powerVal = getParamValue(context, power);
        Number timeVal = getParamValue(context, timeSeconds);

        if (posVec == null) throw new SpellRuntimeException(SpellRuntimeException.NULL_VECTOR);

        int requestedPower = powerVal.intValue();
        int seconds = timeVal.intValue();
        if (requestedPower < 0) throw new SpellRuntimeException(SpellRuntimeException.NON_POSITIVE_VALUE);
        if (seconds <= 0) throw new SpellRuntimeException(SpellRuntimeException.NON_POSITIVE_VALUE);

        if (!context.isInRadius(posVec)) {
            throw new SpellRuntimeException(SpellRuntimeException.OUTSIDE_RADIUS);
        }

        if (!(context.caster.level() instanceof ServerLevel level)) {
            return null;
        }

        BlockPos pos = posVec.toBlockPos();
        if (!level.isLoaded(pos)) {
            return null;
        }

        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        if (!SpellBlockProtection.mayUse(level, context.caster, InteractionHand.MAIN_HAND, hit)) {
            throw new SpellRuntimeException("psitweaks.spellerror.access_denied");
        }

        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);

        // 対象適性チェック（Time in a Bottle と同じ発想）
        if (be == null && !state.isRandomlyTicking()) {
            return null;
        }

        int rate = 1 << Math.min(MAX_POWER, requestedPower);
        int durationTicks = (int) Math.min(Integer.MAX_VALUE, seconds * 20L);
        UUID casterId = context.caster.getUUID();

        // 既存があるなら、倍率も残り時間も今回の詠唱のものにする。長いほうの時間を残すと、弱い倍率で長くかけてから
        // 強い倍率で短くかけ直すだけで、強い倍率を安いコストで長く続けられてしまう。
        Optional<EntityTimeAccelerator> existing =
                level.getEntitiesOfClass(EntityTimeAccelerator.class, new AABB(pos)).stream().findFirst();

        if (existing.isPresent()) {
            EntityTimeAccelerator entity = existing.get();
            if (entity.getOwnerUUID() != null && !casterId.equals(entity.getOwnerUUID())) {
                throw new SpellRuntimeException(ERROR_OTHER_OWNER);
            }
            entity.setOwnerUUID(casterId);
            entity.setTimeRate(rate);
            entity.setRemainingTime(durationTicks);
        } else {
            EntityTimeAccelerator entity = new EntityTimeAccelerator(level, pos);
            entity.setOwnerUUID(casterId);
            entity.setTimeRate(rate);
            entity.setRemainingTime(durationTicks);
            level.addFreshEntity(entity);
        }

        return null;
    }



}
