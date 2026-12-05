package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.chemicals.PsitweaksGases;
import com.moratan251.psitweaks.common.handler.MaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import com.moratan251.psitweaks.common.network.MessageMaterialMutationSync;
import io.netty.buffer.Unpooled;
import com.moratan251.psitweaks.common.recipe.MaterialMutationInjectingRecipe;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.TileEntityMaterialMutator;
import java.util.List;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.recipes.ItemStackGasToItemStackRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** 物質変成機の確かめ。Mekanism のクラスを使うので、Mekanism があるときだけ呼ぶ。 */
final class MachineMaterialMutationChecks {
    /** 変成 1 回で使う気化サイオニックエコー（mB）。1.20.1 では 1 tick ごとに分けて使う。 */
    private static final long ECHO_PER_MUTATION = 2_000L;

    private MachineMaterialMutationChecks() {
    }

    /**
     * サーバーが送る表（{@link MessageMaterialMutationSync}）に物質変成機のレシピが入っていて、バイト列を通して受け取った
     * クライアント側の表から、JEI の一覧と機械のスロットの判定が作れる。クライアント側の表は終わりに空にする。
     */
    static void checkRecipesAreSentToClients(GameTestHelper helper) {
        List<ItemStackGasToItemStackRecipe> server = MekanismMaterialMutationRecipeHandler.getAllMachineRecipes();
        helper.assertTrue(!server.isEmpty(), "No Material Mutator recipe was loaded");
        MessageMaterialMutationSync sent = MessageMaterialMutationSync.of(MaterialMutationRecipeHandler.getAllMutationOutputs(),
                MekanismMaterialMutationRecipeHandler.machineEntriesForSync());
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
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
            List<ItemStackGasToItemStackRecipe> shown = MekanismMaterialMutationRecipeHandler.getClientMachineRecipes();
            helper.assertTrue(shown.size() == server.size(),
                    "JEI would show " + shown.size() + " Material Mutator recipes of " + server.size());
            for (int i = 0; i < server.size(); i++) {
                ItemStackGasToItemStackRecipe expected = server.get(i);
                ItemStackGasToItemStackRecipe actual = shown.get(i);
                ItemStack input = expected.getItemInput().getRepresentations().get(0);
                GasStack echo = new GasStack(PsitweaksGases.PSIONIC_ECHO.get(), ECHO_PER_MUTATION);
                helper.assertTrue(actual.getId().equals(expected.getId()) && actual.test(input, echo)
                                && ItemStack.matches(actual.getOutput(input, echo), expected.getOutput(input, echo))
                                && ((MaterialMutationInjectingRecipe) actual).getProcessingTime()
                                == ((MaterialMutationInjectingRecipe) expected).getProcessingTime(),
                        "The client copy of " + expected.getId() + " differs");
                helper.assertTrue(MekanismMaterialMutationRecipeHandler.findFirstMachineRecipe(input, echo, true) != null
                                && MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(input, true),
                        "The client table must find a recipe for " + input);
            }
        } finally {
            MaterialMutationRecipeHandler.clearClientRecipes();
        }
        helper.assertTrue(MekanismMaterialMutationRecipeHandler.getClientMachineRecipes().isEmpty(),
                "Logging out must empty the client table");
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
