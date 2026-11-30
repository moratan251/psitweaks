package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attachments.PsitweaksAttachments;
import com.moratan251.psitweaks.common.spells.combat.BarrierShield;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * The 1.20.1 stand-in for the 1.21 attachments keeps values per entity object. Forge 1.20.1 entities with the same id
 * are equal, as a respawned player is to the player that died, so the values must not be looked up by id. Saved values
 * go to the new player object after coming back from the End and are dropped on death, as in 1.21.1.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AttachmentGameTests {
    private static final String SAVED_SHIELD_KEY = Psitweaks.MOD_ID + ":barrier_shield";

    private AttachmentGameTests() {
    }

    @GameTest(template = "psi110_empty")
    public static void entitiesWithTheSameIdKeepTheirOwnValues(GameTestHelper helper) {
        Husk first = helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(1.5, 1.0, 1.5));
        Husk second = EntityType.HUSK.create(helper.getLevel());
        try {
            first.setNoAi(true);
            second.setId(first.getId());
            helper.assertTrue(first.equals(second), "Forge 1.20.1 entities with the same id should be equal");
            BarrierShield shield = new BarrierShield(6.0F, 6.0F, helper.getLevel().getGameTime() + 1200L, 0x55AAFF);
            PsitweaksAttachments.setData(first, PsitweaksAttachments.BARRIER_SHIELD, shield);
            PsitweaksAttachments.setData(first, PsitweaksAttachments.SOAK, 1234L);
            helper.assertTrue(!PsitweaksAttachments.hasData(second, PsitweaksAttachments.BARRIER_SHIELD)
                            && !PsitweaksAttachments.hasData(second, PsitweaksAttachments.SOAK),
                    "Another entity with the same id must not see the first one's shield or wet state");

            PsitweaksAttachments.setData(second, PsitweaksAttachments.SOAK, 99L);
            helper.assertTrue(PsitweaksAttachments.getData(first, PsitweaksAttachments.SOAK) == 1234L
                            && PsitweaksAttachments.getData(second, PsitweaksAttachments.SOAK) == 99L,
                    "Writing to the second entity must not change the first one");
            helper.succeed();
        } finally {
            first.discard();
            second.discard();
        }
    }

    @GameTest(template = "psi110_empty")
    public static void savedValuesFollowTheEndReturnButNotDeath(GameTestHelper helper) {
        Husk original = helper.spawnWithNoFreeWill(EntityType.HUSK, new Vec3(1.5, 1.0, 1.5));
        Husk afterDeath = EntityType.HUSK.create(helper.getLevel());
        Husk afterEnd = EntityType.HUSK.create(helper.getLevel());
        try {
            original.setNoAi(true);
            afterDeath.setId(original.getId());
            afterEnd.setId(original.getId());
            BarrierShield shield = new BarrierShield(6.0F, 6.0F, helper.getLevel().getGameTime() + 1200L, 0x55AAFF);
            PsitweaksAttachments.setData(original, PsitweaksAttachments.BARRIER_SHIELD, shield);
            PsitweaksAttachments.setData(original, PsitweaksAttachments.SOAK, 1234L);

            PsitweaksAttachments.copyToClone(original, afterDeath, true);
            helper.assertTrue(!PsitweaksAttachments.hasData(afterDeath, PsitweaksAttachments.BARRIER_SHIELD)
                            && !PsitweaksAttachments.hasData(afterDeath, PsitweaksAttachments.SOAK),
                    "A player who respawns after dying must not keep the shield or the wet state");

            PsitweaksAttachments.copyToClone(original, afterEnd, false);
            helper.assertTrue(shield.equals(PsitweaksAttachments.getData(afterEnd, PsitweaksAttachments.BARRIER_SHIELD))
                            && afterEnd.getPersistentData().contains(SAVED_SHIELD_KEY),
                    "A player back from the End must keep the saved shield");
            helper.assertTrue(!PsitweaksAttachments.hasData(afterEnd, PsitweaksAttachments.SOAK),
                    "The wet state is not saved, so it must not follow the player back from the End");
            helper.succeed();
        } finally {
            original.discard();
            afterDeath.discard();
            afterEnd.discard();
        }
    }
}
