package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ICADComponent;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.base.ModItems;

/** CAD assembly stats: Psi's ebony and ivory assemblies raised by a mixin, and Psitweaks' own assemblies. */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PsiCadAssemblyGameTests {
    private PsiCadAssemblyGameTests() {
    }

    /** Only the potency of ebony and ivory goes up. Efficiency stays Psi's, and plain psimetal is untouched. */
    @GameTest(template = "psi110_empty")
    public static void ebonyAndIvoryAssembliesUseRaisedPotency(GameTestHelper helper) {
        checkAssembly(helper, ModItems.cadAssemblyEbony, 450, 90);
        checkAssembly(helper, ModItems.cadAssemblyIvory, 400, 95);
        checkAssembly(helper, ModItems.cadAssemblyPsimetal, 250, 85);
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void psitweaksAssembliesMatchTheMainLine(GameTestHelper helper) {
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_ALLOY_PSION.get(), 60, 250);
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_CHAOTIC_PSIMETAL.get(), 600, 110);
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_FLASHMETAL.get(), 800, 125);
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get(), 1200, 135);
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get(), 1000, 150);
        checkAssembly(helper, PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get(), 1500, 175);
        helper.succeed();
    }

    private static void checkAssembly(GameTestHelper helper, Item item, int potency, int efficiency) {
        ItemStack assembly = new ItemStack(item);
        ICADComponent component = (ICADComponent) item;
        int definedPotency = component.getCADStatValue(assembly, EnumCADStat.POTENCY);
        int definedEfficiency = component.getCADStatValue(assembly, EnumCADStat.EFFICIENCY);
        helper.assertTrue(definedPotency == potency && definedEfficiency == efficiency,
                item + " must have potency " + potency + " / efficiency " + efficiency
                        + ", got " + definedPotency + " / " + definedEfficiency);

        ItemStack cad = ItemCAD.makeCAD(assembly.copy());
        int cadPotency = ((ICAD) cad.getItem()).getStatValue(cad, EnumCADStat.POTENCY);
        helper.assertTrue(cadPotency == potency, "A CAD built on " + item + " must have potency " + potency
                + ", got " + cadPotency);
    }
}
