package com.moratan251.psitweaks.common.gametest;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/** A block facing a direction. Mekanism 10.4 blocks use their own {@code facing} property, not the vanilla one. */
final class Facing {
    private Facing() {
    }

    /** The directions the block can face. */
    static java.util.Collection<Direction> values(Block block) {
        return ((DirectionProperty) block.getStateDefinition().getProperty("facing")).getPossibleValues();
    }

    static BlockState of(Block block, Direction direction) {
        DirectionProperty facing = (DirectionProperty) block.getStateDefinition().getProperty("facing");
        return block.defaultBlockState().setValue(facing, direction);
    }
}
