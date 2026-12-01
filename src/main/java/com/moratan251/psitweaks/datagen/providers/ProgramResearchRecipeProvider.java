package com.moratan251.psitweaks.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import vazkii.psi.common.item.base.ModItems;

public final class ProgramResearchRecipeProvider {
    private ProgramResearchRecipeProvider() {
    }

    static void addRecipes(Map<ResourceLocation, JsonObject> recipes) {
        // 研究の段: 段 1 は時間加速なしで終わる短さ（1〜2 分）。段 2 からは作動式: 時間加速で縮める前提で長くし（段 2 = 5〜10 分、段 3 = 30 分前後で超位注入だけ 10 分、段 4 = 45 分〜1 時間 15 分、段 5 = 2 時間前後で流星群だけ 4 時間）、
        // FE/t は加速した倍率を掛けても発電で賄える低さにする（段 2 = 2,000、段 3 = 4,000、段 4 = 10,000、段 5 = 40,000）。
        research(recipes, "program_cocytus", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                inputId(mekanism("pellet_antimatter"), 32),
                input(Items.BLUE_ICE, 64),
                input(PsitweaksItems.ALLOY_HYPOSTASIS, 64),
                input(Items.HEART_OF_THE_SEA, 32),
                input(PsitweaksItems.PSYCHEONIC_METAL_INGOT, 64)
        ), PsitweaksItems.PROGRAM_COCYTUS, 40_000L, 144_000);

