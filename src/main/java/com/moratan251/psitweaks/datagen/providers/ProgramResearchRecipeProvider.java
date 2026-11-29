package com.moratan251.psitweaks.datagen.providers;

import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.recipe.EnchantedBookIngredient;
import com.moratan251.psitweaks.datagen.builders.ProgramResearchRecipeBuilder;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;
import vazkii.psi.common.item.base.ModItems;

import java.util.Objects;
import java.util.function.Consumer;

public final class ProgramResearchRecipeProvider {

    private ProgramResearchRecipeProvider() {
    }

    /**
     * 研究の段: 段 1 は時間加速なしで終わる短さ（1〜2 分）。段 2 からは作動式: 時間加速で縮める前提で長くし、FE/t は段ごとに
     * 上げる（段 2 = 2,000、段 3 = 4,000、段 4 = 10,000、段 5 = 40,000）。
     */
    public static void addRecipes(Consumer<FinishedRecipe> consumer) {
        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_COCYTUS.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(mekanism("pellet_antimatter"), 8)
                .requires(Items.BLUE_ICE, 64)
                .requires(PsitweaksItems.ALLOY_HYPOSTASIS.get(), 64)
                .requires(Items.HEART_OF_THE_SEA, 4)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 64)
                .energyPerTick(40_000L)
                .time(144_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_cocytus"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_TIME_ACCELERATE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.CLOCK, 8)
                .requires(Items.REDSTONE_BLOCK, 8)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .requires(Items.POWERED_RAIL, 32)
                .energyPerTick(1_000L)
                .time(1_200)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_time_accelerate"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_FLIGHT.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP.get(), 16)
                .requires(PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP.get(), 1)
                .requires(Items.FEATHER, 32)
                .requires(PsitweaksItems.GRAVITON_FACTOR.get(), 4)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_flight"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_PHONON_MASER.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(mekanism("laser"), 1)
                .requires(Items.AMETHYST_SHARD, 12)
                .requires(PsitweaksItems.FLASHMETAL.get(), 8)
                .requires(Items.NOTE_BLOCK, 48)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_phonon_maser"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_METEOR_LINE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.NETHER_STAR, 24)
                .requires(mekanism("pellet_antimatter"), 16)
                .requires(PsitweaksItems.PHOTON_GLITTER.get(), 32)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 64)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 64)
                .energyPerTick(40_000L)
                .time(288_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_meteor_line"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_DRY_METEOR.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.PACKED_ICE, 16)
                .requires(ModItems.psimetal, 32)
                .requires(Items.BONE, 16)
                .energyPerTick(2_000L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_dry_meteor"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_SUPREME_INFUSION.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.NETHERITE_SCRAP, 1)
                .requires(PsitweaksItems.FLASHMETAL.get(), 8)
                .requires(PsitweaksItems.ALLOY_PSION.get(), 24)
                .requires(Items.AMETHYST_BLOCK, 16)
                .energyPerTick(4_000L)
                .time(12_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_supreme_infusion"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MOLECULAR_DIVIDER.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(ModItems.psigem, 32)
                .requires(PsitweaksItems.QUANTIZED_PLATE.get(), 4)
                .requires(PsitweaksItems.HEAVY_PSIMETAL.get(), 8)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 3)
                .energyPerTick(10_000L)
                .time(72_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_molecular_divider"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_RADIATION_FILTER.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(mekanism("ingot_lead"), 16)
                .requires(mekanism("dust_fluorite"), 16)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .energyPerTick(2_000L)
                .time(12_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_radiation_filter"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_CURE_RADIATION.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 4)
                .requires(Items.GOLDEN_APPLE, 16)
                .requires(mekanism("ingot_lead"), 32)
                .requires(PsitweaksItems.ANTINITE_INGOT.get(), 32)
                .energyPerTick(10_000L)
                .time(72_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_cure_radiation"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_GUILLOTINE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.WITHER_SKELETON_SKULL, 1)
                .requires(Items.ANVIL, 3)
                .requires(ModItems.psimetalSword, 1)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 16)
                .energyPerTick(2_000L)
                .time(9_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_guillotine"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_ACTIVE_AIR_MINE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.TNT, 8)
                .requires(ModItems.psidust, 16)
                .requires(ModItems.psigem, 2)
                .energyPerTick(1_000L)
                .time(1_200)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_active_air_mine"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_DIE_FLEX.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get(), 4)
                .requires(ModItems.psimetal, 16)
                .requires(ModItems.psigem, 4)
                .energyPerTick(1_000L)
                .time(1_200)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_die_flex"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_JUMP_FLEX.get())
                .requires(PsitweaksItems.PROGRAM_DIE_FLEX.get(), 1)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 4)
                .requires(PsitweaksItems.FLASHMETAL.get(), 16)
                .requires(mekanism("teleportation_core"), 4)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_jump_flex"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_SWITCH_FLEX.get())
                .requires(PsitweaksItems.PROGRAM_JUMP_FLEX.get(), 1)
                .requires(PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get(), 4)
                .requires(PsitweaksItems.HEAVY_PSIMETAL.get(), 16)
                .requires(mekanism("pellet_polonium"), 4)
                .energyPerTick(10_000L)
                .time(90_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_switch_flex"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MATERIAL_MUTATION.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requiresCatalyst(PsitweaksItems.PHILOSOPHERS_STONE.get(), 1)
                .requires(Items.SCULK_CATALYST, 1)
                .requires(PsitweaksItems.STRING_A.get(), 2)
                .requires(PsitweaksItems.ANTINITE_INGOT.get(), 32)
                .requires(PsitweaksItems.ALLOY_PSIONIC_ECHO.get(), 16)
                .energyPerTick(10_000L)
                .time(54_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_material_mutation"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MASS_BLOCK_BREAK.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(ModItems.psigem, 16)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .requires(Items.TNT, 16)
                .energyPerTick(1_500L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_mass_block_break"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MASS_HARVEST.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(ModItems.psigem, 16)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .requires(Items.HAY_BLOCK, 16)
                .energyPerTick(1_500L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_mass_harvest"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_ENDER_CHEST.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.ENDER_CHEST, 1)
                .requires(ModItems.psimetal, 8)
                .energyPerTick(1_000L)
                .time(1_200)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_ender_chest"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_IDEA_STORAGE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(PsitweaksItems.QUANTIZED_PLATE.get(), 4)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 8)
                .requires(mekanism("quantum_entangloporter"), 2)
                .requires(PsitweaksItems.DIMENSIONAL_CRYSTAL.get(), 2)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 1)
                .energyPerTick(10_000L)
                .time(90_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_idea_storage"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_CHAIN_LIGHTNING.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.LIGHTNING_ROD, 8)
                .requires(Items.COPPER_BLOCK, 16)
                .requires(Items.REDSTONE_BLOCK, 8)
                .requires(ModItems.psigem, 4)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .energyPerTick(1_500L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_chain_lightning"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MINE_GENESIS.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.SCULK_SENSOR, 4)
                .requires(Items.PISTON, 16)
                .requires(Items.TNT, 16)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .energyPerTick(2_000L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_mine_genesis"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_DANCING_BLADES.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(ModItems.psimetalSword, 3)
                .requires(new EnchantedBookIngredient(Enchantments.LOYALTY), 1)
                .requires(PsitweaksItems.FLASHMETAL.get(), 16)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 3)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_dancing_blades"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_PSEUDO_METEOR.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.NETHER_STAR, 2)
                .requires(Items.FIRE_CHARGE, 32)
                .requires(Items.MAGMA_BLOCK, 32)
                .requires(PsitweaksItems.HEAVY_PSIMETAL.get(), 32)
                .requires(PsitweaksItems.ANTINITE_INGOT.get(), 8)
                .energyPerTick(10_000L)
                .time(72_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_pseudo_meteor"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_BURST.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.GHAST_TEAR, 32)
                .requires(Items.MAGMA_CREAM, 32)
                .requires(PsitweaksItems.HEAVY_PSIMETAL.get(), 16)
                .requires(PsitweaksItems.ANTINITE_INGOT.get(), 16)
                .energyPerTick(10_000L)
                .time(90_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_burst"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_MICRO_BLACK_HOLE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.LODESTONE, 1)
                .requires(mekanism("pellet_antimatter"), 8)
                .requires(PsitweaksItems.DIMENSIONAL_CRYSTAL.get(), 4)
                .requires(Items.NETHER_STAR, 8)
                .requires(PsitweaksItems.GRAVITIZED_PLATE.get(), 24)
                .energyPerTick(40_000L)
                .time(144_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_micro_black_hole"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_PARADE.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.ARMOR_STAND, 4)
                .requires(Items.FERMENTED_SPIDER_EYE, 16)
                .requires(Items.TINTED_GLASS, 16)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 8)
                .requires(PsitweaksItems.ANTINITE_INGOT.get(), 16)
                .energyPerTick(10_000L)
                .time(54_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_parade"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_GRAM_DEMOLITION.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.PISTON, 16)
                .requires(ModItems.psigem, 16)
                .requires(PsitweaksItems.FLASHMETAL.get(), 8)
                .requires(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get(), 2)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_gram_demolition"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_ZONE_MAGIC.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(Items.GLASS, 64)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 8)
                .requires(ModItems.psigem, 16)
                .energyPerTick(2_000L)
                .time(2_400)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_zone_magic"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_ACCELERATION_ZONE.get())
                .requires(PsitweaksItems.PROGRAM_ZONE_MAGIC.get(), 1)
                .requires(PsitweaksItems.PROGRAM_TIME_ACCELERATE.get(), 1)
                .requires(Items.CLOCK, 8)
                .requires(Items.BONE_BLOCK, 16)
                .requires(Items.AMETHYST_SHARD, 16)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 16)
                .energyPerTick(2_000L)
                .time(6_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_acceleration_zone"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_DECELERATION_ZONE.get())
                .requires(PsitweaksItems.PROGRAM_ZONE_MAGIC.get(), 1)
                .requires(Items.COBWEB, 16)
                .requires(Items.SOUL_SAND, 16)
                .requires(Items.CLOCK, 8)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 16)
                .energyPerTick(2_000L)
                .time(6_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_deceleration_zone"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_DECONTAMINATION.get())
                .requires(PsitweaksItems.PROGRAM_BLANK.get(), 1)
                .requires(mekanism("ingot_lead"), 16)
                .requires(mekanism("dust_fluorite"), 16)
                .requires(mekanism("hdpe_sheet"), 8)
                .requires(PsitweaksItems.FLASHMETAL.get(), 8)
                .energyPerTick(4_000L)
                .time(36_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_decontamination"));

        ProgramResearchRecipeBuilder.research(PsitweaksItems.PROGRAM_CONTAMINATION_ZONE.get())
                .requires(PsitweaksItems.PROGRAM_ZONE_MAGIC.get(), 1)
                .requires(mekanism("ingot_uranium"), 32)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get(), 16)
                .requires(mekanism("fluorite_gem"), 32)
                .energyPerTick(2_000L)
                .time(12_000)
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_research/program_contamination_zone"));
    }

    private static Item mekanism(String path) {
        return Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", path)),
                "Missing item: mekanism:" + path);
    }
}
