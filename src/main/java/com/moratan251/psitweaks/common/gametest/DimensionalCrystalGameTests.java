package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.handler.DimensionalCrystalDropHandler;
import com.moratan251.psitweaks.common.handler.PsitweaksAdvancements;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.spells.util.SpellPsiRefundLedger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.spell.PreSpellCastEvent;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCastEvent;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.core.handler.PlayerData;
import vazkii.psi.common.core.handler.PlayerDataHandler;

/**
 * The Dimensional Crystal always glints. A cast that yields one rings an amethyst chime, says so above the hotbar and awards the
 * hidden advancement.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DimensionalCrystalGameTests {
    /** Enough Psi that the drop chance reaches 1. */
    private static final int CERTAIN_COST = 2_000_000;

    private DimensionalCrystalGameTests() {
    }

    @GameTest(template = "psi110_empty")
    public static void crystalGlintsAndAnnouncesItsDrop(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(PsitweaksItems.DIMENSIONAL_CRYSTAL.get()).hasFoil(), "The Dimensional Crystal must always glint");

        List<SoundEvent> sounds = new ArrayList<>();
        List<Component> messages = new ArrayList<>();
        List<Boolean> onActionBar = new ArrayList<>();
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "dimensional-crystal")) {
            @Override
            public void playNotifySound(SoundEvent sound, SoundSource source, float volume, float pitch) {
                sounds.add(sound);
            }

            @Override
            public void displayClientMessage(Component message, boolean actionBar) {
                messages.add(message);
                onActionBar.add(actionBar);
            }
        };
        Spell spell = new Spell();
        SpellContext context = new SpellContext().setPlayer(player);
        DimensionalCrystalDropHandler.onPreSpellCast(new PreSpellCastEvent(CERTAIN_COST, 0.0F, 0, 0, spell, context, player,
                null, ItemStack.EMPTY, ItemStack.EMPTY));
        DimensionalCrystalDropHandler.onSpellCast(new SpellCastEvent(spell, context, player, null, ItemStack.EMPTY, ItemStack.EMPTY));

        helper.assertTrue(player.getInventory().countItem(PsitweaksItems.DIMENSIONAL_CRYSTAL.get()) == 1,
                "A cast with a certain chance must give one crystal");
        helper.assertTrue(sounds.equals(List.of(SoundEvents.AMETHYST_BLOCK_RESONATE)), "The drop must ring one amethyst chime: " + sounds);
        helper.assertTrue(messages.size() == 1 && messages.get(0).getContents() instanceof TranslatableContents contents
                        && contents.getKey().equals("message.psitweaks.dimensional_crystal.obtained"),
                "The drop must show one message: " + messages);
        helper.assertTrue(onActionBar.equals(List.of(true)), "The message must go above the hotbar, not to chat");
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void crystalFromACastAwardsTheHiddenAdvancement(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "dimensional-crystal-advancement", new Vec3(0.5, 1.0, 0.5));
        try {
            var advancement = helper.getLevel().getServer().getAdvancements().get(PsitweaksAdvancements.DIMENSIONAL_CRYSTAL_FROM_CAST);
            helper.assertTrue(advancement != null, "The Dimensional Crystal advancement is missing");
            player.getInventory().add(new ItemStack(PsitweaksItems.DIMENSIONAL_CRYSTAL.get()));
            helper.assertTrue(!player.getAdvancements().getOrStartProgress(advancement).isDone(),
                    "Holding a crystal that no cast gave must not award the advancement");

            castWithCertainDrop(player);
            helper.assertTrue(player.getAdvancements().getOrStartProgress(advancement).isDone(),
                    "A crystal from a cast must award the advancement");
            helper.succeed();
        } finally {
            GameTestPlayers.remove(helper, player);
        }
    }

    /**
     * The chance follows the Psi a cast consumed: what a Flex trick hands back for the tricks it skipped
     * ({@link SpellPsiRefundLedger}) does not count.
     */
    @GameTest(template = "psi110_empty")
    public static void refundedPsiDoesNotCountTowardTheCrystal(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, "dimensional-crystal-refund", new Vec3(0.5, 1.0, 0.5));
        try {
            int cost = 4000;
            int skipped = 3000;
            Spell spell = new Spell();
            SpellContext context = new SpellContext().setPlayer(player);
            DimensionalCrystalDropHandler.onPreSpellCast(new PreSpellCastEvent(cost, 0.0F, 0, 0, spell, context, player,
                    null, ItemStack.EMPTY, ItemStack.EMPTY));
            float charged = DimensionalCrystalDropHandler.dropChance(context);
            helper.assertTrue(charged > 0.0F && charged < 1.0F, "A cast of " + cost + " Psi must have a chance between 0 and 1: " + charged);

            // The cast paid its cost from a full pool, then a Flex trick skipped tricks worth 3000 Psi.
            PlayerData data = PlayerDataHandler.get(player);
            int pool = data.getTotalPsi();
            helper.assertTrue(pool >= cost, "The test player's Psi pool is smaller than the cost: " + pool);
            data.availablePsi = pool - cost;
            SpellPsiRefundLedger ledger = new SpellPsiRefundLedger(ItemStack.EMPTY, ItemStack.EMPTY, cost, pool, 0);
            context.customData.put(SpellPsiRefundLedger.CONTEXT_KEY, ledger);
            ledger.refundRawCost(player, skipped);
            helper.assertTrue(ledger.refunded() == skipped && data.availablePsi == pool - cost + skipped,
                    "The skipped tricks must be refunded: " + ledger.refunded() + " back, " + data.availablePsi + " Psi left");

            float consumed = DimensionalCrystalDropHandler.dropChance(context);
            float expected = charged * (cost - skipped) / cost;
            helper.assertTrue(Math.abs(consumed - expected) < 1.0E-9F,
                    "The chance must count the " + (cost - skipped) + " Psi the cast kept: " + consumed + " instead of " + expected);

            // A cast that got everything back consumed nothing.
            ledger.refundRawCost(player, cost);
            helper.assertTrue(ledger.refunded() == cost && DimensionalCrystalDropHandler.dropChance(context) == 0.0F,
                    "A fully refunded cast must have no chance: " + DimensionalCrystalDropHandler.dropChance(context));
            helper.succeed();
        } finally {
            GameTestPlayers.remove(helper, player);
        }
    }

    private static void castWithCertainDrop(ServerPlayer player) {
        Spell spell = new Spell();
        SpellContext context = new SpellContext().setPlayer(player);
        DimensionalCrystalDropHandler.onPreSpellCast(new PreSpellCastEvent(CERTAIN_COST, 0.0F, 0, 0, spell, context, player,
                null, ItemStack.EMPTY, ItemStack.EMPTY));
        DimensionalCrystalDropHandler.onSpellCast(new SpellCastEvent(spell, context, player, null, ItemStack.EMPTY, ItemStack.EMPTY));
    }
}
