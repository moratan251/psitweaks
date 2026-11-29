package com.moratan251.psitweaks.common.spells.spellpiece.trick;

import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.piece.PieceTrick;

public abstract class PsitweaksPieceTrick extends PieceTrick {
    protected PsitweaksPieceTrick(Spell spell) {
        super(spell);
    }

}