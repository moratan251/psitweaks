package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.TileEntityPsionicGenerator;
import mekanism.api.math.FloatingLong;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Mekanism-only checks; call only when Mekanism is loaded. */
final class PsionicGeneratorChecks {
    private static final BlockPos GENERATOR = new BlockPos(2, 1, 2);
    private static final int TICKS = 20;
    /** 25600 FE/tick in Mekanism's joules (2.5 J per FE). */
    private static final long EJECT_RATE_JOULES = 64_000L;

    private PsionicGeneratorChecks() {
    }

    /**
     * Facing north, the generator ejects into a receiver on its back (south) at up to 25600 FE/tick and into none of
     * the receivers on its side or top. Mekanism 10.4 builds the side config with the block entity, so placing it
     * with or without its item gives the same config.
     */
    static void checkEjectsOutOfItsBack(GameTestHelper helper, boolean fromItem) {
        Block block = PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock();
        helper.setBlock(GENERATOR, Facing.of(block, Direction.NORTH));
        TileEntityPsionicGenerator generator = (TileEntityPsionicGenerator) helper.getBlockEntity(GENERATOR);
        FloatingLong stored = TileEntityPsionicGenerator.getConfiguredEnergyCapacity();
        generator.getEnergyContainer().setEnergy(stored);
        IEnergyContainer back = placeReceiver(helper, GENERATOR.south(), Direction.SOUTH);
        IEnergyContainer side = placeReceiver(helper, GENERATOR.east(), Direction.EAST);
        IEnergyContainer top = placeReceiver(helper, GENERATOR.above(), Direction.UP);

        helper.runAfterDelay(TICKS, () -> {
            FloatingLong ejected = stored.subtract(generator.getEnergyContainer().getEnergy());
            helper.assertTrue(ejected.greaterThan(FloatingLong.ZERO) && back.getEnergy().equals(ejected),
                    "ejected " + ejected + " J, the receiver on the back got " + back.getEnergy() + " J");
            helper.assertTrue(ejected.smallerOrEqual(FloatingLong.create((TICKS + 1) * EJECT_RATE_JOULES)),
                    "ejected " + ejected + " J in " + TICKS + " ticks, over 25600 FE/tick");
            helper.assertTrue(side.getEnergy().isZero() && top.getEnergy().isZero(),
                    "ejected into the side (" + side.getEnergy() + " J) or the top (" + top.getEnergy() + " J)");
            helper.succeed();
        });
    }

    /** An energy cube with its default config: input on every side but its front, which faces away. */
    private static IEnergyContainer placeReceiver(GameTestHelper helper, BlockPos pos, Direction away) {
        Block cube = PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.getBlock();
        // The 1.20.1 cube faces only sideways; the one on top faces north, which is away from the generator too.
        helper.setBlock(pos, Facing.of(cube, Facing.values(cube).contains(away) ? away : Direction.NORTH));
        TileEntityMekanism tile = (TileEntityMekanism) helper.getBlockEntity(pos);
        return tile.getEnergyContainers(null).get(0);
    }
}
