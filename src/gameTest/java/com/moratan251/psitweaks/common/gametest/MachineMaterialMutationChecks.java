package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.recipe.MaterialMutationInjectingRecipe;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.TileEntityMaterialMutator;
import java.util.List;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.recipes.ItemStackGasToItemStackRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

/** 物質変成機の確かめ。Mekanism のクラスを使うので、Mekanism があるときだけ呼ぶ。 */
final class MachineMaterialMutationChecks {
    /** 変成 1 回で使う気化サイオニックエコー（mB）。1.20.1 では 1 tick ごとに分けて使う。 */
    private static final long ECHO_PER_MUTATION = 2_000L;

    private MachineMaterialMutationChecks() {
    }

    static void checkEchoPerMutation(GameTestHelper helper) {
        List<ItemStackGasToItemStackRecipe> recipes = MekanismMaterialMutationRecipeHandler.getAllMachineRecipes();
        helper.assertTrue(!recipes.isEmpty(), "No Material Mutator recipe was loaded");
        for (ItemStackGasToItemStackRecipe recipe : recipes) {
            List<GasStack> echo = recipe.getChemicalInput().getRepresentations();
            int ticks = recipe instanceof MaterialMutationInjectingRecipe timed ? timed.getProcessingTime() : 0;
            long total = echo.size() == 1 ? echo.get(0).getAmount() * ticks : 0L;
            helper.assertTrue(total == ECHO_PER_MUTATION,
                    recipe.getId() + " uses " + total + " mB of echo per mutation instead of " + ECHO_PER_MUTATION);
        }
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.getBlock());
        if (!(helper.getBlockEntity(pos) instanceof TileEntityMaterialMutator tile)) {
            helper.fail("No Material Mutator tile");
            return;
        }
        long capacity = tile.getGasTanks(null).get(0).getCapacity();
        helper.assertTrue(capacity >= ECHO_PER_MUTATION, "The Material Mutator's echo tank holds only " + capacity + " mB");
    }
}
