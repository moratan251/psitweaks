package com.moratan251.psitweaks.common.gametest;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

/** Block capability lookups by position, the way the 1.21.1 tests read them. Returns null when there is none. */
final class TestCapabilities {
    private TestCapabilities() {
    }

    @Nullable
    static <T> T block(Level level, BlockPos pos, Capability<T> capability, @Nullable Direction side) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity == null ? null : blockEntity.getCapability(capability, side).resolve().orElse(null);
    }

    @Nullable
    static IEnergyStorage energy(Level level, BlockPos pos, @Nullable Direction side) {
        return block(level, pos, ForgeCapabilities.ENERGY, side);
    }

    @Nullable
    static IItemHandler items(Level level, BlockPos pos, @Nullable Direction side) {
        return block(level, pos, ForgeCapabilities.ITEM_HANDLER, side);
    }

    @Nullable
    static IFluidHandler fluids(Level level, BlockPos pos, @Nullable Direction side) {
        return block(level, pos, ForgeCapabilities.FLUID_HANDLER, side);
    }
}
