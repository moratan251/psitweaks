package com.moratan251.psitweaks.common.spells.wrapper;

import com.moratan251.psitweaks.api.PsitweaksListLike;
import com.moratan251.psitweaks.api.value.BlockValue;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A List of Blocks without equivalent duplicates, holding at most {@link SpellListLimits#MAX_ELEMENTS} elements.
 * {@link BlockValue} is immutable, so the elements are shared rather than copied: an element keeps its identity, which
 * lets the NBT pieces reuse its NBT within a cast.
 */
public final class BlockListWrapper implements Iterable<BlockValue>, PsitweaksListLike {
    public static final BlockListWrapper EMPTY = new BlockListWrapper(List.of());

    private final List<BlockValue> list;

    private BlockListWrapper(List<BlockValue> list) {
        this.list = List.copyOf(list);
    }

    public static BlockListWrapper make(List<BlockValue> values) {
        if (values == null || values.isEmpty()) {
            return EMPTY;
        }

        List<BlockValue> result = new ArrayList<>(Math.min(values.size(), SpellListLimits.MAX_ELEMENTS));
        Set<EquivalenceKey> seen = new HashSet<>();
        for (BlockValue value : values) {
            if (result.size() >= SpellListLimits.MAX_ELEMENTS) {
                break;
            }
            if (value != null && seen.add(new EquivalenceKey(value.dimension(), value.blockPos(), value.state()))) {
                result.add(value);
            }
        }

        return result.isEmpty() ? EMPTY : new BlockListWrapper(result);
    }

    public int size() {
        return list.size();
    }

    public BlockValue get(int index) {
        return list.get(index);
    }

    public List<BlockValue> asList() {
        return list;
    }

    @Override
    public Iterator<BlockValue> iterator() {
        return list.iterator();
    }

    @Override
    public String toString() {
        return list.toString();
    }

    public static boolean equivalent(BlockValue left, BlockValue right) {
        return left != null && right != null
                && Objects.equals(left.dimension(), right.dimension())
                && Objects.equals(left.blockPos(), right.blockPos())
                && Objects.equals(left.state(), right.state());
    }

    /**
     * A key that is equal for, and only for, {@link #equivalent} values, so that a hash set can find an equivalent element
     * without comparing against every element.
     */
    public static Object equivalenceKey(BlockValue value) {
        return new EquivalenceKey(value.dimension(), value.blockPos(), value.state());
    }

    /** The fields {@link #equivalent} compares. */
    private record EquivalenceKey(ResourceKey<Level> dimension, BlockPos pos, BlockState state) {
    }
}
