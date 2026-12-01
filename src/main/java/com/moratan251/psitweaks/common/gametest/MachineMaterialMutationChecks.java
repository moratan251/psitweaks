package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.MaterialMutatorBlockEntity;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;

/** 物質変成機の確かめ。Mekanism のクラスを使うので、Mekanism があるときだけ呼ぶ。 */
final class MachineMaterialMutationChecks {
    /** 変成中に毎 tick 使う気化サイオニックエコー（mB）。 */
    private static final long ECHO_PER_TICK = 10L;
    /** 変成 1 回で使う気化サイオニックエコー（mB）。 */
    private static final long ECHO_PER_MUTATION = 2_000L;
    /** 毎 tick の消費を確かめるまでの tick 数。変成（200 tick）の途中。 */
    private static final int TICKS_BEFORE_CHECK = 50;

    private MachineMaterialMutationChecks() {
    }

    static void checkEchoPerMutation(GameTestHelper helper) {
        List<ItemStackChemicalToItemStackRecipe> recipes = MaterialMutatorBlockEntity.getAllMutationMachineRecipes(helper.getLevel());
        helper.assertTrue(!recipes.isEmpty(), "No Material Mutator recipe was loaded");
        for (ItemStackChemicalToItemStackRecipe recipe : recipes) {
            List<ChemicalStack> echo = recipe.getChemicalInput().getRepresentations();
            int ticks = MaterialMutatorBlockEntity.recipeTicks(recipe);
            long perTick = echo.size() == 1 ? echo.getFirst().getAmount() : 0L;
            helper.assertTrue(recipe.perTickUsage() && perTick == ECHO_PER_TICK && perTick * ticks == ECHO_PER_MUTATION,
                    "A Material Mutator recipe uses " + echo + (recipe.perTickUsage() ? " per tick for " + ticks + " ticks" : " once")
                            + " instead of " + ECHO_PER_TICK + " mB per tick, " + ECHO_PER_MUTATION + " mB in all");
        }
        MaterialMutatorBlockEntity tile = place(helper);
        if (tile == null) {
            return;
        }
        long capacity = tile.getChemicalTanks(null).getFirst().getCapacity();
        helper.assertTrue(capacity >= ECHO_PER_MUTATION, "The Material Mutator's echo tank holds only " + capacity + " mB");
    }

    /** 変成の途中で、エコーが経った tick の分だけ減っている。終わりにまとめて使わない。 */
    static void checkEchoIsUsedEveryTick(GameTestHelper helper) {
        List<ItemStackChemicalToItemStackRecipe> recipes = MaterialMutatorBlockEntity.getAllMutationMachineRecipes(helper.getLevel());
        helper.assertTrue(!recipes.isEmpty(), "No Material Mutator recipe was loaded");
        ItemStack input = recipes.getFirst().getItemInput().getRepresentations().getFirst().copy();
        MaterialMutatorBlockEntity tile = place(helper);
        if (tile == null) {
            return;
        }
        tile.getEnergyContainer().setEnergy(tile.getEnergyContainer().getMaxEnergy());
        IChemicalTank tank = tile.getChemicalTanks(null).getFirst();
        tank.setStack(new ChemicalStack(MekanismMaterialMutationRecipeHandler.getPsionicEchoChemicalHolder(), ECHO_PER_MUTATION));
        tile.getInventorySlots(null).getFirst().setStack(input);
        helper.runAfterDelay(TICKS_BEFORE_CHECK, () -> {
            long used = ECHO_PER_MUTATION - tank.getStored();
            long expected = ECHO_PER_TICK * TICKS_BEFORE_CHECK;
            helper.assertTrue(used >= expected - 2 * ECHO_PER_TICK && used <= expected + ECHO_PER_TICK,
                    "After " + TICKS_BEFORE_CHECK + " ticks the Material Mutator had used " + used + " mB of echo instead of about " + expected);
            helper.succeed();
        });
    }

    private static MaterialMutatorBlockEntity place(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.get());
        if (!(helper.getBlockEntity(pos) instanceof MaterialMutatorBlockEntity tile)) {
            helper.fail("No Material Mutator tile");
            return null;
        }
        return tile;
    }
}
