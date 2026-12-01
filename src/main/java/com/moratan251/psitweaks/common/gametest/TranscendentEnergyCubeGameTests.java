package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Transcendent Energy Cube, a see-through frame like Mekanism's energy cubes. */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TranscendentEnergyCubeGameTests {
    @GameTest(template = "connector_empty")
    public static void neighbourFacesStayVisible(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            TranscendentEnergyCubeChecks.checkNeighbourFacesStayVisible(helper);
        }
        helper.succeed();
    }
}
