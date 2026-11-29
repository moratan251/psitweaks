package com.moratan251.psitweaks.common.spells.spellpiece.selector;

import com.moratan251.psitweaks.api.PsitweaksPlainValues;
import com.moratan251.psitweaks.common.caster.CasterIds;
import com.moratan251.psitweaks.common.spells.combat.CombatTrickStats;
import com.moratan251.psitweaks.common.spells.memory.CadPlainMemory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.piece.PieceSelector;

import java.util.UUID;
import com.moratan251.psitweaks.common.spells.combat.CombatTrickStats;

public class PieceSelectorStoredEntity extends PieceSelector {

    SpellParam<Number> number;

    public PieceSelectorStoredEntity(Spell spell) {
        super(spell);
    }

    @Override
    public void initParams() {
        addParam(number = new ParamNumber("psi.spellparam.number", SpellParam.GREEN, false, false));
    }

    @Override
    public Class<?> getEvaluationType() {
        return Entity.class;
    }

    @Override
    public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
        super.addToMetadata(meta);
        Double numberVal = (Double) getParamEvaluation(number);
        if (numberVal != null && numberVal > 0D && numberVal == numberVal.intValue()) {
            meta.addStat(EnumSpellStat.POTENCY, CombatTrickStats.stat(numberVal * 6.0));
        } else {
            throw new SpellCompilationException("psi.spellerror.nonpositiveinteger", x, y);
        }
    }

    @Override
    public Object execute(SpellContext context) throws SpellRuntimeException {
        int internalSlot = CadPlainMemory.internalSlot(this.getParamValue(context, this.number));
        if (CadPlainMemory.isSlotLocked(context, internalSlot)) {
            throw new SpellRuntimeException("psi.spellerror.lockedmemory");
        }

        String uuidStr = (String) CadPlainMemory.read(context, internalSlot, PsitweaksPlainValues.STRING);
        if (uuidStr.isEmpty()) {
            return null;
        }

        Entity entity;
        try {
            UUID uuid = UUID.fromString(uuidStr);
            entity = CasterIds.find((ServerLevel) context.caster.level(), uuid);
        } catch (Exception e) {
            return null;
        }
        // ほかの取得子と同じく術式の射程の中だけで見つかる。射程の外まで取れると、位置・持ち物・NBT を読む演算子で
        // 同じ次元のどこにいる相手でも追えてしまう（サードアイデバイスを着けていれば今までどおり遠くも取れる）。
        return entity != null && context.isInRadius(entity) ? entity : null;
    }
}
