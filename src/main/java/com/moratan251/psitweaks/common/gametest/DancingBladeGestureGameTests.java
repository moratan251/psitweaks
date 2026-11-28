package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.entities.combat.EntityDancingBlade;
import com.moratan251.psitweaks.common.items.BladePouches;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.spells.combat.CombatSpellHelper;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickDancingBlades;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.base.ModItems;

/**
 * Trick: Dancing Blades steered by a player's gestures: the blades go for the creature the caster looks at, guard while
 * the caster sneaks, fire a volley when a held sneak is let go, and fly off one at a time on a left click on empty
 * space with a CAD in hand (that click reaches the server as a packet, so the tests call its handler's work directly). Needs a real player (a fake one gets no gestures).
 * Each test has its own batch: blades seek 16 blocks out, so they would reach the creatures of a test run beside them.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DancingBladeGestureGameTests {
    private static final String TEMPLATE = "connector_empty";
    private static final String BATCH = "psitweaks_blade_gestures";
    /** A player who just joined takes no damage for 60 ticks. */
    private static final int AFTER_SPAWN_INVULNERABILITY = 61;
    private static final float EPSILON = 0.01F;

    private DancingBladeGestureGameTests() {
    }

    /** A real player at {@code relative}, looking level towards {@code yaw}, with {@code swords} wooden swords in a Blade Pouch. */
    private static ServerPlayer caster(GameTestHelper helper, String name, Vec3 relative, float yaw, int swords) {
        ServerPlayer player = GameTestPlayers.inLevel(helper, name, relative);
        player.moveTo(player.getX(), player.getY(), player.getZ(), yaw, 0.0F);
        player.setYHeadRot(yaw);
        List<ItemStack> contents = new ArrayList<>();
        for (int i = 0; i < swords; i++) {
            contents.add(new ItemStack(Items.WOODEN_SWORD));
        }
        ItemStack pouch = new ItemStack(PsitweaksItems.BLADE_POUCH.get());
        BladePouches.setContents(pouch, contents);
        player.getInventory().setItem(9, pouch);
        return player;
    }

    private static void deploy(ServerPlayer player) throws Exception {
        new PieceTrickDancingBlades(new Spell()).execute(new SpellContext().setPlayer(player));
    }

    private static Husk husk(GameTestHelper helper, Vec3 relative) {
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, relative);
        husk.getAttribute(Attributes.ARMOR).setBaseValue(0.0);
        husk.setNoAi(true);
        return husk;
    }

    private static List<EntityDancingBlade> blades(GameTestHelper helper, ServerPlayer player) {
        return EntityDancingBlade.bladesOf(helper.getLevel(), player);
    }

    private static Runnable cleanup(GameTestHelper helper, ServerPlayer player) {
        return () -> {
            blades(helper, player).forEach(Entity::discard);
            GameTestPlayers.remove(helper, player);
        };
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_look", timeoutTicks = 200)
    public static void bladesGoForTheCreatureTheCasterLooksAt(GameTestHelper helper) throws Exception {
        ServerPlayer player = caster(helper, "blade-look", new Vec3(2.5, 1.0, 2.5), -90.0F, 1);
        Runnable cleanup = cleanup(helper, player);
        // The nearer husk is off to the side; the caster looks at the farther one.
        Husk aside = husk(helper, new Vec3(2.5, 1.0, 0.5));
        Husk looked = husk(helper, new Vec3(5.5, 1.0, 2.5));
        deploy(player);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(looked.getHealth() < looked.getMaxHealth() - EPSILON,
                        "The looked-at husk must be cut, health " + looked.getHealth()))
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(aside.getHealth() >= aside.getMaxHealth() - EPSILON,
                                "The nearer husk off the line of sight must wait, health " + aside.getHealth());
                    } finally {
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }

    /**
     * An arrow from nobody, flying level from {@code from} (relative) along {@code motion} (blocks a tick, horizontal).
     * The test box is walled in, so the arrows stay inside it.
     */
    private static Arrow arrow(GameTestHelper helper, Vec3 from, Vec3 motion) {
        Vec3 at = helper.absoluteVec(from);
        Arrow arrow = EntityType.ARROW.create(helper.getLevel());
        arrow.setNoGravity(true);
        arrow.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        arrow.setDeltaMovement(motion);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    /** Remembers where the caster's one blade stood the tick the arrow vanished: where it met the arrow. */
    private static void waitForTheBlock(GameTestHelper helper, ServerPlayer player, Arrow[] arrow, Vec3[] met) {
        if (met[0] == null && arrow[0].isRemoved()) {
            met[0] = blades(helper, player).get(0).position();
        }
        helper.assertTrue(met[0] != null, "The arrow must be knocked down");
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_guard", timeoutTicks = 200)
    public static void sneakingCasterHasItsBladesKnockDownArrowsNearby(GameTestHelper helper) throws Exception {
        ServerPlayer player = caster(helper, "blade-guard", new Vec3(0.5, 1.0, 0.5), 135.0F, 1);
        Runnable cleanup = cleanup(helper, player);
        player.setShiftKeyDown(true);
        deploy(player);
        Arrow[] arrow = new Arrow[1];
        Vec3[] met = new Vec3[1];
        // A slow arrow from the far corner, about 5.7 blocks out: the blades wait until it comes within about 3 blocks.
        double speed = 0.5 / Math.sqrt(2.0);
        helper.runAfterDelay(AFTER_SPAWN_INVULNERABILITY,
                () -> arrow[0] = arrow(helper, new Vec3(4.5, 2.2, 4.5), new Vec3(-speed, 0.0, -speed)));
        helper.startSequence()
                .thenIdle(AFTER_SPAWN_INVULNERABILITY + 1)
                .thenWaitUntil(() -> {
                    helper.assertTrue(arrow[0].isRemoved() || arrow[0].distanceTo(player) <= 4.3, "The arrow must come on");
                    helper.assertFalse(arrow[0].isRemoved(), "An arrow over 4 blocks out must not be knocked down yet");
                })
                .thenWaitUntil(() -> waitForTheBlock(helper, player, arrow, met))
                .thenExecute(() -> {
                    try {
                        double distance = met[0].distanceTo(CombatSpellHelper.center(player));
                        helper.assertTrue(distance <= 3.0 + EPSILON, "The blade must meet the arrow within 3 blocks, met it " + distance + " out");
                        helper.assertTrue(player.getHealth() >= player.getMaxHealth() - EPSILON,
                                "The arrow must not reach the caster, health " + player.getHealth());
                        helper.assertTrue(blades(helper, player).size() == 1, "Knocking down one arrow uses one of five strikes");
                    } finally {
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_guard_fast", timeoutTicks = 200)
    public static void guardingBladesKnockDownAFullPowerArrowBeforeItLeapsPastThem(GameTestHelper helper) throws Exception {
        ServerPlayer player = caster(helper, "blade-guard-fast", new Vec3(0.5, 1.0, 2.5), -90.0F, 1);
        Runnable cleanup = cleanup(helper, player);
        player.setShiftKeyDown(true);
        deploy(player);
        Arrow[] arrow = new Arrow[1];
        Vec3[] met = new Vec3[1];
        // A full-power bow arrow flies 3 blocks a tick. The blades first see this one just over 3 blocks out, outside
        // their reach, yet its next tick would carry it into the caster: they must meet it at the edge of their reach.
        helper.runAfterDelay(AFTER_SPAWN_INVULNERABILITY,
                () -> arrow[0] = arrow(helper, new Vec3(3.7, 2.2, 2.5), new Vec3(-3.0, 0.0, 0.0)));
        helper.startSequence()
                .thenIdle(AFTER_SPAWN_INVULNERABILITY + 1)
                .thenWaitUntil(() -> waitForTheBlock(helper, player, arrow, met))
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(player.getHealth() >= player.getMaxHealth() - EPSILON,
                                "The arrow must not slip past the blades, health " + player.getHealth());
                        double distance = met[0].distanceTo(CombatSpellHelper.center(player));
                        helper.assertTrue(distance <= 3.0 + EPSILON && distance >= 2.5,
                                "The blade must meet the arrow at the edge of its reach, met it " + distance + " out");
                    } finally {
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_guard_strike", timeoutTicks = 200)
    public static void aBladeAlreadyFlyingAtAnEnemyFinishesItsCutWhenTheCasterSneaks(GameTestHelper helper) throws Exception {
        // Corner to corner: the husk stands farther out than guarding blades cut.
        ServerPlayer player = caster(helper, "blade-guard-strike", new Vec3(0.5, 1.0, 0.5), -45.0F, 1);
        Runnable cleanup = cleanup(helper, player);
        Husk husk = husk(helper, new Vec3(4.5, 1.0, 4.5));
        deploy(player);
        float[] afterCut = new float[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(blades(helper, player).get(0).getState() == EntityDancingBlade.STRIKE,
                        "The blade must fly at the husk"))
                .thenExecute(() -> player.setShiftKeyDown(true))
                .thenWaitUntil(() -> helper.assertTrue(husk.getHealth() < husk.getMaxHealth() - EPSILON,
                        "The flying blade must finish its cut though the caster sneaks, health " + husk.getHealth()))
                .thenExecute(() -> afterCut[0] = husk.getHealth())
                .thenIdle(20)
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(husk.getHealth() >= afterCut[0] - EPSILON,
                                "After the cut the blade must come back to guard, not go for the husk again, health " + husk.getHealth());
                        helper.assertTrue(blades(helper, player).get(0).getState() != EntityDancingBlade.STRIKE,
                                "The blade must be back with the caster");
                    } finally {
                        player.setShiftKeyDown(false);
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_volley", timeoutTicks = 200)
    public static void lettingGoOfAHeldSneakFiresAVolleyDownTheLineOfSight(GameTestHelper helper) throws Exception {
        // Along the box's diagonal, looking from one corner to the other: the husks are too far for guarding blades to cut,
        // in a row on the line of sight; the pig in front of them is no target.
        ServerPlayer player = caster(helper, "blade-volley", new Vec3(4.5, 1.0, 4.5), 135.0F, 2);
        Runnable cleanup = cleanup(helper, player);
        Husk first = husk(helper, new Vec3(1.5, 1.0, 1.5));
        Husk second = husk(helper, new Vec3(0.5, 1.0, 0.5));
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(2.5, 1.0, 2.5));
        pig.setNoAi(true);
        player.setShiftKeyDown(true);
        deploy(player);
        helper.startSequence()
                .thenIdle(EntityDancingBlade.VOLLEY_CHARGE + 5)
                .thenExecute(() -> {
                    helper.assertTrue(first.getHealth() >= first.getMaxHealth() - EPSILON
                                    && second.getHealth() >= second.getMaxHealth() - EPSILON,
                            "Guarding blades must not fly out to the husks, health " + first.getHealth() + " / " + second.getHealth());
                    player.setShiftKeyDown(false);
                })
                // Two blades, each cutting both husks on its way: a wooden sword cuts for 4.
                .thenWaitUntil(() -> helper.assertTrue(first.getHealth() <= first.getMaxHealth() - 8 + EPSILON
                                && second.getHealth() <= second.getMaxHealth() - 8 + EPSILON,
                        "Both blades must cut both husks, health " + first.getHealth() + " / " + second.getHealth()))
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(pig.getHealth() >= pig.getMaxHealth() - EPSILON, "The volley must spare the pig");
                    } finally {
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, batch = BATCH + "_throw", timeoutTicks = 200)
    public static void aClickWithACadThrowsOneBladeDownTheLineOfSight(GameTestHelper helper) throws Exception {
        // Along the box's diagonal, as for the volley: two husks in a row, too far for the blades to have gone for them.
        ServerPlayer player = caster(helper, "blade-throw", new Vec3(4.5, 1.0, 4.5), 135.0F, 2);
        Runnable cleanup = cleanup(helper, player);
        Husk first = husk(helper, new Vec3(1.5, 1.0, 1.5));
        Husk second = husk(helper, new Vec3(0.5, 1.0, 0.5));
        ItemStack cad = ItemCAD.makeCAD(player.registryAccess(), new ItemStack(ModItems.cadAssemblyPsimetal.get()));
        helper.assertTrue(EntityDancingBlade.canThrowWith(cad) && !EntityDancingBlade.canThrowWith(new ItemStack(Items.IRON_SWORD))
                && !EntityDancingBlade.canThrowWith(ItemStack.EMPTY), "Only a CAD in hand throws blades");
        player.setItemInHand(InteractionHand.MAIN_HAND, cad);
        // Sneaking keeps the blades from going for the husks the caster looks at until one is thrown.
        player.setShiftKeyDown(true);
        deploy(player);
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(EntityDancingBlade.throwOne(helper.getLevel(), player), "A circling blade must fly");
                    long flying = blades(helper, player).stream().filter(blade -> blade.getState() == EntityDancingBlade.VOLLEY).count();
                    helper.assertTrue(flying == 1, "One click throws one blade, got " + flying);
                })
                .thenWaitUntil(() -> helper.assertTrue(first.getHealth() <= first.getMaxHealth() - 4 + EPSILON
                                && second.getHealth() <= second.getMaxHealth() - 4 + EPSILON,
                        "The thrown blade must cut both husks on its line, health " + first.getHealth() + " / " + second.getHealth()))
                .thenExecute(() -> {
                    try {
                        helper.assertTrue(first.getHealth() >= first.getMaxHealth() - 4 - EPSILON
                                        && second.getHealth() >= second.getMaxHealth() - 4 - EPSILON,
                                "Only the one thrown blade may have cut, health " + first.getHealth() + " / " + second.getHealth());
                    } finally {
                        player.setShiftKeyDown(false);
                        cleanup.run();
                    }
                })
                .thenSucceed();
    }
}
