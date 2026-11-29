package com.moratan251.psitweaks.common.gametest;

import com.mojang.authlib.GameProfile;
import com.moratan251.psitweaks.common.chemicals.PsitweaksGases;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import java.util.List;
import java.util.UUID;
import mekanism.api.NBTConstants;
import mekanism.api.Upgrade;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasTank;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.math.FloatingLong;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.Attributes.AttributeInventory;
import mekanism.common.item.interfaces.IItemSustainedInventory;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;

/** Mekanism-only checks; call only when Mekanism is loaded. */
final class MachineItemSlotChecks {
    private static final long STORED_ENERGY = 1_000L;
    private static final long STORED_CHEMICAL = 500L;

    private MachineItemSlotChecks() {
    }

    /**
     * A machine's item keeps its slots: Mekanism 10.4 stores them in the item's data, and its tooltip reports them for
     * a block with an inventory whose item is a sustained inventory.
     */
    static void checkMachineItemsDescribeTheirSlots(GameTestHelper helper) {
        check(helper, PsitweaksMekanismBlocks.SCULK_ERODER.getBlock(), PsitweaksMekanismBlocks.SCULK_ERODER, new BlockPos(1, 1, 1));
        check(helper, PsitweaksMekanismBlocks.PROGRAM_RESEARCHER.getBlock(), PsitweaksMekanismBlocks.PROGRAM_RESEARCHER, new BlockPos(3, 1, 1));
        check(helper, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.getBlock(), PsitweaksMekanismBlocks.MATERIAL_MUTATOR, new BlockPos(1, 1, 3));
        check(helper, PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock(), PsitweaksMekanismBlocks.PSIONIC_GENERATOR, new BlockPos(3, 1, 3));
        check(helper, PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.getBlock(), PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE, new BlockPos(2, 1, 2));
        check(helper, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock(), PsitweaksMekanismBlocks.AUTONOMOUS_CASTER, new BlockPos(2, 1, 4));
    }

    /**
     * Breaking a machine keeps its contents in the dropped item, as with Mekanism's own machines: the item reads them
     * without crashing, spills them when it burns up, and gives them back when placed again.
     */
    static void checkBrokenMachinesKeepTheirContents(GameTestHelper helper) {
        breakAndRestore(helper, PsitweaksMekanismBlocks.SCULK_ERODER.getBlock());
        breakAndRestore(helper, PsitweaksMekanismBlocks.PROGRAM_RESEARCHER.getBlock());
        breakAndRestore(helper, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.getBlock());
        breakAndRestore(helper, PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock());
        breakAndRestore(helper, PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.getBlock());
        breakAndRestore(helper, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock());
    }

    private static void check(GameTestHelper helper, Block block, ItemLike item, BlockPos pos) {
        helper.setBlock(pos, block);
        if (!(helper.getBlockEntity(pos) instanceof TileEntityMekanism tile)) {
            helper.fail("No Mekanism tile for " + block);
            return;
        }
        helper.assertTrue(Attribute.has(block, AttributeInventory.class) == !tile.getInventorySlots(null).isEmpty(),
                block + " must declare its inventory");
        ItemStack stack = new ItemStack(item);
        helper.assertTrue(stack.getItem() instanceof IItemSustainedInventory, item + " must keep its machine's slots");
        ListTag contents = new ListTag();
        CompoundTag slot = new CompoundTag();
        slot.put(NBTConstants.ITEM, new ItemStack(Items.STONE).save(new CompoundTag()));
        slot.putByte(NBTConstants.CONTAINER, (byte) 0);
        contents.add(slot);
        ((IItemSustainedInventory) stack.getItem()).setSustainedInventory(contents, stack);
        helper.assertTrue(((IItemSustainedInventory) stack.getItem()).hasSustainedInventory(stack),
                item + " must report its stored contents");
    }

