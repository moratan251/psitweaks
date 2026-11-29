package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import vazkii.psi.common.block.BlockConjured;

/** Every Psitweaks block that can be broken into a drop has a loot table. Conjured blocks drop nothing by design. */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BlockLootTableGameTests {
    private BlockLootTableGameTests() {
    }

    @GameTest(template = "psi110_empty")
    public static void everyBlockHasALootTable(GameTestHelper helper) {
        LootDataManager lootData = helper.getLevel().getServer().getLootData();
        List<ResourceLocation> missing = new ArrayList<>();
        for (Map.Entry<ResourceKey<Block>, Block> entry : ForgeRegistries.BLOCKS.getEntries()) {
            ResourceLocation id = entry.getKey().location();
            Block block = entry.getValue();
            if (!Psitweaks.MOD_ID.equals(id.getNamespace()) || block instanceof BlockConjured) {
                continue;
            }
            ResourceLocation table = block.getLootTable();
            if (BuiltInLootTables.EMPTY.equals(table)) {
                continue;
            }
            if (lootData.getElement(new LootDataId<>(LootDataType.TABLE, table)) == null) {
                missing.add(id);
            }
        }
        helper.assertTrue(missing.isEmpty(), "Blocks without a loot table: " + missing);
        helper.succeed();
    }
}
