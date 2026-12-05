package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.handler.MekanismMaterialMutationRecipeHandler;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 物質変成機（Mekanism）のレシピの表。 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineMaterialMutationGameTests {
    private static final String TEMPLATE = "connector_empty";

    private MachineMaterialMutationGameTests() {
    }

    /**
     * 出力が Mekanism Generators の発電機の項目は、Generators がないときだけ飛ばし、ほかの項目は読む。以前は Generators がないと
     * 読み込みで例外が出て、ワールドが開けなかった（このテストのサーバーも起動しなかった）。
     */
    @GameTest(template = TEMPLATE)
    public static void machineRecipesSkipOnlyOutputsOfMissingMods(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            helper.assertTrue(MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(new ItemStack(Items.OBSIDIAN)),
                    "The machine recipe for Obsidian (a vanilla output) was not loaded");
            boolean generators = ModList.get().isLoaded("mekanismgenerators");
            boolean campfire = MekanismMaterialMutationRecipeHandler.containsMachineRecipeInput(new ItemStack(Items.CAMPFIRE));
            helper.assertTrue(campfire == generators, generators
                    ? "The machine recipe for the Heat Generator was not loaded although Mekanism Generators is installed"
                    : "The machine recipe for the Heat Generator was loaded without Mekanism Generators");
        }
        helper.succeed();
    }

    /**
     * 物質変成機のレシピは、作動式: 物質変換の表と一緒にクライアントへ送られる。専用サーバーにつないだクライアントにはデータパックの表が
     * ないので、送られた表だけで JEI のレシピと機械のスロットの判定ができる。
     */
    @GameTest(template = TEMPLATE)
    public static void machineRecipesAreSentToClients(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            MachineMaterialMutationChecks.checkRecipesAreSentToClients(helper);
        }
        helper.succeed();
    }

    /** 変成 1 回（200 tick）で気化サイオニックエコーを 2000 mB 使い、内部タンクに 1 回分が入る。 */
    @GameTest(template = TEMPLATE)
    public static void oneMutationUsesTwoThousandMillibucketsOfEcho(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            MachineMaterialMutationChecks.checkEchoPerMutation(helper);
        }
        helper.succeed();
    }
}
