package com.moratan251.psitweaks.common.spells.spellpiece.operator;

import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.piece.PieceOperator;

public abstract class PsitweaksPieceOperator extends PieceOperator {
    protected PsitweaksPieceOperator(Spell spell) {
        super(spell);
    }

}