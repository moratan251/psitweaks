package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.handler.MaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.network.MessageMaterialMutationSync;
import io.netty.buffer.Unpooled;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.MaterialMutatorBlockEntity;
import java.util.List;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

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

    /**
     * サーバーが送る表（{@link MessageMaterialMutationSync}）に物質変成機のレシピが入っていて、バイト列を通して受け取った
     * クライアント側の表から、JEI・EMI の一覧と機械のスロットの判定が作れる。クライアント側の表は終わりに空にする。
     */
    static void checkRecipesAreSentToClients(GameTestHelper helper) {
        List<MekanismMaterialMutationRecipeHandler.MachineRecipe> server = MekanismMaterialMutationRecipeHandler.getAllMachineRecipes();
        helper.assertTrue(!server.isEmpty(), "No Material Mutator recipe was loaded");
        MessageMaterialMutationSync sent = MessageMaterialMutationSync.of(MaterialMutationRecipeHandler.getAllMutationOutputs(),
                MekanismMaterialMutationRecipeHandler.machineEntriesForSync());
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        MessageMaterialMutationSync received;
        try {
            MessageMaterialMutationSync.STREAM_CODEC.encode(buf, sent);
            received = MessageMaterialMutationSync.STREAM_CODEC.decode(buf);
        } finally {
            buf.release();
        }
        helper.assertTrue(received.machineEntries().size() == server.size(),
                "The client got " + received.machineEntries().size() + " Material Mutator recipes of " + server.size());
        try {
            MaterialMutationRecipeHandler.applyClientMachineRecipes(received.machineEntries());
            List<RecipeHolder<ItemStackChemicalToItemStackRecipe>> shown = MaterialMutatorBlockEntity.getAllMutationMachineRecipeHolders();
            helper.assertTrue(shown.size() == server.size(),
                    "JEI and EMI would show " + shown.size() + " Material Mutator recipes of " + server.size());
            MekanismMaterialMutationRecipeHandler.MachineRecipe first = server.getFirst();
            ItemStack input = new ItemStack(first.input(), first.inputCount());
            ChemicalStack echo = new ChemicalStack(MekanismMaterialMutationRecipeHandler.getPsionicEchoChemicalHolder(), ECHO_PER_TICK);
            var clientRecipe = MekanismMaterialMutationRecipeHandler.findFirstMachineRecipe(input, echo, true);
            helper.assertTrue(clientRecipe != null && clientRecipe.id().equals(first.id())
                            && ItemStack.matches(clientRecipe.output(), first.output()) && clientRecipe.time() == first.time(),
                    "The client table must find the same recipe for " + input + ", found " + clientRecipe);
            helper.assertTrue(MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(input, true),
                    "The client table must accept the recipe's input in the machine slot");
        } finally {
            MaterialMutationRecipeHandler.clearClientRecipes();
        }
        helper.assertTrue(MaterialMutatorBlockEntity.getAllMutationMachineRecipeHolders().isEmpty(),
                "Logging out must empty the client table");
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
