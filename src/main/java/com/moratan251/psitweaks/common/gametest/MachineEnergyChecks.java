package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.MaterialMutatorBlockEntity;
import mekanism.common.config.MekanismConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

/** Mekanism-only checks of the machines' power; call only when Mekanism is loaded. */
final class MachineEnergyChecks {
    private MachineEnergyChecks() {
    }

    /** The Material Mutator draws 100 times the Chemical Injection Chamber's configured usage (40,000 J/t by default). */
    static void checkMaterialMutatorUsage(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.get());
        if (!(helper.getBlockEntity(pos) instanceof MaterialMutatorBlockEntity tile)) {
            helper.fail("No Material Mutator tile");
            return;
        }
        long expected = MekanismConfig.usage.chemicalInjectionChamber.get() * 100L;
        long base = tile.getEnergyContainer().getBaseEnergyPerTick();
        helper.assertTrue(base == expected, "Material Mutator's base usage is " + base + " J/t, expected " + expected);
        long current = tile.getEnergyContainer().getEnergyPerTick();
        helper.assertTrue(current == expected, "Material Mutator without upgrades uses " + current + " J/t, expected " + expected);
    }
}
