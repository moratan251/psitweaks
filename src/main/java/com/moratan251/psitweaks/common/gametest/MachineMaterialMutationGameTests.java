package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 物質変成機（Mekanism）のレシピ。 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MachineMaterialMutationGameTests {
    private static final String TEMPLATE = "connector_empty";

    private MachineMaterialMutationGameTests() {
    }

    /** 変成 1 回で気化サイオニックエコーを毎 tick 10 mB、合わせて 2000 mB 使い、内部タンクに 1 回分が入る。 */
    @GameTest(template = TEMPLATE)
    public static void oneMutationUsesTwoThousandMillibucketsOfEcho(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            MachineMaterialMutationChecks.checkEchoPerMutation(helper);
        }
        helper.succeed();
    }

    /**
     * 物質変成機のレシピは、作動式: 物質変換の表と一緒にクライアントへ送られる。専用サーバーにつないだクライアントにはデータパックの表が
     * ないので、送られた表だけで JEI・EMI のレシピと機械のスロットの判定ができる。
     */
    @GameTest(template = TEMPLATE)
    public static void machineRecipesAreSentToClients(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            MachineMaterialMutationChecks.checkRecipesAreSentToClients(helper);
        }
        helper.succeed();
    }

    /** 変成中はエコーを毎 tick 少しずつ使い、終わりにまとめて使わない。 */
    @GameTest(template = TEMPLATE)
    public static void mutationUsesEchoEveryTick(GameTestHelper helper) {
        if (MekanismCompat.isMekanismLoaded()) {
            MachineMaterialMutationChecks.checkEchoIsUsedEveryTick(helper);
        } else {
            helper.succeed();
        }
    }
}
