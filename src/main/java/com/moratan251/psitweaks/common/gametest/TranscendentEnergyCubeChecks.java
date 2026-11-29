package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Mekanism-only checks; call only when Mekanism is loaded. */
final class TranscendentEnergyCubeChecks {
    private TranscendentEnergyCubeChecks() {
    }

    /**
     * The cube's shape covers no whole face, so a block touching it still draws the face toward it. Otherwise that
     * face is culled and the hole shows through the open frame from the far side.
     */
    static void checkNeighbourFacesStayVisible(GameTestHelper helper) {
        BlockPos cube = new BlockPos(2, 2, 2);
        BlockState stone = Blocks.STONE.defaultBlockState();
        for (Direction side : Direction.values()) {
            helper.setBlock(cube.relative(side), stone);
        }
        for (Direction facing : Direction.values()) {
            helper.setBlock(cube, PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.get().defaultBlockState()
                    .setValue(BlockStateProperties.FACING, facing));
            BlockPos cubeAbsolute = helper.absolutePos(cube);
            for (Direction side : Direction.values()) {
                BlockPos neighbourAbsolute = cubeAbsolute.relative(side);
                helper.assertTrue(Block.shouldRenderFace(stone, helper.getLevel(), neighbourAbsolute, side.getOpposite(), cubeAbsolute),
                        "Stone on the " + side + " of a cube facing " + facing + " hides its face toward the cube");
            }
        }
    }
}
