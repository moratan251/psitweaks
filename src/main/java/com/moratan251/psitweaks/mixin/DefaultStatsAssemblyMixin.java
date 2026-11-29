package com.moratan251.psitweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.common.item.base.ModItems;
import vazkii.psi.common.item.component.DefaultStats;
import vazkii.psi.common.item.component.ItemCADComponent;

/**
 * Raises the potency of Psi's ebony and ivory psimetal assemblies. Psi keeps component stats in a static table that
 * {@link DefaultStats#registerAssemblyStats()} fills, so the new values are written right after it instead of in our
 * own setup, which may run before Psi's.
 */
@Mixin(value = DefaultStats.class, remap = false)
public abstract class DefaultStatsAssemblyMixin {
    private static final int EBONY_POTENCY = 450;
    private static final int IVORY_POTENCY = 400;

    @Inject(method = "registerAssemblyStats", at = @At("TAIL"))
    private static void psitweaks$raiseAssemblyPotency(CallbackInfo ci) {
        ItemCADComponent.addStatToStack(ModItems.cadAssemblyEbony, EnumCADStat.POTENCY, EBONY_POTENCY);
        ItemCADComponent.addStatToStack(ModItems.cadAssemblyIvory, EnumCADStat.POTENCY, IVORY_POTENCY);
    }
}
