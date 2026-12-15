package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.api.PsitweaksListAdapter;
import com.moratan251.psitweaks.api.PsitweaksListAdapters;
import com.moratan251.psitweaks.api.value.BlockValue;
import com.moratan251.psitweaks.common.effects.PsitweaksEffects;
import com.moratan251.psitweaks.common.entities.EntityTimeAccelerator;
import com.moratan251.psitweaks.common.spells.PsitweaksSpellParams;
import com.moratan251.psitweaks.common.spells.item.SpellItemValue;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorFormatString;
import com.moratan251.psitweaks.common.spells.spellpiece.selector.PieceSelectorStoredEntity;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickPhononMaser;
import com.moratan251.psitweaks.common.spells.spellpiece.trick.PieceTrickTimeAccelerate;
import com.moratan251.psitweaks.common.spells.util.WildcardBudget;
import com.moratan251.psitweaks.common.spells.util.WildcardStringMatcher;
import com.moratan251.psitweaks.common.spells.wrapper.BlockListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.NumberListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.SpellItemListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.SpellListLimits;
import com.moratan251.psitweaks.common.spells.wrapper.StringListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.VectorListWrapper;
import com.moratan251.psitweaksqol.api.StringSpellHelper;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * Spells built only from constants must not stop or crash the server: Operator: Format String, the wildcard match,
 * stats that do not fit an int, and lists joined to themselves. Also checks that Trick: Radiation Filter's mixin
 * reaches Mekanism.
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpellLimitGameTests {
    private static final String TEMPLATE = "connector_empty";
    private static final long SLOW_NANOS = 1_000_000_000L;

    private SpellLimitGameTests() {
    }

    @SuppressWarnings("unchecked")
    private static <T> T evaluation(Map<String, ?> values, SpellParam<?> param) {
        Object value = values.get(param.name);
        return (T) (value instanceof Number number ? Double.valueOf(number.doubleValue()) : value);
    }

    private static PieceOperatorFormatString formatString(String template, List<String> arguments) {
        Map<String, String> values = Map.of(PsitweaksSpellParams.VALUE1, arguments.get(0),
                PsitweaksSpellParams.VALUE2, arguments.get(1), PsitweaksSpellParams.VALUE3, arguments.get(2));
        var piece = new PieceOperatorFormatString(new Spell()) {
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
        };
        piece.replaceValue(template);
        return piece;
    }

    private static int[] stats(SpellPiece piece) throws SpellCompilationException {
        var metadata = new SpellMetadata();
        piece.addToMetadata(metadata);
        return new int[]{metadata.getStat(EnumSpellStat.POTENCY), metadata.getStat(EnumSpellStat.COST)};
    }

    private static String compileError(SpellPiece piece) {
        try {
            stats(piece);
            return null;
        } catch (SpellCompilationException failure) {
            return failure.getMessage();
        }
    }

    private static PieceTrickPhononMaser phononMaser(double power, double time) {
        Map<String, Double> values = Map.of("psi.spellparam.power", power, "psi.spellparam.time", time);
        return new PieceTrickPhononMaser(new Spell()) {
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
        };
    }

    private static PieceSelectorStoredEntity storedEntity(double number) {
        return new PieceSelectorStoredEntity(new Spell()) {
            @Override @SuppressWarnings("unchecked")
            public <T> T getParamEvaluation(SpellParam<?> param) { return (T) Double.valueOf(number); }
        };
    }

    @GameTest(template = TEMPLATE)
    public static void formatStringReplacesOnceAndStopsAtTheLengthLimit(GameTestHelper helper) throws Exception {
        var context = new SpellContext().setPlayer(new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "fmt")));

        Object once = formatString("{1}-{2}-{3}", List.of("{2}{3}", "B", "C")).execute(context);
        helper.assertTrue("{2}{3}-B-C".equals(once), "Text from an argument was replaced again: " + once);

        // Each {1} brings in {2}s and each {2} brings in {3}s: chained, this grew past the memory.
        String template = "{1}".repeat(StringSpellHelper.MAX_CONSTANT_STRING_LENGTH / 3);
        String manySeconds = "{2}".repeat(300);
        String manyThirds = "{3}".repeat(300);
        long start = System.nanoTime();
        Object grown = formatString(template, List.of(manySeconds, manyThirds, "x".repeat(300))).execute(context);
        long elapsed = System.nanoTime() - start;
        helper.assertTrue(grown instanceof String text && text.length() == StringSpellHelper.MAX_STRING_LENGTH
                        && text.startsWith(manySeconds),
                "The result should be the first arguments cut at the length limit");
        helper.assertTrue(elapsed < SLOW_NANOS, "Formatting took " + elapsed / 1_000_000 + " ms");

        helper.assertTrue("a{4}{x}{".equals(PieceOperatorFormatString.format("{2}{1}{4}{x}{", new String[]{"", "a", ""})),
                "Only {1} to {3} are placeholders");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void wildcardBudgetCountsEveryCharacterTest(GameTestHelper helper) throws SpellRuntimeException {
        WildcardBudget budget = WildcardBudget.of(100);
        helper.assertTrue(!WildcardStringMatcher.compile("abc").matches("abd", budget) && budget.remaining() == 97,
                "The two passing tests and the failing one should count, left " + budget.remaining());
        helper.assertTrue(WildcardStringMatcher.compile("*b*").matches("aab", budget) && budget.remaining() == 94,
                "Every start of a search should count its tests, left " + budget.remaining());

        WildcardBudget exact = WildcardBudget.of(3);
        helper.assertTrue(!WildcardStringMatcher.compile("abc").matches("abd", exact) && exact.remaining() == 0,
                "Using the whole budget must not stop the spell");
        try {
            WildcardStringMatcher.compile("abc").matches("abd", WildcardBudget.of(2));
            helper.fail("Going past the budget must stop the spell");
        } catch (SpellRuntimeException e) {
            helper.assertTrue(WildcardBudget.ERROR_TOO_MANY_COMPARISONS.equals(e.getMessage()), "Wrong error: " + e.getMessage());
        }

        String value = "a".repeat(StringSpellHelper.MAX_STRING_LENGTH);
        WildcardStringMatcher slow = WildcardStringMatcher.compile("*" + "?".repeat(4095) + "b*");
        WildcardBudget small = WildcardBudget.of(1_000_000);
        long start = System.nanoTime();
        try {
            slow.matches(value, small);
            helper.fail("A slow match must stop at the budget");
        } catch (SpellRuntimeException e) {
            helper.assertTrue(WildcardBudget.ERROR_TOO_MANY_COMPARISONS.equals(e.getMessage()), "Wrong error: " + e.getMessage());
        }
        long elapsed = System.nanoTime() - start;
        helper.assertTrue(small.remaining() < 0 && small.remaining() > -4096 * 2,
                "The match should stop within one placement past the budget, left " + small.remaining());
        helper.assertTrue(elapsed < SLOW_NANOS, "Stopping at the budget took " + elapsed / 1_000_000 + " ms");
        helper.assertTrue(WildcardStringMatcher.compile("*a*b").matches("xaxb", WildcardBudget.of(1_000))
                        == WildcardStringMatcher.compile("*a*b").matches("xaxb"),
                "Counting must not change the answer");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void wildcardMatchKeepsItsMeaningAndDoesNotBacktrack(GameTestHelper helper) {
        helper.assertTrue(WildcardStringMatcher.compile("minecraft:*_ore").matches("minecraft:iron_ore"), "* should match any text");
        helper.assertTrue(!WildcardStringMatcher.compile("minecraft:*_ore").matches("minecraft:iron_ore_block"), "A full match must reach the end");
        helper.assertTrue(WildcardStringMatcher.compilePartial("ore").matches("minecraft:iron_ore_block"), "A partial match may be anywhere");
        helper.assertTrue(WildcardStringMatcher.compile("[ab]?c").matches("bxc") && !WildcardStringMatcher.compile("[ab]?c").matches("cxc"),
                "[ab] should match one of a or b, ? any one character");
        helper.assertTrue(WildcardStringMatcher.compile("a\\*b").matches("a*b") && !WildcardStringMatcher.compile("a\\*b").matches("axb"),
                "\\* should be a literal *");
        helper.assertTrue(WildcardStringMatcher.compile("[]").matches("[]") && WildcardStringMatcher.compile("[a").matches("[a"),
                "An empty or unclosed [ should be literal");
        helper.assertTrue(WildcardStringMatcher.compile("Ab").matches("Ab") && !WildcardStringMatcher.compile("Ab").matches("ab"),
                "The match should keep case");
        helper.assertTrue(WildcardStringMatcher.compile("line*end").matches("line\nend"), "* should match a line break too");
        WildcardStringMatcher run = WildcardStringMatcher.compile("a***b");
        helper.assertTrue(run.matches("ab") && run.matches("axyb") && !run.matches("axc"), "A run of * should act as one *");
        helper.assertTrue(WildcardStringMatcher.compile("***").matches("") && WildcardStringMatcher.compile("***").matches("x"),
                "Only * should match any text, none included");
        helper.assertTrue(WildcardStringMatcher.compilePartial("**o**").matches("foo") && !WildcardStringMatcher.compilePartial("**o**").matches("bar"),
                "A partial match should accept runs of * too");
        WildcardStringMatcher unsorted = WildcardStringMatcher.compile("[zaz\\]m]");
        helper.assertTrue(unsorted.matches("z") && unsorted.matches("a") && unsorted.matches("]") && unsorted.matches("m")
                        && !unsorted.matches("b"),
                "A class should match its characters in any written order");

        // With a regular expression these took seconds (150 characters) to minutes (300).
        String value = "a".repeat(StringSpellHelper.MAX_STRING_LENGTH);
        long start = System.nanoTime();
        boolean partial = WildcardStringMatcher.compilePartial("*a*a*a*b").matches(value);
        boolean full = WildcardStringMatcher.compile("*a*a*a*b").matches(value);
        boolean longPiece = WildcardStringMatcher.compile("*" + "a".repeat(4095) + "b*").matches(value);
        long elapsed = System.nanoTime() - start;
        helper.assertTrue(!partial && !full && !longPiece, "Nothing ends in b here");
        helper.assertTrue(elapsed < SLOW_NANOS, "Matching took " + elapsed / 1_000_000 + " ms");
        helper.succeed();
    }

    /** 閉じない [ は文字のまま。たくさん並べても、] を探すのは最初の 1 回だけなので読み取りは長さに比例する。 */
    @GameTest(template = TEMPLATE)
    public static void unclosedBracketsAreTextAndReadOnce(GameTestHelper helper) {
        helper.assertTrue(WildcardStringMatcher.compile("[a[b").matches("[a[b") && !WildcardStringMatcher.compile("[a[b").matches("a"),
                "Unclosed [ must stay text");
        helper.assertTrue(WildcardStringMatcher.compile("[a]x[").matches("ax[") && WildcardStringMatcher.compile("x[\\][").matches("x[][")
                        && WildcardStringMatcher.compile("[]a[").matches("[]a["),
                "A closed or empty class before an unclosed [ must keep its meaning");
        helper.assertTrue(WildcardStringMatcher.compile("[*[?").matches("[abc[d"), "* and ? after an unclosed [ must stay wildcards");

        String brackets = "[".repeat(StringSpellHelper.MAX_STRING_LENGTH);
        long start = System.nanoTime();
        boolean all = true;
        for (int i = 0; i < 200; i++) {
            all &= WildcardStringMatcher.compile(brackets).matches(brackets);
        }
        long elapsed = System.nanoTime() - start;
        helper.assertTrue(all, "A run of unclosed [ must match itself");
        // Looking for ] again after each [ took about 20 ms for one such pattern.
        helper.assertTrue(elapsed < SLOW_NANOS, "Reading 200 patterns of unclosed [ took " + elapsed / 1_000_000 + " ms");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void statsThatDoNotFitStopCompilingInsteadOfGoingNegative(GameTestHelper helper) throws Exception {
        int[] normal = stats(phononMaser(2, 3));
        helper.assertTrue(normal[0] >= 850 && normal[1] >= 4200, "Power 2 for 3 seconds should cost 4200 and need potency 850");

        // 2.2e7 x 1 x 700 is past the int range: it used to wrap to a negative cost.
        helper.assertTrue(SpellCompilationException.STAT_OVERFLOW.equals(compileError(phononMaser(2.2e7, 1))),
                "Phonon Maser's oversized cost should stop compiling");
        helper.assertTrue(SpellCompilationException.STAT_OVERFLOW.equals(compileError(phononMaser(1e300, 1))),
                "A huge power should stop compiling");
        helper.assertTrue(SpellCompilationException.STAT_OVERFLOW.equals(compileError(storedEntity(4e8))),
                "Selector: Stored Entity's oversized potency should stop compiling");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void listsJoinedToThemselvesStopAtTheLimit(GameTestHelper helper) {
        var strings = StringListWrapper.make(List.of("ab"));
        var numbers = NumberListWrapper.make(List.of(1.0D));
        var vectors = VectorListWrapper.make(List.of(new Vector3(1, 2, 3)));
        for (int i = 0; i < 40; i++) {
            strings = StringListWrapper.make(doubled(strings.asList()));
            numbers = NumberListWrapper.make(doubled(numbers.asList()));
            vectors = VectorListWrapper.make(doubled(vectors.asList()));
        }
        helper.assertTrue(strings.size() == SpellListLimits.MAX_ELEMENTS, "String List size " + strings.size());
        helper.assertTrue(numbers.size() == SpellListLimits.MAX_ELEMENTS, "Number List size " + numbers.size());
        helper.assertTrue(vectors.size() == SpellListLimits.MAX_ELEMENTS, "Vector List size " + vectors.size());

        String longest = "x".repeat(StringSpellHelper.MAX_STRING_LENGTH);
        var longStrings = StringListWrapper.make(Collections.nCopies(100, longest));
        helper.assertTrue(longStrings.size() == SpellListLimits.MAX_STRING_LIST_CHARACTERS / StringSpellHelper.MAX_STRING_LENGTH,
                "Long strings should stop at the character limit, got " + longStrings.size());
        helper.assertTrue(StringListWrapper.make(List.of("a", "b", "c")).size() == 3, "Short lists should stay as they are");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void blockAndItemListsStopAtTheLimit(GameTestHelper helper) {
        int limit = SpellListLimits.MAX_ELEMENTS;
        List<BlockValue> blocks = new ArrayList<>(limit * 2);
        List<SpellItemValue> items = new ArrayList<>(limit * 2);
        for (int i = 0; i < limit * 2; i++) {
            blocks.add(new BlockValue(Level.OVERWORLD, new BlockPos(i, 0, 0), Blocks.STONE.defaultBlockState()));
            ItemStack stack = new ItemStack(Items.STONE);
            stack.setRepairCost(i);
            items.add(SpellItemValue.snapshot(stack));
        }

        BlockListWrapper blockList = BlockListWrapper.make(blocks);
        SpellItemListWrapper itemList = SpellItemListWrapper.make(items);
        helper.assertTrue(blockList.size() == limit && blockList.get(limit - 1) == blocks.get(limit - 1),
                "A Block List should keep the first " + limit + " blocks, got " + blockList.size());
        helper.assertTrue(itemList.size() == limit && itemList.get(limit - 1) == items.get(limit - 1),
                "An Item List should keep the first " + limit + " items, got " + itemList.size());

        // Joining two full Lists of different elements stops at the limit and keeps the left List.
        Object joinedBlocks = adapter(BlockListWrapper.class)
                .concatenation(blockList, BlockListWrapper.make(blocks.subList(limit, limit * 2)));
        Object joinedItems = adapter(SpellItemListWrapper.class)
                .concatenation(itemList, SpellItemListWrapper.make(items.subList(limit, limit * 2)));
        helper.assertTrue(joinedBlocks instanceof BlockListWrapper list
                        && list.size() == limit && list.get(limit - 1) == blocks.get(limit - 1),
                "Joined Block Lists should stop at " + limit + " blocks");
        helper.assertTrue(joinedItems instanceof SpellItemListWrapper list
                        && list.size() == limit && list.get(limit - 1) == items.get(limit - 1),
                "Joined Item Lists should stop at " + limit + " items");

        // Equivalent duplicates are removed before the elements are counted.
        List<BlockValue> repeatedBlocks = new ArrayList<>(Collections.nCopies(limit * 2, blocks.get(0)));
        repeatedBlocks.add(blocks.get(1));
        List<SpellItemValue> repeatedItems = new ArrayList<>(Collections.nCopies(limit * 2, items.get(0)));
        repeatedItems.add(items.get(1));
        helper.assertTrue(BlockListWrapper.make(repeatedBlocks).size() == 2,
                "Repeated blocks should not use up the limit");
        helper.assertTrue(SpellItemListWrapper.make(repeatedItems).size() == 2,
                "Repeated items should not use up the limit");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void radiationFilterRaisesMekanismRadiationResistance(GameTestHelper helper) throws Exception {
        if (!ModList.get().isLoaded("mekanism")) {
            helper.succeed();
            return;
        }
        // Mekanism 10.4 keeps the resistance in the radiation manager (private there).
        Object manager = Class.forName("mekanism.common.lib.radiation.RadiationManager").getMethod("get").invoke(null);
        Method resistance = Class.forName("mekanism.common.lib.radiation.RadiationManager")
                .getDeclaredMethod("getRadiationResistance", LivingEntity.class);
        resistance.setAccessible(true);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 1, 2, 1);
        double before = (Double) resistance.invoke(manager, zombie);
        zombie.addEffect(new MobEffectInstance(PsitweaksEffects.RADIATION_FILTER.get(), 200, 0));
        double after = (Double) resistance.invoke(manager, zombie);
        helper.assertTrue(before < 1.0D, "A bare zombie should not resist radiation fully, got " + before);
        helper.assertTrue(after == 1.0D, "Radiation Filter should make the resistance 1.0, got " + after
                + " (the mixin on RadiationManager did not apply)");
        helper.succeed();
    }

    /** F-029: casting Time Accelerate again takes both the new rate and the new time, not the longer time. */
    @GameTest(template = TEMPLATE)
    public static void timeAccelerateRecastTakesTheNewRateAndTime(GameTestHelper helper) throws Exception {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "time-accelerate"));
        BlockPos chest = new BlockPos(1, 1, 1);
        helper.setBlock(chest, Blocks.CHEST);
        BlockPos absolute = helper.absolutePos(chest);
        player.moveTo(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 1.5);
        var context = new SpellContext().setPlayer(player);
        Vector3 target = new Vector3(absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5);
        timeAccelerate(target, 1, 10).execute(context);
        timeAccelerate(target, 3, 1).execute(context);
        var accelerators = helper.getLevel().getEntitiesOfClass(EntityTimeAccelerator.class, new AABB(absolute));
        helper.assertTrue(accelerators.size() == 1, "Casting again should reuse the accelerator, found " + accelerators.size());
        EntityTimeAccelerator accelerator = accelerators.get(0);
        helper.assertTrue(accelerator.getTimeRate() == 8 && accelerator.getRemainingTime() == 20,
                "A short strong recast kept the long time: rate " + accelerator.getTimeRate() + ", ticks " + accelerator.getRemainingTime());
        accelerator.discard();
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void timeAccelerateKeepsItsOwnerAndBoundsPower(GameTestHelper helper) throws Exception {
        var owner = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "accelerator-owner"));
        var guest = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "accelerator-guest"));
        BlockPos chest = new BlockPos(1, 1, 1);
        helper.setBlock(chest, Blocks.CHEST);
        BlockPos absolute = helper.absolutePos(chest);
        owner.moveTo(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 1.5);
        guest.moveTo(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 1.5);
        var context = new SpellContext().setPlayer(owner);
        Vector3 target = new Vector3(absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5);
        var normal = timeAccelerate(target, 9, 10);
        var capped = timeAccelerate(target, 12, 10);
        int[] normalStats = stats(normal);
        int[] cappedStats = stats(capped);
        helper.assertTrue(normalStats[0] == cappedStats[0] && normalStats[1] == cappedStats[1],
                "Power above the cap must not increase potency or cost");

        // Older saves do not have an owner; the first recast claims the existing entity.
        var accelerator = new EntityTimeAccelerator(helper.getLevel(), absolute);
        helper.getLevel().addFreshEntity(accelerator);
        normal.execute(context);
        helper.assertTrue(owner.getUUID().equals(accelerator.getOwnerUUID()) && accelerator.getTimeRate() == 512,
                "A recast must claim the existing accelerator and apply 512x at power 9");
        capped.execute(context);
        helper.assertTrue(accelerator.getTimeRate() == 512, "Power above the cap must still apply 512x");

        String error = null;
        try {
            timeAccelerate(target, 1, 1).execute(new SpellContext().setPlayer(guest));
        } catch (SpellRuntimeException e) {
            error = e.getMessage();
        }
        helper.assertTrue(PieceTrickTimeAccelerate.ERROR_OTHER_OWNER.equals(error),
                "A different player must not be able to change an owned accelerator");
        helper.assertTrue(accelerator.getTimeRate() == 512 && accelerator.getRemainingTime() == 200,
                "Rejected recast must not change rate or duration");
        var serialized = accelerator.saveWithoutId(new CompoundTag());
        var restored = new EntityTimeAccelerator(helper.getLevel(), absolute);
        restored.load(serialized);
        helper.assertTrue(owner.getUUID().equals(restored.getOwnerUUID()), "Owner must survive save and load");
        accelerator.discard();
        helper.succeed();
    }

    private static PieceTrickTimeAccelerate timeAccelerate(Vector3 position, double power, double seconds) {
        Map<String, Object> values = Map.of(SpellParam.GENERIC_NAME_POSITION, position, "psi.spellparam.power", power,
                "psi.spellparam.time", seconds);
        return new PieceTrickTimeAccelerate(new Spell()) {
            @Override public <T> T getParamEvaluation(SpellParam<?> param) { return evaluation(values, param); }
            @Override public Object getRawParamValue(SpellContext ignored, SpellParam<?> param) { return values.get(param.name); }
        };
    }

    private static PsitweaksListAdapter<Object> adapter(Class<?> listType) {
        return PsitweaksListAdapters.findAdapter(listType).orElseThrow();
    }

    private static <T> List<T> doubled(List<T> values) {
        List<T> result = new ArrayList<>(values);
        result.addAll(values);
        return result;
    }
}
