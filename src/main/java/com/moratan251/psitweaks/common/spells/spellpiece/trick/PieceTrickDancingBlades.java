package com.moratan251.psitweaks.common.spells.spellpiece.trick;

import com.moratan251.psitweaks.common.entities.combat.EntityDancingBlade;
import com.moratan251.psitweaks.common.items.BladePouches;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.RequiredItemPiece;
import com.moratan251.psitweaks.common.spells.combat.AttackRules;
import com.moratan251.psitweaks.common.spells.combat.CombatEffects;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.StatLabel;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.piece.PieceTrick;

/**
 * Deploys every sword in the caster's Blade Pouch (up to five) as a spectral blade circling the caster. Each one darts
 * at a hostile creature nearby and cuts it as its sword would, three times, then fades; all of them fade after fifteen
 * seconds at most. The swords stay in the pouch and lose no durability; a sword with no durability left (a broken
 * psimetal sword) is not deployed. With a non-zero Indiscriminate input the blades go after any creature instead (see
 * {@link CombatSpellHelper#isIndiscriminateTarget}). A player caster steers the blades by looking and sneaking (see
 * {@link EntityDancingBlade}).
 */
public class PieceTrickDancingBlades extends PieceTrick implements RequiredItemPiece {
    /** Fixed, since how many swords the pouch holds is only known when the spell runs: sized for a full pouch. */
    public static final int POTENCY = 900;
    public static final int COST = 2400;

    private SpellParam<Number> indiscriminate;

    public PieceTrickDancingBlades(Spell spell) {
        super(spell);
        setStatLabel(EnumSpellStat.POTENCY, new StatLabel(POTENCY));
        setStatLabel(EnumSpellStat.COST, new StatLabel(COST));
    }

    @Override
    public void initParams() {
        addParam(indiscriminate = new ParamNumber(PsitweaksSpellParams.INDISCRIMINATE, SpellParam.PURPLE, true, false));
    }

    @Override
    public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
        super.addToMetadata(meta);
        meta.addStat(EnumSpellStat.POTENCY, POTENCY);
        meta.addStat(EnumSpellStat.COST, COST);
    }

    @Override
    public ItemLike getRequiredItem() {
        return PsitweaksItems.BLADE_POUCH.get();
    }

    @Override
    public Object execute(SpellContext context) throws SpellRuntimeException {
        Optional<ItemStack> pouch = BladePouches.findActive(context.caster);
        if (pouch.isEmpty()) {
            throw requiredItemMissing();
        }
        List<ItemStack> swords = BladePouches.deployableSwords(pouch.get());
        if (swords.isEmpty()) {
            throw requiredItemEmpty();
        }
        if (!(context.caster.level() instanceof ServerLevel level)) {
            return null;
        }
        CombatSpellHelper.optionalPosition(context, null);
        AttackRules.Options options = AttackRules.Options.from(context);
        boolean anyCreature = AttackRules.isIndiscriminate(getParamValue(context, indiscriminate));
        int color = CombatSpellHelper.spellColor(context.caster);
        // Recasting replaces the caster's earlier blades instead of piling more up.
        for (EntityDancingBlade old : EntityDancingBlade.bladesOf(level, context.caster)) {
            old.discard();
        }
        for (int i = 0; i < swords.size(); i++) {
            EntityDancingBlade blade = new EntityDancingBlade(level, context.caster, i, swords.size());
            blade.configure(context.caster, options, 0.0F, color);
            blade.setSword(swords.get(i));
            blade.setIndiscriminate(anyCreature);
            level.addFreshEntity(blade);
        }
        CombatEffects.sound(level, context.caster.position(), SoundEvents.TRIDENT_RETURN, 0.9F, 1.3F);
        CombatEffects.sound(level, context.caster.position(), SoundEvents.ENCHANTMENT_TABLE_USE, 0.8F, 1.6F);
        return null;
    }
}
