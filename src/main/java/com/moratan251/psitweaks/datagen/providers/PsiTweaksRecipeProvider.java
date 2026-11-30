package com.moratan251.psitweaks.datagen.providers;

import net.minecraft.world.level.ItemLike;
import java.util.Map;
import java.util.EnumMap;
import com.moratan251.psitweaks.common.caster.AutonomousCasterUpgrade;
import com.google.gson.JsonObject;
import com.moratan251.psitweaks.common.blocks.PsitweaksBlocks;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import com.moratan251.psitweaks.common.items.PsitweaksMekanismItems;
import com.moratan251.psitweaks.common.registries.PsitweaksMekanismBlocks;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tags.MekanismTags;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vazkii.psi.common.block.base.ModBlocks;
import vazkii.psi.common.item.base.ModItems;

import java.util.function.Consumer;

public class PsiTweaksRecipeProvider extends RecipeProvider {
    public PsiTweaksRecipeProvider(PackOutput output) {
        super(output);
    }

    private static final TagKey<Item> FORGE_INGOTS_LEAD =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/lead"));
    private static final TagKey<Item> FORGE_INGOTS_COPPER =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/copper"));
    private static final TagKey<Item> FORGE_INGOTS_IRON =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/iron"));
    private static final TagKey<Item> FORGE_INGOTS_TIN =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/tin"));
    private static final TagKey<Item> FORGE_INGOTS_OSMIUM =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/osmium"));
    private static final TagKey<Item> FORGE_INGOTS_GOLD =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/gold"));
    private static final TagKey<Item> FORGE_INGOTS_URANIUM =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "ingots/uranium"));
    private static final TagKey<Item> FORGE_GEMS_DIAMOND =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "gems/diamond"));

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> output) {
        Consumer<FinishedRecipe> consumer = recipe -> {
            JsonObject serialized = recipe.serializeRecipe();
            JsonObject advancement = recipe.serializeAdvancement();
            String serializedText = serialized + (advancement == null ? "" : advancement.toString());
            String recipePath = recipe.getId().getPath();
            String requiredMod = recipePath.startsWith("mystical_agradditions/")
                    ? "mysticalagradditions"
                    : recipePath.startsWith("mystical_agriculture/")
                    ? "mysticalagriculture"
                    : recipePath.equals("program_researcher") || recipePath.startsWith("autonomous_caster_upgrade_")
                    ? "mekanism"
                    : serializedText.contains("\"mekanismgenerators:")
                    ? "mekanismgenerators"
                    : serializedText.contains("\"mekanism:") ? "mekanism" : null;
            if (requiredMod == null) {
                output.accept(recipe);
                return;
            }
            ConditionalRecipe.Builder conditionalRecipe = ConditionalRecipe.builder()
                    .addCondition(new ModLoadedCondition(requiredMod))
                    .addRecipe(recipe);
            if (recipe.getAdvancementId() != null) {
                conditionalRecipe.generateAdvancement(recipe.getAdvancementId());
            }
            conditionalRecipe.build(output, recipe.getId());
        };
        // PsiGem を取得
        Item psiGem = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "psigem"));
        Item psimetal = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "psimetal"));
        Item ebonyPsimetal = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "ebony_psimetal"));
        Item ivoryPsimetal = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "ivory_psimetal"));
        Item spellBullet = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "spell_bullet"));
        Item cadAssembler = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psi", "cad_assembler"));
        Item teleportationCore = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", "teleportation_core"));
        Item osmiumIngot = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_osmium"));
        Item tinIngot = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_tin"));
        Item leadIngot = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_lead"));
        Item uraniumIngot = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("mekanism", "ingot_uranium"));
        Item interferenceRangeExtender = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("psitweaks", "interference_range_extender"));



// ヘルメット
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.MOVAL_SUIT_HELMET.get())
                .define('H', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('E', ebonyPsimetal)
                .pattern("EHE")
                .pattern("E E")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "moval_suit_helmet"));

// チェスト
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.MOVAL_SUIT_CHESTPLATE.get())
                .define('H', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('E', ebonyPsimetal)
                .pattern("E E")
                .pattern("EHE")
                .pattern("EEE")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "moval_suit_chestplate"));

// レギンス
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.MOVAL_SUIT_LEGGINGS.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('E', ebonyPsimetal)
                .pattern("EAE")
                .pattern("E E")
                .pattern("E E")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "moval_suit_leggings"));


        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.MOVAL_SUIT_LEGGINGS_IVORY.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('I', ivoryPsimetal)
                .pattern("IAI")
                .pattern("I I")
                .pattern("I I")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "moval_suit_leggings_ivory"));

