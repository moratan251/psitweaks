package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.compat.BlockResourceMekanism;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;

/** Chemical tag patterns of the Ideaspace and block resource filters. Loaded only when Mekanism is present. */
final class ResourceTagChemicalChecks {
    private ResourceTagChemicalChecks() {
    }

    static void run(GameTestHelper helper) {
        // Mekanism 10.4 has no gaseous tag; its infuse type tags (such as mekanism:carbon) are chemical tags too.
        var carbon = ResourceLocation.fromNamespaceAndPath("mekanism", "carbon");
        var redstone = ResourceLocation.fromNamespaceAndPath("mekanism", "redstone");
        var carbonTag = BlockResourceMekanism.chemicalFilter("#mekanism:carbon");
        helper.assertTrue(carbonTag.test(carbon) && !carbonTag.test(redstone), "#mekanism:carbon must match carbon only");
        var anyNamespace = BlockResourceMekanism.chemicalFilter("#carbon");
        helper.assertTrue(anyNamespace.test(carbon), "#carbon must match the tag path in any namespace");
        helper.assertTrue(BlockResourceMekanism.chemicalFilter("carbon").test(carbon),
                "An ID pattern must still match the chemical ID");
    }
}
