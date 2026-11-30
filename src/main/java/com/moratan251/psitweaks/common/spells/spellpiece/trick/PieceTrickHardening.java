package com.moratan251.psitweaks.common.spells.spellpiece.trick;


import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import net.minecraft.world.effect.MobEffect;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.StatLabel;
import vazkii.psi.common.spell.trick.potion.PieceTrickPotionBase;

public class PieceTrickHardening extends PieceTrickPotionBase {
    public PieceTrickHardening(Spell spell) {
        super(spell);
        setStatLabel(EnumSpellStat.POTENCY, new StatLabel("psi.spellparam.power", true).square()
                .mul("psi.spellparam.time", true).mul(5).add(20));
    }

    public MobEffect getPotion() {
        return PsitweaksEffects.HARDENING.get();
    }


}
