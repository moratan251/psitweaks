package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import com.moratan251.psitweaks.common.tile.machine.TileEntityPsionicGenerator;
import mekanism.api.math.FloatingLong;
import mekanism.api.energy.IEnergyContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.util.FakePlayer;
import java.util.List;
import java.util.UUID;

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

    /**
     * The link settings (link on or off, Psi per tick, last owner) stay with the block, as in 1.21.1: a Mekanism
     * configuration card neither takes them nor, from a card copied before the fix, pastes them.
     */
    static void checkConfigurationCardKeepsTheLinkSettings(GameTestHelper helper) {
        Block block = PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock();
        BlockPos targetPos = GENERATOR.east(2);
        helper.setBlock(GENERATOR, Facing.of(block, Direction.NORTH));
        helper.setBlock(targetPos, Facing.of(block, Direction.NORTH));
        TileEntityPsionicGenerator source = (TileEntityPsionicGenerator) helper.getBlockEntity(GENERATOR);
        TileEntityPsionicGenerator target = (TileEntityPsionicGenerator) helper.getBlockEntity(targetPos);
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "generator-card"));
        source.applySettings(60, true);
        List<String> linkKeys = List.of("linkActive", "consumePsiPerTick");

        CompoundTag saved = source.saveWithoutMetadata();
        helper.assertTrue(saved.getBoolean("linkActive") && saved.getInt("consumePsiPerTick") == 60,
                "The generator must still save its link settings: " + saved.getAllKeys());

        CompoundTag card = source.getConfigurationData(player);
        helper.assertTrue(linkKeys.stream().noneMatch(card::contains) && !card.contains("lastOwnerUUID"),
                "The configuration card took the link settings: " + card.getAllKeys());
        target.setConfigurationData(player, card);
        helper.assertTrue(!target.isLinkActive() && target.getConsumePsiPerTick() == 25,
                "The configuration card changed the link: on " + target.isLinkActive() + ", " + target.getConsumePsiPerTick() + " Psi/t");

        CompoundTag oldCard = card.copy();
        oldCard.putBoolean("linkActive", true);
        oldCard.putInt("consumePsiPerTick", 60);
        oldCard.putUUID("lastOwnerUUID", player.getUUID());
        target.setConfigurationData(player, oldCard);
        helper.assertTrue(!target.isLinkActive() && target.getConsumePsiPerTick() == 25,
                "A card copied before the fix turned the link on: on " + target.isLinkActive() + ", "
                        + target.getConsumePsiPerTick() + " Psi/t");
        helper.assertTrue(source.isLinkActive() && source.getConsumePsiPerTick() == 60, "Copying changed the source generator");
        helper.succeed();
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