        research(recipes, "program_time_accelerate", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.CLOCK, 8),
                input(Items.REDSTONE_BLOCK, 8),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8),
                input(Items.POWERED_RAIL, 32)
        ), PsitweaksItems.PROGRAM_TIME_ACCELERATE, 1_000L, 1_200);

        research(recipes, "program_flight", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP, 16),
                input(PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP, 1),
                input(Items.FEATHER, 32),
                input(PsitweaksItems.GRAVITON_FACTOR, 4)
        ), PsitweaksItems.PROGRAM_FLIGHT, 4_000L, 36_000);

        research(recipes, "program_phonon_maser", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                inputId(mekanism("laser"), 1),
                input(Items.AMETHYST_SHARD, 12),
                input(PsitweaksItems.FLASHMETAL, 8),
                input(Items.NOTE_BLOCK, 48)
        ), PsitweaksItems.PROGRAM_PHONON_MASER, 4_000L, 36_000);

        research(recipes, "program_meteor_line", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.NETHER_STAR, 64),
                inputId(mekanism("pellet_antimatter"), 64),
                input(PsitweaksItems.PHOTON_GLITTER, 64),
                input(PsitweaksItems.PSYCHEONIC_METAL_INGOT, 64),
                input(PsitweaksItems.PSYCHEONIC_METAL_INGOT, 64)
        ), PsitweaksItems.PROGRAM_METEOR_LINE, 40_000L, 288_000);

        research(recipes, "program_dry_meteor", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.PACKED_ICE, 16),
                input(ModItems.psimetal.get(), 32),
                input(Items.BONE, 16)
        ), PsitweaksItems.PROGRAM_DRY_METEOR, 2_000L, 2_400);

        research(recipes, "program_supreme_infusion", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.NETHERITE_SCRAP, 1),
                input(PsitweaksItems.FLASHMETAL, 8),
                input(PsitweaksItems.ALLOY_PSION, 24),
                input(Items.AMETHYST_BLOCK, 16)
        ), PsitweaksItems.PROGRAM_SUPREME_INFUSION, 4_000L, 12_000);

        research(recipes, "program_molecular_divider", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(ModItems.psigem.get(), 32),
                input(PsitweaksItems.QUANTIZED_PLATE, 4),
                input(PsitweaksItems.HEAVY_PSIMETAL, 8),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 3)
        ), PsitweaksItems.PROGRAM_MOLECULAR_DIVIDER, 10_000L, 72_000);

        if (com.moratan251.psitweaks.common.compat.MekanismCompat.RADIATION_INJECTION_ENABLED) {
            research(recipes, "program_radiation_injection", List.of(
                    input(PsitweaksItems.PROGRAM_BLANK, 1),
                    inputId(mekanism("ingot_uranium"), 16),
                    inputId(mekanism("ingot_lead"), 8),
                    input(PsitweaksItems.CHAOTIC_PSIMETAL, 8)
            ), PsitweaksItems.PROGRAM_RADIATION_INJECTION, 2_000L, 12_000);
        }

        research(recipes, "program_radiation_filter", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                inputId(mekanism("ingot_lead"), 16),
                inputId(mekanism("dust_fluorite"), 16),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8)
        ), PsitweaksItems.PROGRAM_RADIATION_FILTER, 2_000L, 12_000);

        research(recipes, "program_cure_radiation", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(PsitweaksItems.PSYCHEONIC_METAL_INGOT, 4),
                input(Items.GOLDEN_APPLE, 16),
                inputId(mekanism("ingot_lead"), 32),
                input(PsitweaksItems.ANTINITE_INGOT, 32)
        ), PsitweaksItems.PROGRAM_CURE_RADIATION, 10_000L, 72_000);

        research(recipes, "program_guillotine", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.WITHER_SKELETON_SKULL, 1),
                input(Items.ANVIL, 3),
                input(ModItems.psimetalSword.get(), 1),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 16)
        ), PsitweaksItems.PROGRAM_GUILLOTINE, 2_000L, 9_000);

        research(recipes, "program_active_air_mine", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.TNT, 8),
                input(ModItems.psidust.get(), 16),
                input(ModItems.psigem.get(), 2)
        ), PsitweaksItems.PROGRAM_ACTIVE_AIR_MINE, 1_000L, 1_200);

        research(recipes, "program_die_flex", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(PsitweaksItems.PSIONIC_CONTROL_CIRCUIT, 4),
                input(ModItems.psimetal.get(), 16),
                input(ModItems.psigem.get(), 4)
        ), PsitweaksItems.PROGRAM_DIE_FLEX, 1_000L, 1_200);

        research(recipes, "program_jump_flex", List.of(
                input(PsitweaksItems.PROGRAM_DIE_FLEX, 1),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 4),
                input(PsitweaksItems.FLASHMETAL, 16),
                inputId(mekanism("teleportation_core"), 4)
        ), PsitweaksItems.PROGRAM_JUMP_FLEX, 4_000L, 36_000);

        research(recipes, "program_switch_flex", List.of(
                input(PsitweaksItems.PROGRAM_JUMP_FLEX, 1),
                input(PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT, 4),
                input(PsitweaksItems.HEAVY_PSIMETAL, 16),
                inputId(mekanism("pellet_polonium"), 4)
        ), PsitweaksItems.PROGRAM_SWITCH_FLEX, 10_000L, 90_000);

        research(recipes, "program_material_mutation", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                catalyst(PsitweaksItems.PHILOSOPHERS_STONE, 1),
                input(Items.SCULK_CATALYST, 1),
                input(PsitweaksItems.STRING_A, 2),
                input(PsitweaksItems.ANTINITE_INGOT, 32),
                input(PsitweaksItems.ALLOY_PSIONIC_ECHO, 16)
        ), PsitweaksItems.PROGRAM_MATERIAL_MUTATION, 10_000L, 54_000);

        research(recipes, "program_mass_block_break", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(ModItems.psigem.get(), 16),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8),
                input(Items.TNT, 16)
        ), PsitweaksItems.PROGRAM_MASS_BLOCK_BREAK, 1_500L, 2_400);

        research(recipes, "program_mass_harvest", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(ModItems.psigem.get(), 16),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8),
                input(Items.HAY_BLOCK, 16)
        ), PsitweaksItems.PROGRAM_MASS_HARVEST, 1_500L, 2_400);

        research(recipes, "program_ender_chest", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.ENDER_CHEST, 1),
                input(ModItems.psimetal.get(), 8)
        ), PsitweaksItems.PROGRAM_ENDER_CHEST, 1_000L, 1_200);

        research(recipes, "program_idea_storage", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(PsitweaksItems.QUANTIZED_PLATE, 4),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 8),
                inputId(mekanism("quantum_entangloporter"), 2),
                input(PsitweaksItems.DIMENSIONAL_CRYSTAL, 2),
                input(PsitweaksItems.PSYCHEONIC_METAL_INGOT, 1)
        ), PsitweaksItems.PROGRAM_IDEA_STORAGE, 10_000L, 90_000);

        // 戦闘系魔法: 研究の重さは必要な CAD の段階に合わせる(疑似隕石とマイクロブラックホールは終盤向けとして重め)
        research(recipes, "program_chain_lightning", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.LIGHTNING_ROD, 8),
                input(Items.COPPER_BLOCK, 16),
                input(Items.REDSTONE_BLOCK, 8),
                input(ModItems.psigem.get(), 4),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8)
        ), PsitweaksItems.PROGRAM_CHAIN_LIGHTNING, 1_500L, 2_400);

        research(recipes, "program_mine_genesis", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.SCULK_SENSOR, 4),
                input(Items.PISTON, 16),
                input(Items.TNT, 16),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8)
        ), PsitweaksItems.PROGRAM_MINE_GENESIS, 2_000L, 2_400);

        research(recipes, "program_dancing_blades", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(ModItems.psimetalSword.get(), 3),
                input(enchantedBook(Enchantments.LOYALTY), 1),
                input(PsitweaksItems.FLASHMETAL, 16),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 3)
        ), PsitweaksItems.PROGRAM_DANCING_BLADES, 4_000L, 36_000);

        research(recipes, "program_pseudo_meteor", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.NETHER_STAR, 2),
                input(Items.FIRE_CHARGE, 32),
                input(Items.MAGMA_BLOCK, 32),
                input(PsitweaksItems.HEAVY_PSIMETAL, 32),
                input(PsitweaksItems.ANTINITE_INGOT, 8)
        ), PsitweaksItems.PROGRAM_PSEUDO_METEOR, 10_000L, 72_000);

        research(recipes, "program_burst", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.GHAST_TEAR, 32),
                input(Items.MAGMA_CREAM, 32),
                input(PsitweaksItems.HEAVY_PSIMETAL, 16),
                input(PsitweaksItems.ANTINITE_INGOT, 16)
        ), PsitweaksItems.PROGRAM_BURST, 10_000L, 90_000);

        research(recipes, "program_micro_black_hole", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.HEAVY_CORE, 1),
                inputId(mekanism("pellet_antimatter"), 8),
                input(PsitweaksItems.DIMENSIONAL_CRYSTAL, 4),
                input(Items.NETHER_STAR, 8),
                input(PsitweaksItems.GRAVITIZED_PLATE, 24)
        ), PsitweaksItems.PROGRAM_MICRO_BLACK_HOLE, 40_000L, 144_000);

        research(recipes, "program_parade", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.ARMOR_STAND, 4),
                input(Items.FERMENTED_SPIDER_EYE, 16),
                input(Items.TINTED_GLASS, 16),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 8),
                input(PsitweaksItems.ANTINITE_INGOT, 16)
        ), PsitweaksItems.PROGRAM_PARADE, 10_000L, 54_000);

        research(recipes, "program_gram_demolition", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.PISTON, 16),
                input(ModItems.psigem.get(), 16),
                input(PsitweaksItems.FLASHMETAL, 8),
                input(PsitweaksItems.ECHO_CONTROL_CIRCUIT, 2)
        ), PsitweaksItems.PROGRAM_GRAM_DEMOLITION, 4_000L, 36_000);

        // 領域魔法（段 1）: 今の 8 つの領域を開く。
        research(recipes, "program_zone_magic", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                input(Items.GLASS, 64),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 8),
                input(ModItems.psigem.get(), 16)
        ), PsitweaksItems.PROGRAM_ZONE_MAGIC, 2_000L, 2_400);

        // 加速領域（段 2）: プログラム: 領域魔法とプログラム: 時間加速を消費する（空白のプログラムは使わない）。
        research(recipes, "program_acceleration_zone", List.of(
                input(PsitweaksItems.PROGRAM_ZONE_MAGIC, 1),
                input(PsitweaksItems.PROGRAM_TIME_ACCELERATE, 1),
                input(Items.CLOCK, 8),
                input(Items.BONE_BLOCK, 16),
                input(Items.AMETHYST_SHARD, 16),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 16)
        ), PsitweaksItems.PROGRAM_ACCELERATION_ZONE, 2_000L, 6_000);

        // 減速領域（段 2）: プログラム: 領域魔法を消費する（空白のプログラムは使わない）。
        research(recipes, "program_deceleration_zone", List.of(
                input(PsitweaksItems.PROGRAM_ZONE_MAGIC, 1),
                input(Items.COBWEB, 16),
                input(Items.SOUL_SAND, 16),
                input(Items.CLOCK, 8),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 16)
        ), PsitweaksItems.PROGRAM_DECELERATION_ZONE, 2_000L, 6_000);

        // 除染（段 3、Mekanism のみ）: 領域ではないので領域魔法は要らず、放射線除去より下の段なので放射線除去も使わない。
        research(recipes, "program_decontamination", List.of(
                input(PsitweaksItems.PROGRAM_BLANK, 1),
                inputId(mekanism("ingot_lead"), 16),
                inputId(mekanism("dust_fluorite"), 16),
                inputId(mekanism("hdpe_sheet"), 8),
                input(PsitweaksItems.FLASHMETAL, 8)
        ), PsitweaksItems.PROGRAM_DECONTAMINATION, 4_000L, 36_000);

        // 汚染領域（段 2、Mekanism のみ）: 材料はプログラム: 領域魔法（研究で消費し、空白のプログラムは使わない）。
        research(recipes, "program_contamination_zone", List.of(
                input(PsitweaksItems.PROGRAM_ZONE_MAGIC, 1),
                inputId(mekanism("ingot_uranium"), 32),
                input(PsitweaksItems.CHAOTIC_PSIMETAL, 16),
                inputId(mekanism("fluorite_gem"), 32)
        ), PsitweaksItems.PROGRAM_CONTAMINATION_ZONE, 2_000L, 12_000);
    }

    private static void research(Map<ResourceLocation, JsonObject> recipes, String id, List<JsonObject> inputs,
                                   ItemLike output, long energyPerTick, int time) {
        recipes.put(Psitweaks.location("program_research/" + id), research(inputs, output, energyPerTick, time));
    }

    private static JsonObject research(List<JsonObject> inputs, ItemLike output, long energyPerTick, int time) {
        JsonObject root = new JsonObject();
        JsonArray inputArray = new JsonArray();

        root.addProperty("type", "psitweaks:program_research");
        inputs.forEach(inputArray::add);
        root.add("inputs", inputArray);
        root.add("output", result(output));
        root.addProperty("energy_per_tick", energyPerTick);
        root.addProperty("time", time);

        return root;
    }

    private static JsonObject input(ItemLike item, int count) {
        return input(item, count, true);
    }

    private static JsonObject inputId(ResourceLocation item, int count) {
        return input(item.toString(), count, true);
    }

    private static JsonObject catalyst(ItemLike item, int count) {
        return input(item, count, false);
    }

    private static JsonObject input(ItemLike item, int count, boolean consume) {
        return input(itemId(item), count, consume);
    }

    private static JsonObject input(String itemId, int count, boolean consume) {
        return input(ingredient(itemId), count, consume);
    }

    private static JsonObject input(JsonObject ingredient, int count) {
        return input(ingredient, count, true);
    }

    private static JsonObject input(JsonObject ingredient, int count, boolean consume) {
        JsonObject input = new JsonObject();
        input.add("ingredient", ingredient);
        input.addProperty("count", count);
        if (!consume) {
            input.addProperty("consume", false);
        }
        return input;
    }

    /** An enchanted book storing {@code enchantment} at any level, alongside any other enchantments. */
    static JsonObject enchantedBook(ResourceKey<Enchantment> enchantment) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("type", Psitweaks.location("enchanted_book").toString());
        ingredient.addProperty("enchantment", enchantment.location().toString());
        return ingredient;
    }

    private static JsonObject ingredient(String item) {
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", item);
        return ingredient;
    }

    private static JsonObject result(ItemLike item) {
        JsonObject result = new JsonObject();
        result.addProperty("id", itemId(item));
        result.addProperty("count", 1);
        return result;
    }

    private static String itemId(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).toString();
    }

    private static ResourceLocation mekanism(String path) {
        return ResourceLocation.fromNamespaceAndPath("mekanism", path);
    }
}