    private static void breakAndRestore(GameTestHelper helper, Block block) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(pos);
        helper.setBlock(pos, block);
        TileEntityMekanism tile = (TileEntityMekanism) helper.getBlockEntity(pos);
        ItemStack stored = fillFirstSlot(helper, tile, block);
        // The Autonomous Caster runs on Psionic Echo alone and has no energy container.
        boolean powered = !tile.getEnergyContainers(null).isEmpty();
        if (powered) {
            tile.getEnergyContainers(null).get(0).setEnergy(FloatingLong.create(STORED_ENERGY));
        }
        boolean muffled = tile.supportsUpgrades() && tile.getComponent().supports(Upgrade.MUFFLING);
        if (muffled) {
            tile.getComponent().addUpgrades(Upgrade.MUFFLING, 1);
        }
        List<IGasTank> tanks = tile.getGasTanks(null);
        if (!tanks.isEmpty()) {
            tanks.get(0).setStack(new GasStack(PsitweaksGases.PSIONIC_ECHO.get(), STORED_CHEMICAL));
        }

        level.destroyBlock(absolute, true, new FakePlayer(level, new GameProfile(UUID.randomUUID(), "machine-breaker")));
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2));
        helper.assertTrue(drops.size() == 1 && drops.get(0).getItem().is(block.asItem()),
                block + " must drop only itself, got " + drops.stream().map(ItemEntity::getItem).toList());
        ItemStack dropped = drops.get(0).getItem().copy();
        drops.forEach(ItemEntity::discard);
        helper.assertTrue(dropped.getItem() instanceof IItemSustainedInventory inventory && inventory.hasSustainedInventory(dropped),
                block + " item lost its contents");

        // Burning up spills the stored item (and installed upgrades) instead of crashing.
        ItemEntity burning = new ItemEntity(level, absolute.getX() + 0.5, absolute.getY() + 0.5, absolute.getZ() + 0.5, dropped.copy());
        burning.hurt(level.damageSources().lava(), Float.MAX_VALUE);
        List<ItemEntity> spilled = level.getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(2));
        helper.assertTrue(burning.isRemoved() && spilled.stream().anyMatch(entity -> ItemStack.isSameItem(entity.getItem(), stored)),
                block + " item spilled " + spilled.stream().map(ItemEntity::getItem).toList() + " without " + stored);
        spilled.forEach(ItemEntity::discard);

        // Placing it again gives everything back.
        helper.setBlock(pos, block);
        block.setPlacedBy(level, absolute, level.getBlockState(absolute), null, dropped);
        TileEntityMekanism placed = (TileEntityMekanism) helper.getBlockEntity(pos);
        helper.assertTrue(placed.getInventorySlots(null).stream().anyMatch(slot -> ItemStack.isSameItem(slot.getStack(), stored)),
                block + " lost its item when placed again");
        if (powered) {
            helper.assertTrue(placed.getEnergyContainers(null).get(0).getEnergy().equals(FloatingLong.create(STORED_ENERGY)), block + " lost its energy");
        }
        if (muffled) {
            helper.assertTrue(placed.getComponent().getUpgrades(Upgrade.MUFFLING) == 1, block + " lost its upgrade");
        }
        if (!tanks.isEmpty()) {
            helper.assertTrue(placed.getGasTanks(null).get(0).getStored() == STORED_CHEMICAL, block + " lost its chemical");
        }
        helper.setBlock(pos, Blocks.AIR);
    }

    /** Puts a stone, or an energy tablet for charge-only machines, into the first slot that takes it. */
    private static ItemStack fillFirstSlot(GameTestHelper helper, TileEntityMekanism tile, Block block) {
        for (ItemStack candidate : List.of(new ItemStack(Items.STONE), new ItemStack(MekanismItems.ENERGY_TABLET.get()))) {
            for (IInventorySlot slot : tile.getInventorySlots(null)) {
                if (slot.isItemValid(candidate)) {
                    slot.setStack(candidate.copy());
                    return candidate;
                }
            }
        }
        helper.fail(block + " takes neither a stone nor an energy tablet");
        return ItemStack.EMPTY;
    }
}
