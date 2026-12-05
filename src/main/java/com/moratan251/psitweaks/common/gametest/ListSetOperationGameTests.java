package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.api.value.BlockValue;
import com.moratan251.psitweaks.common.spells.item.SpellItemValue;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorListExclusion;
import com.moratan251.psitweaks.common.spells.spellpiece.operator.PieceOperatorListIntersection;
import com.moratan251.psitweaks.common.spells.wrapper.BlockListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.NumberListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.SpellItemListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.StringListWrapper;
import com.moratan251.psitweaks.common.spells.wrapper.VectorListWrapper;
import com.moratan251.psitweaksqol.api.PsitweaksModeOption;
import com.moratan251.psitweaksqol.api.PsitweaksModeOptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * Operator: List Exclusion and List Intersection look elements up in a hash set of the right List. They must give
 * exactly what searching the right List from its start gave: the same elements in the left List's order, with each
 * type's equality (0.0 and -0.0 are equal Vector axes, NaN equals nothing, Items and Blocks by their equivalence).
 */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ListSetOperationGameTests {
    private static final int CASES = 300;

    private ListSetOperationGameTests() {
    }

    @GameTest(template = "psi110_empty")
    public static void exclusionAndIntersectionMatchAFullSearch(GameTestHelper helper) throws SpellRuntimeException {
        Map<String, Object> inputs = new HashMap<>();
        var exclusion = new PieceOperatorListExclusion(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext context, SpellParam<?> param) {
                return inputs.get(param.name);
            }
        };
        var intersection = new PieceOperatorListIntersection(new Spell()) {
            @Override
            public Object getRawParamValue(SpellContext context, SpellParam<?> param) {
                return inputs.get(param.name);
            }
        };
        Random random = new Random(2);

        String[] strings = {"a", "b", "c", "A", "", "ab"};
        check(helper, random, inputs, exclusion, intersection, PsitweaksModeOptions.STRING,
                r -> StringListWrapper.make(pick(r, strings)), list -> ((StringListWrapper) list).asList(), Object::equals);

        Double[] numbers = {0.0D, -0.0D, 1.0D, 2.0D, 1.5D, -1.0D};
        check(helper, random, inputs, exclusion, intersection, PsitweaksModeOptions.NUMBER,
                r -> NumberListWrapper.make(pick(r, numbers)), list -> ((NumberListWrapper) list).asList(), Object::equals);

        double[] axes = {0.0D, -0.0D, 1.0D, Double.NaN};
        List<Vector3> vectors = new ArrayList<>();
        for (double x : axes) {
            for (double y : axes) {
                vectors.add(new Vector3(x, y, 1.0D));
            }
        }
        check(helper, random, inputs, exclusion, intersection, PsitweaksModeOptions.VECTOR,
                r -> VectorListWrapper.make(pick(r, vectors.toArray(new Vector3[0]))),
                list -> ((VectorListWrapper) list).asList(), Object::equals);

        ItemStack named = new ItemStack(Items.STONE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Named"));
        SpellItemValue[] items = {SpellItemValue.snapshot(new ItemStack(Items.STONE)), SpellItemValue.snapshot(new ItemStack(Items.STONE, 2)),
                SpellItemValue.snapshot(new ItemStack(Items.DIRT)), SpellItemValue.snapshot(named),
                SpellItemValue.snapshot(new ItemStack(Items.STONE))};
        check(helper, random, inputs, exclusion, intersection, PsitweaksModeOptions.ITEM,
                r -> SpellItemListWrapper.make(pick(r, items)), list -> ((SpellItemListWrapper) list).asList(), SpellItemValue::equivalent);

        List<BlockValue> blocks = new ArrayList<>();
        for (var dimension : List.of(Level.OVERWORLD, Level.NETHER)) {
            for (BlockPos pos : List.of(BlockPos.ZERO, new BlockPos(1, 0, 0))) {
                for (BlockState state : List.of(Blocks.STONE.defaultBlockState(), Blocks.DIRT.defaultBlockState())) {
                    blocks.add(new BlockValue(dimension, pos, state));
                    blocks.add(new BlockValue(dimension, pos.immutable(), state));
                }
            }
        }
        check(helper, random, inputs, exclusion, intersection, PsitweaksModeOptions.BLOCK,
                r -> BlockListWrapper.make(pick(r, blocks.toArray(new BlockValue[0]))),
                list -> ((BlockListWrapper) list).asList(), BlockListWrapper::equivalent);
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static <T> void check(GameTestHelper helper, Random random, Map<String, Object> inputs,
                                  PieceOperatorListExclusion exclusion, PieceOperatorListIntersection intersection,
                                  PsitweaksModeOption mode, Function<Random, Object> make, Function<Object, List<T>> values,
                                  BiPredicate<T, T> equal) throws SpellRuntimeException {
        exclusion.setModeOption(mode);
        intersection.setModeOption(mode);
        SpellContext context = new SpellContext();
        for (int i = 0; i < CASES; i++) {
            Object left = make.apply(random);
            Object right = make.apply(random);
            inputs.put(SpellParam.GENERIC_NAME_LIST1, left);
            inputs.put(SpellParam.GENERIC_NAME_LIST2, right);
            List<T> leftValues = values.apply(left);
            List<T> rightValues = values.apply(right);
            List<T> expectedExcluded = new ArrayList<>();
            List<T> expectedCommon = new ArrayList<>();
            for (T value : leftValues) {
                boolean found = false;
                for (T other : rightValues) {
                    if (equal.test(value, other)) {
                        found = true;
                        break;
                    }
                }
                (found ? expectedCommon : expectedExcluded).add(value);
            }
            List<T> excluded = values.apply(exclusion.execute(context));
            List<T> common = values.apply(intersection.execute(context));
            // Messages are built only on failure: Psi's Vector3#toString throws on NaN.
            if (!same(excluded, expectedExcluded)) {
                helper.fail(mode.id().getPath() + ": " + describe(leftValues) + " minus " + describe(rightValues) + " gave "
                        + describe(excluded) + ", expected " + describe(expectedExcluded));
            }
            if (!same(common, expectedCommon)) {
                helper.fail(mode.id().getPath() + ": " + describe(leftValues) + " and " + describe(rightValues) + " gave "
                        + describe(common) + ", expected " + describe(expectedCommon));
            }
        }
    }

    /** The same elements in the same order. Vectors by their bits, so that 0.0 and -0.0 are told apart. */
    private static <T> boolean same(List<T> actual, List<T> expected) {
        if (actual.size() != expected.size()) {
            return false;
        }
        for (int i = 0; i < actual.size(); i++) {
            Object a = actual.get(i);
            Object e = expected.get(i);
            if (a instanceof Vector3 va && e instanceof Vector3 ve) {
                if (Double.doubleToRawLongBits(va.x) != Double.doubleToRawLongBits(ve.x)
                        || Double.doubleToRawLongBits(va.y) != Double.doubleToRawLongBits(ve.y)
                        || Double.doubleToRawLongBits(va.z) != Double.doubleToRawLongBits(ve.z)) {
                    return false;
                }
            } else if (a instanceof Double da && e instanceof Double de) {
                if (Double.doubleToRawLongBits(da) != Double.doubleToRawLongBits(de)) {
                    return false;
                }
            } else if (a != e && !a.equals(e)) {
                return false;
            }
        }
        return true;
    }

    private static String describe(List<?> values) {
        List<String> parts = new ArrayList<>();
        for (Object value : values) {
            parts.add(value instanceof Vector3 v ? "(" + v.x + ", " + v.y + ", " + v.z + ")" : String.valueOf(value));
        }
        return parts.toString();
    }

    private static <T> List<T> pick(Random random, T[] values) {
        int size = random.nextInt(9);
        List<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(values[random.nextInt(values.length)]);
        }
        return result;
    }
}
