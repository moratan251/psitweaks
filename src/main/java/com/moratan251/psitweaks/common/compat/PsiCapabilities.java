package com.moratan251.psitweaks.common.compat;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.cad.IPsiBarDisplay;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.api.spell.ISpellImmune;
import vazkii.psi.api.spell.detonator.IDetonationHandler;

/** Psi's capabilities, looked up the way the 1.21.1 Psi API does it: the handler, or null when there is none. */
public final class PsiCapabilities {
    private PsiCapabilities() {
    }

    @Nullable
    public static ISpellImmune spellImmune(Entity entity) {
        return entity.getCapability(PsiAPI.SPELL_IMMUNE_CAPABILITY).resolve().orElse(null);
    }

    @Nullable
    public static IDetonationHandler detonationHandler(Entity entity) {
        return entity.getCapability(PsiAPI.DETONATION_HANDLER_CAPABILITY).resolve().orElse(null);
    }

    @Nullable
    public static IPsiBarDisplay psiBarDisplay(ItemStack stack) {
        return stack.getCapability(PsiAPI.PSI_BAR_DISPLAY_CAPABILITY).resolve().orElse(null);
    }

    @Nullable
    public static ISpellAcceptor spellAcceptor(ItemStack stack) {
        return stack.getCapability(PsiAPI.SPELL_ACCEPTOR_CAPABILITY).resolve().orElse(null);
    }

    @Nullable
    public static ICADData cadData(ItemStack stack) {
        return stack.getCapability(PsiAPI.CAD_DATA_CAPABILITY).resolve().orElse(null);
    }

    @Nullable
    public static ISocketable socketable(ItemStack stack) {
        return stack.getCapability(PsiAPI.SOCKETABLE_CAPABILITY).resolve().orElse(null);
    }
}