// ブーツ
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.MOVAL_SUIT_BOOTS.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('E', ebonyPsimetal)
                .pattern("E E")
                .pattern("EAE")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "moval_suit_boots"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('U', MekanismItems.ELITE_CONTROL_CIRCUIT)
                .define('A', PsitweaksItems.ALLOY_PSION.get())
                .pattern("AUA")
                .unlockedBy("has_alloy_psion", has(PsitweaksItems.ALLOY_PSION.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psionic_control_circuit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, PsitweaksMekanismBlocks.TRANSCENDENT_CABLE.getBlock(), 4)
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('N', PsitweaksItems.PELLET_NEPTUNIUM.get())
                .define('P', MekanismBlocks.ULTIMATE_UNIVERSAL_CABLE)
                .pattern("APA")
                .pattern("PNP")
                .pattern("APA")
                .unlockedBy("has_pellet_neptunium", has(PsitweaksItems.PELLET_NEPTUNIUM.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_universal_cable"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismBlocks.TRANSCENDENT_ENERGY_CUBE.getBlock())
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('E', MekanismItems.ENERGY_TABLET)
                .define('N', PsitweaksItems.PELLET_NEPTUNIUM.get())
                .define('C', MekanismBlocks.ULTIMATE_ENERGY_CUBE)
                .pattern("AEA")
                .pattern("NCN")
                .pattern("AEA")
                .unlockedBy("has_ultimate_energy_cube", has(MekanismBlocks.ULTIMATE_ENERGY_CUBE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_energy_cube"));
/*
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.FLIGHT_CHIP.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('A', PsitweaksItems.ALLOY_PSION.get())
                .define('L', loopCastBullet)
                .pattern("ALA")
                .pattern("LCL")
                .pattern("ALA")
                .unlockedBy("has_alloy_psion", has(PsitweaksItems.ALLOY_PSION.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flight_chip"));

 */

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.CAD_ASSEMBLY_ALLOY_PSION.get())
                .define('A', PsitweaksItems.ALLOY_PSION.get())
                .pattern("AAA")
                .pattern("  A")
                .unlockedBy("has_alloy_psion", has(PsitweaksItems.ALLOY_PSION.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_alloy_psion"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.PSIMETAL_BOW.get())
                .define('M', psimetal)
                .define('G', psiGem)
                .define('S', Items.STRING)
                .pattern(" MS")
                .pattern("G S")
                .pattern(" MS")
                .unlockedBy("has_alloy_psion", has(PsitweaksItems.ALLOY_PSION.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psimetal_bow"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.GRAVSTRINGER.get())
                .define('A', PsitweaksItems.GRAVITIZED_PLATE.get())
                .define('B', PsitweaksItems.SUPERSTRING.get())
                .define('C', PsitweaksItems.UNFATHOMABLE_COMPONENT.get())
                .pattern(" AB")
                .pattern("C B")
                .pattern(" AB")
                .unlockedBy("has_unfathomable_component", has(PsitweaksItems.UNFATHOMABLE_COMPONENT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "gravstringer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.CAD_CORE_ABSORPTIVE.get())
                .define('A', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('B', PsitweaksItems.FLASHMETAL.get())
                .define('C', ModItems.cadCoreRadiative)
                .pattern(" A ")
                .pattern("BCB")
                .pattern(" A ")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_core_absorptive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.CAD_CORE_ULTRACLOCKED.get())
                .define('A', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('B', PsitweaksItems.FLASHMETAL.get())
                .define('C', ModItems.cadCoreHyperClocked)
                .pattern(" A ")
                .pattern("BCB")
                .pattern(" A ")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_core_ultraclocked"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.CAD_BATTERY_REACTIVE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('C', ModItems.cadBatteryUltradense)
                .define('D', PsitweaksItems.NANO_REACTOR.get())
                .pattern("ABA")
                .pattern("DCD")
                .pattern("ABA")
                .unlockedBy("has_cad_battery_ultradense", has(ModItems.cadBatteryUltradense))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_battery_reactive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.CAD_BATTERY_QUANTUM.get())
                .define('A', PsitweaksItems.QUANTIZED_PLATE.get())
                .define('B', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('C', ModItems.cadBatteryUltradense)
                .define('D', PsitweaksItems.STRING_A.get())
                .pattern("ABA")
                .pattern("DCD")
                .pattern("ABA")
                .unlockedBy("has_cad_battery_ultradense", has(ModItems.cadBatteryUltradense))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_battery_quantum"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.FLASH_RING.get())
                .define('A', ebonyPsimetal)
                .define('B', psiGem)
                .define('C', Items.GLOWSTONE_DUST)
                .pattern(" A ")
                .pattern("ABA")
                .pattern(" C ")
                .unlockedBy("has_psigem", has(psiGem))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flash_ring"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AUTO_CASTER_SECOND.get())
                .define('I', ivoryPsimetal)
                .define('F', PsitweaksItems.CHAOTIC_FACTOR.get())
                .define('C', Items.CLOCK)
                .pattern("ICI")
                .pattern("IFI")
                .pattern("III")
                .unlockedBy("has_chaotic_factor", has(PsitweaksItems.CHAOTIC_FACTOR.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "auto_caster_second"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AUTO_CASTER_TICK.get())
                .define('E', ebonyPsimetal)
                .define('F', PsitweaksItems.CHAOTIC_FACTOR.get())
                .define('C', Items.CLOCK)
                .pattern("ECE")
                .pattern("EFE")
                .pattern("EEE")
                .unlockedBy("has_chaotic_factor", has(PsitweaksItems.CHAOTIC_FACTOR.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "auto_caster_tick"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AUTO_CASTER_CUSTOM_TICK.get())
                .define('E', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('F', PsitweaksItems.CHAOTIC_FACTOR.get())
                .define('C', Items.CLOCK)
                .pattern("ECE")
                .pattern("EFE")
                .pattern("EEE")
                .unlockedBy("has_chaotic_factor", has(PsitweaksItems.CHAOTIC_FACTOR.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "auto_caster_custom_tick"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.INLINE_CASTER.get())
                .define('P', psimetal)
                .define('G', psiGem)
                .define('B', ModItems.cadAssemblyPsimetal)
                .pattern(" G ")
                .pattern("PBP")
                .pattern(" P ")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "inline_caster"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SECONDARY_CASTER.get())
                .define('F', PsitweaksItems.FLASHMETAL.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('B', ModItems.cadAssemblyPsimetal)
                .define('T', ModItems.cadSocketSignaling)
                .pattern(" F ")
                .pattern("CBC")
                .pattern(" T ")
                .unlockedBy("has_psionic_control_circuit", has(PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "secondary_caster"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.PARALLEL_CASTER.get())
                .define('F', PsitweaksItems.FLASHMETAL.get())
                .define('H', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('B', ModItems.cadAssemblyPsimetal)
                .define('T', ModItems.cadSocketTransmissive)
                .pattern("FHF")
                .pattern("CBC")
                .pattern("FTF")
                .unlockedBy("has_echo_control_circuit", has(PsitweaksItems.ECHO_CONTROL_CIRCUIT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "parallel_caster"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_CHAOTIC_PSIMETAL.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("AAA")
                .pattern(" BA")
                .unlockedBy("has_chaotic_factor", has(PsitweaksItems.CHAOTIC_FACTOR.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_chaotic_psimetal"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.UNREFINED_FLASHMETAL.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', MekanismItems.REFINED_GLOWSTONE_INGOT)
                .pattern("BBB")
                .pattern("AAA")
                .pattern("BBB")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "unrefined_flashmetal"));
/*
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismItems.TELEPORTATION_CORE)
                .define('A', Items.GOLD_INGOT)
                .define('B', Items.ENDER_PEARL)
                .define('C', Items.DIAMOND)
                .define('D', MekanismItems.ATOMIC_ALLOY)
                .pattern("BDB")
                .pattern("ACA")
                .pattern("BDB")
                .unlockedBy("ender_pearl", has(Items.ENDER_PEARL))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "unrefined_flashmetal"));

 */

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, interferenceRangeExtender)
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('C', teleportationCore)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psionic_control_circuit", has(PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "interference_range_extender"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.THIRD_EYE_DEVICE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.PELLET_AMERICIUM.get())
                .define('C', MekanismItems.ANTIMATTER_PELLET)
                .define('D', interferenceRangeExtender)
                .pattern("ABA")
                .pattern("CDC")
                .pattern("ABA")
                .unlockedBy("has_interference_range_extender", has(interferenceRangeExtender))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "third_eye_device"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PsitweaksItems.SORCERY_BOOSTER.get())
                .define('B', PsitweaksItems.MAGICIANS_HEAD.get())
                .define('C', PsitweaksItems.FLASHMETAL.get())
                .define('D', PsitweaksItems.HEAVY_PSIMETAL.get())
                .pattern("CDC")
                .pattern("BBB")
                .pattern("CCC")
                .unlockedBy("has_magicians_head", has(PsitweaksItems.MAGICIANS_HEAD.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sorcery_booster"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET.get())
                .define('A', psimetal)
                .define('B', spellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP.get())
                .define('A', psimetal)
                .define('B', ModItems.loopSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_loop"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_MINE.get())
                .define('A', psimetal)
                .define('B', ModItems.mineSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_mine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_CHARGE.get())
                .define('A', psimetal)
                .define('B', ModItems.chargeSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_charge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_GRENADE.get())
                .define('A', psimetal)
                .define('B', ModItems.grenadeSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_grenade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_PROJECTILE.get())
                .define('A', psimetal)
                .define('B', ModItems.projectileSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_projectile"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.ADVANCED_SPELL_BULLET_CIRCLE.get())
                .define('A', psimetal)
                .define('B', ModItems.circleSpellBullet)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "advanced_spell_bullet_circle"));


        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_LOOP.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_LOOP.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_loop"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_MINE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_MINE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_mine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_CHARGE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_CHARGE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_charge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_GRENADE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_GRENADE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_grenade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_PROJECTILE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_PROJECTILE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_projectile"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.RESONANT_SPELL_BULLET_CIRCLE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.ADVANCED_SPELL_BULLET_CIRCLE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "resonant_spell_bullet_circle"));


        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_LOOP.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_loop"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_MINE.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_MINE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_mine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_CHARGE.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_CHARGE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_charge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_GRENADE.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_GRENADE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_grenade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_PROJECTILE.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_PROJECTILE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_projectile"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.SUBLIMATED_SPELL_BULLET_CIRCLE.get())
                .define('A', PsitweaksItems.FLASHMETAL.get())
                .define('B', PsitweaksItems.RESONANT_SPELL_BULLET_CIRCLE.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "sublimated_spell_bullet_circle"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_LOOP.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_LOOP.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_loop"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_MINE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_MINE.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_mine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_CHARGE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_CHARGE.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_charge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_GRENADE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_GRENADE.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_grenade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_PROJECTILE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_PROJECTILE.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_projectile"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.AWAKENED_SPELL_BULLET_CIRCLE.get())
                .define('A', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('B', PsitweaksItems.SUBLIMATED_SPELL_BULLET_CIRCLE.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "awakened_spell_bullet_circle"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_LOOP.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_LOOP.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_loop"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_MINE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_MINE.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_mine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CHARGE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_CHARGE.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_charge"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_GRENADE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_GRENADE.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_grenade"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_PROJECTILE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_PROJECTILE.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_projectile"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CIRCLE.get())
                .define('A', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('B', PsitweaksItems.AWAKENED_SPELL_BULLET_CIRCLE.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "transcendent_spell_bullet_circle"));




        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_FLASHMETAL.get())
                .define('F', PsitweaksItems.FLASHMETAL.get())
                .define('H', MekanismItems.HDPE_SHEET)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("HHH")
                .pattern("FFF")
                .pattern(" CF")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_flashmetal"));


        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksBlocks.CAD_DISASSEMBLER.get())
                .define('P', ModItems.psimetal)
                .define('A', Items.ANVIL)
                .pattern("PPP")
                .pattern("PAP")
                .pattern("PPP")
                .unlockedBy("has_psimetal", has(ModItems.psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_disassembler"));

        // 領域給電機: FE をためるブロックなので、エネルギータブレットを材料に入れる（Mekanism がなければ代わりのレシピ）。
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksBlocks.ZONE_FEEDER.get())
                .define('L', Items.LIGHTNING_ROD)
                .define('P', ModItems.psimetal)
                .define('G', ModItems.psigem)
                .define('C', Items.COPPER_BLOCK)
                .define('R', MekanismItems.ENERGY_TABLET)
                .pattern(" L ")
                .pattern("PGP")
                .pattern("CRC")
                .unlockedBy("has_lightning_rod", has(Items.LIGHTNING_ROD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "zone_feeder"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.ZONE_RECEIVER.get())
                .define('L', Items.LIGHTNING_ROD)
                .define('C', Items.COPPER_INGOT)
                .define('P', ModItems.psimetal)
                .define('R', Items.REDSTONE)
                .pattern(" L ")
                .pattern("CPC")
                .pattern(" R ")
                .unlockedBy("has_lightning_rod", has(Items.LIGHTNING_ROD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "zone_receiver"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismBlocks.PROGRAM_RESEARCHER.getBlock())
                .define('P', ModItems.psimetal)
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('G', ModItems.psigem)
                .pattern("PCP")
                .pattern("CGC")
                .pattern("PCP")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_researcher"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismBlocks.MATERIAL_MUTATOR.getBlock())
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('B', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('C', PsitweaksItems.ANTINITE_INGOT.get())
                .define('D', PsitweaksBlocks.SPELLMACHINERY_CASING.get())
                .define('P', PsitweaksItems.PROGRAM_MATERIAL_MUTATION.get())
                .pattern("APA")
                .pattern("CDC")
                .pattern("ABA")
                .unlockedBy("has_chemical_injection_chamber", has(MekanismBlocks.CHEMICAL_INJECTION_CHAMBER))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "material_mutator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismBlocks.PSIONIC_GENERATOR.getBlock())
                .define('A', ModItems.psimetal)
                .define('B', Items.ENDER_PEARL)
                .define('C', MekanismItems.BASIC_CONTROL_CIRCUIT.get())
                .define('T', MekanismItems.ENERGY_TABLET)
                .pattern(" B ")
                .pattern("ACA")
                .pattern("ATA")
                .unlockedBy("has_energy_tablet", has(MekanismItems.ENERGY_TABLET))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psionic_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismBlocks.AUTONOMOUS_CASTER.getBlock())
                .define('A', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('B', PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get())
                .define('C', PsitweaksItems.NANO_REACTOR.get())
                .define('D', PsitweaksBlocks.SPELLMACHINERY_CASING.get())
                .define('E', MekanismItems.ROBIT)
                .pattern("ABA")
                .pattern("CDC")
                .pattern("AEA")
                .unlockedBy("has_hypostasis_control_circuit", has(PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "autonomous_caster"));
        addAutonomousCasterUpgradeRecipes(consumer);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PROGRAM_BLANK.get())
                .define('P', Items.PAPER)
                .define('M', psimetal)
                .define('D', ModItems.psidust)
                .pattern("D")
                .pattern("P")
                .pattern("M")
                .unlockedBy("has_psimetal", has(psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "program_blank"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('C', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .define('S', PsitweaksItems.ECHO_SHEET.get())
                .define('A', PsitweaksItems.ALLOY_PSIONIC_ECHO.get())
                .pattern("SSS")
                .pattern("ACA")
                .pattern("SSS")
                .unlockedBy("has_alloy_psionic_echo", has(PsitweaksItems.ALLOY_PSIONIC_ECHO.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "echo_control_circuit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('J', PsitweaksItems.ECHO_SHEET.get())
                .pattern("JJJ")
                .pattern("ACA")
                .pattern("JJJ")
                .unlockedBy("has_alloy_hypostasis", has(PsitweaksItems.ALLOY_HYPOSTASIS.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "hypostasis_control_circuit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PHILOSOPHERS_STONE.get())
                .define('A', PsitweaksItems.ANTINITE_INGOT.get())
                .define('E', PsitweaksItems.ALLOY_PSIONIC_ECHO.get())
                .define('N', Items.NETHER_STAR)
                .pattern("AEA")
                .pattern("ENE")
                .pattern("AEA")
                .unlockedBy("has_nether_star", has(Items.NETHER_STAR))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.MAGATAMA.get())
                .define('J', PsitweaksItems.JADE.get())
                .define('H', PsitweaksItems.HYPOSTASIS_GEM.get())
                .pattern("JJJ")
                .pattern("JHJ")
                .pattern("JJJ")
                .unlockedBy("has_jade", has(PsitweaksItems.JADE.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "magatama"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.HARDENED_CAPSULE.get())
                .define('A', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', Items.SHULKER_SHELL)
                .pattern("ABA")
                .pattern("B B")
                .pattern("ABA")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "hardened_capsule"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.FLASH_COIL.get())
                .define('A', PsitweaksItems.FLASHMETAL_NUGGET.get())
                .define('B', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .pattern("AAA")
                .pattern("ABA")
                .pattern("AAA")
                .unlockedBy("has_flashmetal_nugget", has(PsitweaksItems.FLASHMETAL_NUGGET.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flash_coil"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.FLASH_CHIP.get())
                .define('A', PsitweaksItems.FLASH_COIL.get())
                .define('B', PsitweaksItems.PSIONIC_CONTROL_CIRCUIT.get())
                .pattern("AAA")
                .pattern("BBB")
                .pattern("AAA")
                .unlockedBy("has_flash_coil", has(PsitweaksItems.FLASH_COIL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flash_chip"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.NANO_REACTOR.get())
                .define('A', PsitweaksItems.FLASH_CHIP.get())
                .define('B', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('C', PsitweaksItems.HEAVY_PSIMETAL.get())
                .define('D', PsitweaksItems.HARDENED_CAPSULE.get())
                .pattern("ABA")
                .pattern("CDC")
                .pattern("ABA")
                .unlockedBy("has_flash_chip", has(PsitweaksItems.FLASH_CHIP.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "nano_reactor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.UNFATHOMABLE_COMPONENT.get())
                .define('A', PsitweaksItems.GRAVITIZED_PLATE.get())
                .define('B', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('C', PsitweaksItems.NANO_REACTOR.get())
                .define('D', MekanismItems.ANTIMATTER_PELLET)
                .pattern("ABA")
                .pattern("CDC")
                .pattern("ABA")
                .unlockedBy("has_gravitized_plate", has(PsitweaksItems.GRAVITIZED_PLATE.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "unfathomable_component"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.SUPERSTRING.get())
                .define('A', PsitweaksItems.WAVE_FRAGMENT.get())
                .define('B', PsitweaksItems.STRING_A.get())
                .pattern("AAA")
                .pattern("BBB")
                .pattern("AAA")
                .unlockedBy("has_wave_fragment", has(PsitweaksItems.WAVE_FRAGMENT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "superstring"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.TUNNELER.get(), 3)
                .define('A', PsitweaksItems.QUANTIZE_ARROWHEAD.get())
                .define('B', MekanismItems.HDPE_STICK)
                .define('C', Items.FEATHER)
                .pattern("A")
                .pattern("B")
                .pattern("C")
                .unlockedBy("has_quantize_arrowhead", has(PsitweaksItems.QUANTIZE_ARROWHEAD.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "tunneler"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.INCOMPLETE_HEAVY_PSIMETAL_ASSEMBLY.get())
                .define('I', PsitweaksItems.HEAVY_PSIMETAL.get())
                .pattern("III")
                .pattern("  I")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "incomplete_heavy_psimetal_assembly"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get())
                .define('I', PsitweaksItems.INCOMPLETE_HEAVY_PSIMETAL_ASSEMBLY.get())
                .define('S', PsitweaksItems.ECHO_SHEET.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('N', Items.NETHER_STAR)
                .pattern("SNS")
                .pattern("CIC")
                .pattern("SCS")
                .unlockedBy("has_echo_sheet", has(PsitweaksItems.ECHO_SHEET.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_heavy_psimetal_alpha"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get())
                .define('I', PsitweaksItems.INCOMPLETE_HEAVY_PSIMETAL_ASSEMBLY.get())
                .define('S', PsitweaksItems.ECHO_SHEET.get())
                .define('C', PsitweaksItems.ECHO_CONTROL_CIRCUIT.get())
                .define('P', MekanismItems.PLUTONIUM_PELLET)
                .pattern("SCS")
                .pattern("PIP")
                .pattern("SCS")
                .unlockedBy("has_echo_sheet", has(PsitweaksItems.ECHO_SHEET.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_heavy_psimetal_beta"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get())
                .define('H', PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get())
                .define('P', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('A', PsitweaksItems.PELLET_AMERICIUM.get())
                .pattern("PCP")
                .pattern("AHA")
                .pattern("PCP")
                .unlockedBy("has_heavy_psimetal_assembly_alpha", has(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_psycheonic_metal_from_alpha"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.CAD_ASSEMBLY_PSYCHEONIC_METAL.get())
                .define('H', PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get())
                .define('P', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('C', PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get())
                .define('A', PsitweaksItems.PELLET_AMERICIUM.get())
                .pattern("PCP")
                .pattern("AHA")
                .pattern("PCP")
                .unlockedBy("has_heavy_psimetal_assembly_beta", has(PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "cad_assembly_psycheonic_metal_from_beta"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.FLASH_CHARM.get())
                .define('F', PsitweaksItems.FLASHMETAL.get())
                .define('N', Items.NETHER_WART)
                .pattern(" F ")
                .pattern("FNF")
                .pattern(" F ")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flash_charm"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PsitweaksItems.FILTER_CARD.get())
                .define('A', ModItems.psidust)
                .define('B', ModItems.psimetal)
                .define('C', Items.PAPER)
                .pattern(" A ")
                .pattern("BCB")
                .pattern(" B ")
                .unlockedBy("has_psimetal", has(ModItems.psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "filter_card"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, PsitweaksItems.BLADE_POUCH.get())
                .define('A', Items.LEATHER)
                .define('B', Items.STRING)
                .define('C', ModItems.psimetal)
                .pattern("ABA")
                .pattern("C C")
                .pattern("ACA")
                .unlockedBy("has_psimetal", has(ModItems.psimetal))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "blade_pouch"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PORTABLE_SPELL_PROGRAMMER.get())
                .define('C', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('G', ModItems.psigem)
                .define('E', Items.ENDER_PEARL)
                .define('A', ModBlocks.programmer)
                .pattern("CGC")
                .pattern("EAE")
                .pattern("CGC")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "portable_spell_programmer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PORTABLE_CAD_ASSEMBLER.get())
                .define('C', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('G', ModItems.psigem)
                .define('E', Items.ENDER_PEARL)
                .define('A', ModBlocks.cadAssembler)
                .pattern("CGC")
                .pattern("EAE")
                .pattern("CGC")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "portable_cad_assembler"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, PsitweaksItems.SPELL_MAGAZINE.get())
                .define('P', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .define('B', PsitweaksItems.FLASHMETAL.get())
                .define('H', ModItems.cadSocketHuge)
                .pattern("PBH")
                .unlockedBy("has_huge_cad_socket", has(ModItems.cadSocketHuge))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "spell_magazine"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismBlocks.QIO_DRIVE_ARRAY)
                .define('P', MekanismTags.Items.PERSONAL_STORAGE)
                .define('G', Tags.Items.GLASS_PANES)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .pattern("TGT")
                .pattern("CPC")
                .pattern("TET")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "qio_drive_array"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismBlocks.QIO_DASHBOARD)
                .define('L', FORGE_INGOTS_LEAD)
                .define('G', Tags.Items.GLASS_PANES)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .pattern("LEL")
                .pattern("EGE")
                .pattern("LTL")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "qio_dashboard"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismBlocks.QIO_EXPORTER)
                .define('L', FORGE_INGOTS_LEAD)
                .define('P', Items.PISTON)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .define('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
                .pattern("LTL")
                .pattern("ECE")
                .pattern(" P ")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "qio_exporter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismBlocks.QIO_IMPORTER)
                .define('L', FORGE_INGOTS_LEAD)
                .define('P', Items.STICKY_PISTON)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .define('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
                .pattern("LTL")
                .pattern("ECE")
                .pattern(" P ")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "qio_importer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismBlocks.QIO_REDSTONE_ADAPTER)
                .define('A', Items.REDSTONE_TORCH)
                .define('R', Items.REDSTONE)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .define('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
                .pattern("EAE")
                .pattern("CRC")
                .pattern("ETE")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "qio_redstone_adapter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismItems.BASE_QIO_DRIVE)
                .define('L', FORGE_INGOTS_LEAD)
                .define('E', Tags.Items.ENDER_PEARLS)
                .define('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
                .pattern("LCL")
                .pattern("CEC")
                .pattern("LCL")
                .unlockedBy("has_lead_ingot", has(FORGE_INGOTS_LEAD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "base_qio_drive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismItems.HYPER_DENSE_QIO_DRIVE)
                .define('D', MekanismItems.BASE_QIO_DRIVE)
                .define('T', MekanismItems.TELEPORTATION_CORE)
                .define('P', MekanismItems.PLUTONIUM_PELLET)
                .pattern("PDP")
                .pattern("DTD")
                .pattern("PDP")
                .unlockedBy("has_teleportation_core", has(MekanismItems.TELEPORTATION_CORE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "hyper_dense_qio_drive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismItems.TIME_DILATING_QIO_DRIVE)
                .define('D', MekanismItems.HYPER_DENSE_QIO_DRIVE)
                .define('T', MekanismItems.POLONIUM_PELLET)
                .define('P', MekanismItems.PLUTONIUM_PELLET)
                .pattern("PDP")
                .pattern("DTD")
                .pattern("PDP")
                .unlockedBy("has_polonium_pellet", has(MekanismItems.POLONIUM_PELLET))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "time_dilating_qio_drive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MekanismItems.SUPERMASSIVE_QIO_DRIVE)
                .define('D', MekanismItems.TIME_DILATING_QIO_DRIVE)
                .define('A', MekanismItems.ANTIMATTER_PELLET)
                .define('P', MekanismItems.POLONIUM_PELLET)
                .pattern("PDP")
                .pattern("DAD")
                .pattern("PDP")
                .unlockedBy("has_polonium_pellet", has(MekanismItems.POLONIUM_PELLET))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "supermassive_qio_drive"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.ANTINITE_BLOCK.get())
                .define('I', PsitweaksItems.ANTINITE_INGOT.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .unlockedBy("has_antinite_ingot", has(PsitweaksItems.ANTINITE_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "antinite_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.CHAOTIC_PSIMETAL_BLOCK.get())
                .define('I', PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .unlockedBy("has_chaotic_psimetal", has(PsitweaksItems.CHAOTIC_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "chaotic_psimetal_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.FLASHMETAL_BLOCK.get())
                .define('I', PsitweaksItems.FLASHMETAL.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flashmetal_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.HEAVY_PSIMETAL_BLOCK.get())
                .define('I', PsitweaksItems.HEAVY_PSIMETAL.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .unlockedBy("has_heavy_psimetal", has(PsitweaksItems.HEAVY_PSIMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "heavy_psimetal_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.PLUTONIUM_BLOCK.get())
                .define('P', MekanismItems.PLUTONIUM_PELLET)
                .pattern("PPP")
                .pattern("PPP")
                .pattern("PPP")
                .unlockedBy("has_plutonium_pellet", has(MekanismItems.PLUTONIUM_PELLET))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "plutonium_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.POLONIUM_BLOCK.get())
                .define('P', MekanismItems.POLONIUM_PELLET)
                .pattern("PPP")
                .pattern("PPP")
                .pattern("PPP")
                .unlockedBy("has_polonium_pellet", has(MekanismItems.POLONIUM_PELLET))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "polonium_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.RAW_ANTINITE_BLOCK.get())
                .define('R', PsitweaksItems.RAW_ANTINITE.get())
                .pattern("RRR")
                .pattern("RRR")
                .pattern("RRR")
                .unlockedBy("has_raw_antinite", has(PsitweaksItems.RAW_ANTINITE.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "raw_antinite_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.SPELLMACHINERY_CASING.get())
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('H', PsitweaksItems.MAGATAMA.get())
                .define('P', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .pattern("AHA")
                .pattern("HPH")
                .pattern("AHA")
                .unlockedBy("has_hypostasis_control_circuit", has(PsitweaksItems.HYPOSTASIS_CONTROL_CIRCUIT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "spellmachinery_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.PSYCHEONIC_METAL_BLOCK.get())
                .define('I', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psycheonic_metal_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, PsitweaksBlocks.HYPOSTASIS_GEM_BLOCK.get())
                .define('G', PsitweaksItems.HYPOSTASIS_GEM.get())
                .pattern("GGG")
                .pattern("GGG")
                .pattern("GGG")
                .unlockedBy("has_hypostasis_gem", has(PsitweaksItems.HYPOSTASIS_GEM.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "hypostasis_gem_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('N', PsitweaksItems.PSYCHEONIC_METAL_NUGGET.get())
                .pattern("NNN")
                .pattern("NNN")
                .pattern("NNN")
                .unlockedBy("has_psycheonic_metal_nugget", has(PsitweaksItems.PSYCHEONIC_METAL_NUGGET.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psycheonic_metal_ingot"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.ANTINITE_INGOT.get(), 9)
                .requires(PsitweaksBlocks.ANTINITE_BLOCK.get())
                .unlockedBy("has_antinite_block", has(PsitweaksBlocks.ANTINITE_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "antinite_ingot_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.CHAOTIC_PSIMETAL.get(), 9)
                .requires(PsitweaksBlocks.CHAOTIC_PSIMETAL_BLOCK.get())
                .unlockedBy("has_chaotic_psimetal_block", has(PsitweaksBlocks.CHAOTIC_PSIMETAL_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "chaotic_psimetal_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.FLASHMETAL.get(), 9)
                .requires(PsitweaksBlocks.FLASHMETAL_BLOCK.get())
                .unlockedBy("has_flashmetal_block", has(PsitweaksBlocks.FLASHMETAL_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "flashmetal_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.HEAVY_PSIMETAL.get(), 9)
                .requires(PsitweaksBlocks.HEAVY_PSIMETAL_BLOCK.get())
                .unlockedBy("has_heavy_psimetal_block", has(PsitweaksBlocks.HEAVY_PSIMETAL_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "heavy_psimetal_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MekanismItems.PLUTONIUM_PELLET, 9)
                .requires(PsitweaksBlocks.PLUTONIUM_BLOCK.get())
                .unlockedBy("has_plutonium_block", has(PsitweaksBlocks.PLUTONIUM_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "plutonium_pellet_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MekanismItems.POLONIUM_PELLET, 9)
                .requires(PsitweaksBlocks.POLONIUM_BLOCK.get())
                .unlockedBy("has_polonium_block", has(PsitweaksBlocks.POLONIUM_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "polonium_pellet_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.RAW_ANTINITE.get(), 9)
                .requires(PsitweaksBlocks.RAW_ANTINITE_BLOCK.get())
                .unlockedBy("has_raw_antinite_block", has(PsitweaksBlocks.RAW_ANTINITE_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "raw_antinite_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.PSYCHEONIC_METAL_NUGGET.get(), 9)
                .requires(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .unlockedBy("has_psycheonic_metal_ingot", has(PsitweaksItems.PSYCHEONIC_METAL_INGOT.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psycheonic_metal_nugget_from_ingot"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.PSYCHEONIC_METAL_INGOT.get(), 9)
                .requires(PsitweaksBlocks.PSYCHEONIC_METAL_BLOCK.get())
                .unlockedBy("has_psycheonic_metal_block", has(PsitweaksBlocks.PSYCHEONIC_METAL_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "psycheonic_metal_ingot_from_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.HYPOSTASIS_GEM.get(), 9)
                .requires(PsitweaksBlocks.HYPOSTASIS_GEM_BLOCK.get())
                .unlockedBy("has_hypostasis_gem_block", has(PsitweaksBlocks.HYPOSTASIS_GEM_BLOCK.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "hypostasis_gem_from_block"));

        addNuggetRecipes(consumer, "psimetal", PsitweaksItems.PSIMETAL_NUGGET.get(), psimetal);
        addNuggetRecipes(consumer, "ivory_psimetal", PsitweaksItems.IVORY_PSIMETAL_NUGGET.get(), ivoryPsimetal);
        addNuggetRecipes(consumer, "ebony_psimetal", PsitweaksItems.EBONY_PSIMETAL_NUGGET.get(), ebonyPsimetal);
        addNuggetRecipes(consumer, "chaotic_psimetal", PsitweaksItems.CHAOTIC_PSIMETAL_NUGGET.get(), PsitweaksItems.CHAOTIC_PSIMETAL.get());
        addNuggetRecipes(consumer, "flashmetal", PsitweaksItems.FLASHMETAL_NUGGET.get(), PsitweaksItems.FLASHMETAL.get());
        addNuggetRecipes(consumer, "heavy_psimetal", PsitweaksItems.HEAVY_PSIMETAL_NUGGET.get(), PsitweaksItems.HEAVY_PSIMETAL.get());
        addNuggetRecipes(consumer, "antinite", PsitweaksItems.ANTINITE_NUGGET.get(), PsitweaksItems.ANTINITE_INGOT.get());

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.IRON_INGOT, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_COPPER), 4)
                .unlockedBy("has_copper_ingot", has(FORGE_INGOTS_COPPER))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_copper_to_iron"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.COPPER_INGOT, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_IRON), 2)
                .unlockedBy("has_iron_ingot", has(FORGE_INGOTS_IRON))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_iron_to_copper"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, osmiumIngot, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_IRON), 4)
                .unlockedBy("has_iron_ingot", has(FORGE_INGOTS_IRON))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_iron_to_osmium"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.IRON_INGOT, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_OSMIUM), 2)
                .unlockedBy("has_osmium_ingot", has(FORGE_INGOTS_OSMIUM))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_osmium_to_iron"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GOLD_INGOT, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_OSMIUM), 4)
                .unlockedBy("has_osmium_ingot", has(FORGE_INGOTS_OSMIUM))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_osmium_to_gold"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, osmiumIngot, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_GOLD), 2)
                .unlockedBy("has_gold_ingot", has(FORGE_INGOTS_GOLD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_gold_to_osmium"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, uraniumIngot, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_GOLD), 4)
                .unlockedBy("has_gold_ingot", has(FORGE_INGOTS_GOLD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_gold_to_uranium"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.GOLD_INGOT, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_URANIUM), 2)
                .unlockedBy("has_uranium_ingot", has(FORGE_INGOTS_URANIUM))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_uranium_to_gold"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, tinIngot, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_IRON), 5)
                .unlockedBy("has_iron_ingot", has(FORGE_INGOTS_IRON))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_iron_to_tin"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.IRON_INGOT, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_TIN), 5)
                .unlockedBy("has_tin_ingot", has(FORGE_INGOTS_TIN))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_tin_to_iron"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, leadIngot, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_OSMIUM), 5)
                .unlockedBy("has_osmium_ingot", has(FORGE_INGOTS_OSMIUM))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_osmium_to_lead"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, osmiumIngot, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Ingredient.of(FORGE_INGOTS_LEAD), 5)
                .unlockedBy("has_lead_ingot", has(FORGE_INGOTS_LEAD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_lead_to_osmium"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DIAMOND, 1)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.COAL_BLOCK, 1)
                .requires(Items.COAL, 7)
                .unlockedBy("has_coal_block", has(Items.COAL_BLOCK))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_coal_to_diamond"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DIAMOND, 1)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(MekanismBlocks.CHARCOAL_BLOCK, 1)
                .requires(Items.CHARCOAL, 7)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_charcoal_to_diamond"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.COAL, 16)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.DIAMOND)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_diamond_to_coal"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DIAMOND, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.ENDER_PEARL, 4)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_ender_pearl_to_diamond"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ENDER_PEARL, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.DIAMOND, 2)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_diamond_to_ender_pearl"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ENDER_PEARL, 2)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.BLAZE_ROD, 4)
                .unlockedBy("has_blaze_rod", has(Items.BLAZE_ROD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_blaze_rod_to_ender_pearl"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BLAZE_ROD, 4)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.ENDER_PEARL, 2)
                .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_ender_pearl_to_blaze_rod"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.EMERALD, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.DIAMOND, 5)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_diamond_to_emerald"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.DIAMOND, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.EMERALD, 5)
                .unlockedBy("has_emerald", has(Items.EMERALD))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_emerald_to_diamond"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.QUARTZ, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.COAL, 5)
                .unlockedBy("has_coal", has(Items.COAL))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_coal_to_quartz"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.COAL, 5)
                .requires(PsitweaksItems.PHILOSOPHERS_STONE.get())
                .requires(Items.QUARTZ, 5)
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "philosophers_stone/philosophers_stone_quartz_to_coal"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, PsitweaksItems.CURIOS_CONTROLLER.get(), 1)
                .requires(ModItems.exosuitController)
                .requires(PsitweaksItems.CHAOTIC_PSIMETAL.get())
                .unlockedBy("has_exosuit_controller", has(ModItems.exosuitController))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "curios_controller"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PsitweaksItems.HEAVY_PSIMETAL.get(), 1)
                .requires(PsitweaksItems.HEAVY_PSIMETAL_SCRAP.get())
                .requires(PsitweaksItems.HEAVY_PSIMETAL_SCRAP.get())
                .requires(PsitweaksItems.HEAVY_PSIMETAL_SCRAP.get())
                .requires(PsitweaksItems.HEAVY_PSIMETAL_SCRAP.get())
                .requires(PsitweaksItems.FLASHMETAL.get())
                .requires(PsitweaksItems.FLASHMETAL.get())
                .requires(PsitweaksItems.FLASHMETAL.get())
                .requires(PsitweaksItems.FLASHMETAL.get())
                .unlockedBy("has_flashmetal", has(PsitweaksItems.FLASHMETAL.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "heavy_psimetal"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.AMETHYST_SHARD, 4)
                .requires(Items.AMETHYST_BLOCK)
                .unlockedBy("has_amethyst_block", has(Items.AMETHYST_BLOCK))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "amethyst_shard_from_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismItems.MODULE_PSYON_SUPPLYING.get())
                .define('A', PsitweaksItems.ALLOY_PSION.get())
                .define('E', PsitweaksItems.CHAOTIC_FACTOR.get())
                .define('M', MekanismItems.MODULE_BASE)
                .define('S', PsitweaksItems.ECHO_SHEET.get())
                .pattern("AEA")
                .pattern("AMA")
                .pattern("SSS")
                .unlockedBy("has_module_base", has(MekanismItems.MODULE_BASE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "module_psyon_supplying_unit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismItems.MODULE_PSYON_CAPACITY.get())
                .define('A', PsitweaksItems.ALLOY_PSION.get())
                .define('E', PsitweaksItems.ANTINITE_INGOT.get())
                .define('M', MekanismItems.MODULE_BASE)
                .define('S', PsitweaksItems.ECHO_SHEET.get())
                .pattern("AEA")
                .pattern("AMA")
                .pattern("SSS")
                .unlockedBy("has_module_base", has(MekanismItems.MODULE_BASE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "module_psyon_capacity_unit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksMekanismItems.MODULE_PHENOMENON_INTERFERENCE_ENHANCEMENT.get())
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('E', PsitweaksItems.MAGICIANS_HEAD.get())
                .define('M', MekanismItems.MODULE_BASE)
                .define('N', PsitweaksItems.PELLET_NEPTUNIUM.get())
                .pattern("AEA")
                .pattern("AMA")
                .pattern("NNN")
                .unlockedBy("has_module_base", has(MekanismItems.MODULE_BASE))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", "module_phenomenon_interference_enhancement_unit"));

        addMysticalAgricultureRecipes(consumer);
        addMysticalAgradditionsRecipes(consumer);
        PsiTweaksSmeltryRecipeProvider.addRecipes(consumer);
        ProgramResearchRecipeProvider.addRecipes(consumer);
    }

    /** 自律詠唱機のアップグレード。上下にガラス、左右に位格合金、中央に種類ごとの素材。 */
    private static void addAutonomousCasterUpgradeRecipes(Consumer<FinishedRecipe> consumer) {
        Map<AutonomousCasterUpgrade, ItemLike> materials = new EnumMap<>(AutonomousCasterUpgrade.class);
        materials.put(AutonomousCasterUpgrade.POTENCY, PsitweaksItems.HEAVY_PSIMETAL.get());
        materials.put(AutonomousCasterUpgrade.EFFICIENCY, PsitweaksItems.ANTINITE_INGOT.get());
        materials.put(AutonomousCasterUpgrade.COMPLEXITY, PsitweaksItems.CAD_CORE_ULTRACLOCKED.get());
        materials.put(AutonomousCasterUpgrade.PROJECTION, PsitweaksItems.CAD_CORE_ABSORPTIVE.get());
        materials.put(AutonomousCasterUpgrade.MEMORY, ModItems.cadSocketHuge);
        materials.put(AutonomousCasterUpgrade.PSI_CAPACITY, PsitweaksItems.CAD_BATTERY_QUANTUM.get());
        materials.put(AutonomousCasterUpgrade.CONVERSION_SPEED, PsitweaksItems.NANO_REACTOR.get());
        materials.put(AutonomousCasterUpgrade.CONVERSION_EFFICIENCY, PsitweaksItems.DIMENSIONAL_CRYSTAL.get());
        materials.put(AutonomousCasterUpgrade.INTERFERENCE, PsitweaksItems.SORCERY_BOOSTER.get());
        materials.put(AutonomousCasterUpgrade.RANGE, PsitweaksItems.INTERFERENCE_RANGE_EXTENDER.get());
        materials.forEach((upgrade, material) -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC,
                        PsitweaksMekanismItems.autonomousCasterUpgrade(upgrade).get())
                .define('G', Tags.Items.GLASS_COLORLESS)
                .define('A', PsitweaksItems.ALLOY_HYPOSTASIS.get())
                .define('M', material)
                .pattern(" G ")
                .pattern("AMA")
                .pattern(" G ")
                .unlockedBy("has_alloy_hypostasis", has(PsitweaksItems.ALLOY_HYPOSTASIS.get()))
                .save(consumer, ResourceLocation.fromNamespaceAndPath("psitweaks", upgrade.itemId())));
    }

    private static void addMysticalAgricultureRecipes(Consumer<FinishedRecipe> output) {
        addMysticalAgricultureEssenceRecipe(output, "psidust", false,
                externalItem("psi", "psidust"), 12);
        addMysticalAgricultureEssenceRecipe(output, "psimetal", false,
                externalItem("psi", "psimetal"), 4);
        addMysticalAgricultureEssenceRecipe(output, "ebony_psimetal", false,
                externalItem("psi", "ebony_psimetal"), 4);
        addMysticalAgricultureEssenceRecipe(output, "ivory_psimetal", false,
                externalItem("psi", "ivory_psimetal"), 4);
        addMysticalAgricultureEssenceRecipe(output, "psigem", true,
                externalItem("psi", "psigem"), 1);
        addMysticalAgricultureEssenceRecipe(output, "chaotic_psimetal", false,
                PsitweaksItems.CHAOTIC_PSIMETAL.get(), 2);
        addMysticalAgricultureEssenceRecipe(output, "flashmetal", false,
                PsitweaksItems.FLASHMETAL_NUGGET.get(), 12);
        addMysticalAgricultureEssenceRecipe(output, "heavy_psimetal", false,
                PsitweaksItems.HEAVY_PSIMETAL_NUGGET.get(), 6);
        addMysticalAgricultureEssenceRecipe(output, "antinite", false,
                PsitweaksItems.ANTINITE_INGOT.get(), 1);
    }

    private static void addMysticalAgradditionsRecipes(Consumer<FinishedRecipe> output) {
        Item psycheonicEssence = externalItem("mysticalagriculture", "psycheonic_metal_essence");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksItems.PSYCHEONIC_METAL_NUGGET.get(), 3)
                .define('E', psycheonicEssence)
                .pattern("EEE")
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_psycheonic_metal_essence", has(psycheonicEssence))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        "psitweaks", "mystical_agradditions/essence/psycheonic_metal"));

        Item insaniumEssence = externalItem("mysticalagradditions", "insanium_essence");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PsitweaksBlocks.PSYCHEONIC_METAL_CRUX.get())
                .define('A', insaniumEssence)
                .define('B', PsitweaksItems.PSYCHEONIC_METAL_INGOT.get())
                .define('C', Blocks.DIAMOND_BLOCK)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .unlockedBy("has_insanium_essence", has(insaniumEssence))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        "psitweaks", "mystical_agradditions/psycheonic_metal_crux"));
    }

    private static void addMysticalAgricultureEssenceRecipe(Consumer<FinishedRecipe> output,
                                                             String crop,
                                                             boolean filled,
                                                             Item result,
                                                             int count) {
        Item essence = externalItem("mysticalagriculture", crop + "_essence");
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result, count)
                .define('E', essence)
                .pattern("EEE")
                .pattern(filled ? "EEE" : "E E")
                .pattern("EEE")
                .unlockedBy("has_" + crop + "_essence", has(essence));
        builder.save(output, ResourceLocation.fromNamespaceAndPath(
                "psitweaks", "mystical_agriculture/essence/" + crop));
    }

    private static Item externalItem(String namespace, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath(namespace, path));
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("Missing required datagen item: " + namespace + ":" + path);
        }
        return item;
    }

    private static void addNuggetRecipes(Consumer<FinishedRecipe> output, String materialId, Item nugget, Item ingot) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ingot)
                .define('N', nugget)
                .pattern("NNN")
                .pattern("NNN")
                .pattern("NNN")
                .unlockedBy("has_" + materialId + "_nugget", has(nugget))
                .save(output, ResourceLocation.fromNamespaceAndPath("psitweaks", materialId + "_from_nuggets"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, nugget, 9)
                .requires(ingot)
                .unlockedBy("has_" + materialId + "_ingot", has(ingot))
                .save(output, ResourceLocation.fromNamespaceAndPath("psitweaks", materialId + "_nugget_from_ingot"));
    }

}
