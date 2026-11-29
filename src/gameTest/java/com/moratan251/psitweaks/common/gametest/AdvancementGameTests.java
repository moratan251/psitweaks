package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.compat.MekanismCompat;
import com.moratan251.psitweaks.common.handler.PsitweaksAdvancements;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.common.item.base.ModItems;

/** The 1.0.0 advancements load onto the Psitweaks tab with the parents from the design. */
@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AdvancementGameTests {
    private static final ResourceLocation ROOT = Psitweaks.location("main/root");
    /** Advancement id → parent id (another psitweaks:main/ advancement); the root has none. */
    private static final Map<String, String> PARENTS = Map.ofEntries(
            Map.entry("alloy_psion_pickup", "root"),
            Map.entry("alloy_psion_assembly_pickup", "alloy_psion_pickup"),
            Map.entry("psionic_control_circuit_pickup", "alloy_psion_pickup"),
            Map.entry("chaotic_psimetal_pickup", "root"),
            Map.entry("chaotic_psimetal_assembly_pickup", "chaotic_psimetal_pickup"),
            Map.entry("flashmetal_pickup", "chaotic_psimetal_pickup"),
            Map.entry("flashmetal_assembly_pickup", "flashmetal_pickup"),
            Map.entry("psionic_echo_pickup", "flashmetal_pickup"),
            Map.entry("alloy_psionic_echo_pickup", "psionic_echo_pickup"),
            Map.entry("echo_control_circuit_pickup", "alloy_psionic_echo_pickup"),
            Map.entry("heavy_psimetal_pickup", "psionic_echo_pickup"),
            Map.entry("heavy_psimetal_assembly_pickup", "heavy_psimetal_pickup"),
            Map.entry("antinite_pickup", "heavy_psimetal_pickup"),
            Map.entry("hypostasis_gem_pickup", "antinite_pickup"),
            Map.entry("alloy_hypostasis_pickup", "hypostasis_gem_pickup"),
            Map.entry("hypostasis_control_circuit_pickup", "alloy_hypostasis_pickup"),
            Map.entry("psycheonic_metal_pickup", "hypostasis_gem_pickup"),
            Map.entry("psycheonic_metal_assembly_pickup", "psycheonic_metal_pickup"),
            Map.entry("transcendent_spell_bullet_pickup", "psycheonic_metal_pickup"),
            Map.entry("dimensional_crystal_from_cast", "root"));
    /** Same as {@link #PARENTS}, for the advancements that load only with Mekanism. */
    private static final Map<String, String> MEKANISM_PARENTS = Map.of(
            "program_researcher_pickup", "psionic_control_circuit_pickup",
            "autonomous_caster_pickup", "hypostasis_control_circuit_pickup");
    /** Same as {@link #PARENTS}, for the advancements that load only with Mekanism Generators. */
    private static final Map<String, String> GENERATORS_PARENTS = Map.of(
            "phonon_maser_fusion_ignition", "program_researcher_pickup");

    @GameTest(template = "psi110_empty")
    public static void advancementsHangFromTheirParentsOnPsitweaksTab(GameTestHelper helper) {
        var advancements = helper.getLevel().getServer().getAdvancements();
        boolean mekanism = MekanismCompat.isMekanismLoaded();
        boolean generators = MekanismCompat.isGeneratorsLoaded();
        Map<String, String> parents = new HashMap<>(PARENTS);
        if (mekanism) {
            parents.putAll(MEKANISM_PARENTS);
        }
        if (generators) {
            parents.putAll(GENERATORS_PARENTS);
        }
        long loaded = advancements.getAllAdvancements().stream()
                .filter(advancement -> advancement.getId().getNamespace().equals(Psitweaks.MOD_ID)
                        && advancement.getId().getPath().startsWith("main/"))
                .count();
        helper.assertTrue(loaded == parents.size() + 1, "Expected " + (parents.size() + 1) + " psitweaks:main advancements, got " + loaded);
        Advancement root = advancements.getAdvancement(ROOT);
        helper.assertTrue(root != null && root.getParent() == null, "The Psitweaks tab root is missing or has a parent");
        // A root without a background draws the tab with the missing texture.
        helper.assertTrue(root.getDisplay() != null && root.getDisplay().getBackground() != null,
                "The Psitweaks tab root has no background");
        helper.assertTrue(root.getCriteria().values().stream().anyMatch(criterion ->
                        criterion.getTrigger() instanceof InventoryChangeTrigger.TriggerInstance inventory
                                && items(inventory).size() == 1 && items(inventory).get(0).matches(new ItemStack(ModItems.psigem))),
                "The Psitweaks tab root must be earned by holding a Psigem");
        MEKANISM_PARENTS.keySet().forEach(id -> helper.assertTrue(
                (advancements.getAdvancement(Psitweaks.location("main/" + id)) != null) == mekanism,
                id + " must load only with Mekanism (Mekanism loaded: " + mekanism + ")"));
        GENERATORS_PARENTS.keySet().forEach(id -> helper.assertTrue(
                (advancements.getAdvancement(Psitweaks.location("main/" + id)) != null) == generators,
                id + " must load only with Mekanism Generators (loaded: " + generators + ")"));
        parents.forEach((id, parent) -> {
            Advancement node = advancements.getAdvancement(Psitweaks.location("main/" + id));
            helper.assertTrue(node != null, "Advancement " + id + " is not loaded (missing, or its parent did not load)");
            ResourceLocation expected = Psitweaks.location("main/" + parent);
            helper.assertTrue(node.getParent() != null && node.getParent().getId().equals(expected),
                    id + " must hang from " + expected + ", got " + (node.getParent() == null ? null : node.getParent().getId()));
            helper.assertTrue(node.getRoot().getId().equals(ROOT), id + " is not on the Psitweaks tab: " + node.getRoot().getId());
            helper.assertTrue(node.getDisplay() != null, id + " has no display");
        });
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void fusionIgnitionAdvancementIsHiddenAndAwardedByCode(GameTestHelper helper) {
        if (!MekanismCompat.isGeneratorsLoaded()) {
            helper.succeed();
            return;
        }
        var holder = helper.getLevel().getServer().getAdvancements().getAdvancement(PsitweaksAdvancements.PHONON_MASER_FUSION_IGNITION);
        helper.assertTrue(holder != null, "Fusion ignition advancement is missing");
        var display = holder.getDisplay();
        helper.assertTrue(display != null && display.isHidden() && display.getFrame() == FrameType.CHALLENGE,
                "Fusion ignition must be a hidden challenge");
        var criteria = holder.getCriteria();
        // PsitweaksAdvancements.award completes this criterion by name; nothing else may complete it.
        helper.assertTrue(criteria.keySet().equals(Set.of(PsitweaksAdvancements.CODE_TRIGGERED))
                        && criteria.get(PsitweaksAdvancements.CODE_TRIGGERED).getTrigger() instanceof ImpossibleTrigger.TriggerInstance,
                "Fusion ignition must only be awarded from code, got " + criteria.keySet());
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void dimensionalCrystalAdvancementIsHiddenAndAwardedByCode(GameTestHelper helper) {
        var holder = helper.getLevel().getServer().getAdvancements().getAdvancement(PsitweaksAdvancements.DIMENSIONAL_CRYSTAL_FROM_CAST);
        helper.assertTrue(holder != null, "Dimensional Crystal advancement is missing");
        var display = holder.getDisplay();
        helper.assertTrue(display != null && display.isHidden() && display.getFrame() == FrameType.CHALLENGE,
                "Dimensional Crystal advancement must be a hidden challenge");
        var criteria = holder.getCriteria();
        // Holding a crystal from elsewhere must not complete it; only DimensionalCrystalDropHandler awards it.
        helper.assertTrue(criteria.keySet().equals(Set.of(PsitweaksAdvancements.CODE_TRIGGERED))
                        && criteria.get(PsitweaksAdvancements.CODE_TRIGGERED).getTrigger() instanceof ImpossibleTrigger.TriggerInstance,
                "Dimensional Crystal advancement must only be awarded from code, got " + criteria.keySet());
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void anyTranscendentBulletCompletesItsAdvancement(GameTestHelper helper) {
        var holder = helper.getLevel().getServer().getAdvancements().getAdvancement(Psitweaks.location("main/transcendent_spell_bullet_pickup"));
        helper.assertTrue(holder != null, "Transcendent Spell Bullet advancement is missing");
        var criteria = holder.getCriteria();
        helper.assertTrue(criteria.size() == 1 && criteria.values().iterator().next().getTrigger()
                        instanceof InventoryChangeTrigger.TriggerInstance, "It must be one inventory_changed criterion");
        var items = items((InventoryChangeTrigger.TriggerInstance) criteria.values().iterator().next().getTrigger());
        helper.assertTrue(items.size() == 1, "It must have one item predicate (all of them are required), got " + items.size());
        for (ItemLike bullet : new ItemLike[]{PsitweaksItems.TRANSCENDENT_SPELL_BULLET.get(), PsitweaksItems.TRANSCENDENT_SPELL_BULLET_LOOP.get(),
                PsitweaksItems.TRANSCENDENT_SPELL_BULLET_MINE.get(), PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CHARGE.get(),
                PsitweaksItems.TRANSCENDENT_SPELL_BULLET_GRENADE.get(), PsitweaksItems.TRANSCENDENT_SPELL_BULLET_PROJECTILE.get(),
                PsitweaksItems.TRANSCENDENT_SPELL_BULLET_CIRCLE.get()}) {
            helper.assertTrue(items.get(0).matches(new ItemStack(bullet)), bullet.asItem() + " must complete the advancement");
        }
        helper.assertTrue(!items.get(0).matches(new ItemStack(PsitweaksItems.SUBLIMATED_SPELL_BULLET.get())),
                "A lower-tier bullet must not complete it");
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void autonomousCasterAdvancementIsVisibleChallengeForAutonomousCaster(GameTestHelper helper) {
        if (!MekanismCompat.isMekanismLoaded()) {
            helper.succeed();
            return;
        }
        var holder = helper.getLevel().getServer().getAdvancements().getAdvancement(Psitweaks.location("main/autonomous_caster_pickup"));
        helper.assertTrue(holder != null, "Autonomous Caster advancement is missing");
        var display = holder.getDisplay();
        helper.assertTrue(display != null && !display.isHidden() && display.getFrame() == FrameType.CHALLENGE,
                "Autonomous Caster advancement must be a visible challenge");
        Item autonomousCaster = BuiltInRegistries.ITEM.getOptional(Psitweaks.location("autonomous_caster")).orElse(null);
        helper.assertTrue(autonomousCaster != null, "psitweaks:autonomous_caster item is missing with Mekanism loaded");
        var criteria = holder.getCriteria();
        helper.assertTrue(criteria.size() == 1 && criteria.values().stream().anyMatch(criterion ->
                        criterion.getTrigger() instanceof InventoryChangeTrigger.TriggerInstance inventory
                                && items(inventory).size() == 1 && items(inventory).get(0).matches(new ItemStack(autonomousCaster))),
                "Autonomous Caster advancement must be earned by holding an Autonomous Caster");
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void eitherItemCompletesTwoItemAdvancements(GameTestHelper helper) {
        assertEitherItem(helper, "heavy_psimetal_assembly_pickup",
                PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_ALPHA.get(), PsitweaksItems.CAD_ASSEMBLY_HEAVY_PSIMETAL_BETA.get());
        assertEitherItem(helper, "antinite_pickup", PsitweaksItems.RAW_ANTINITE.get(), PsitweaksItems.ANTINITE_INGOT.get());
        helper.succeed();
    }

    /** One criterion with one item predicate that either item satisfies on its own. */
    private static void assertEitherItem(GameTestHelper helper, String id, ItemLike first, ItemLike second) {
        var holder = helper.getLevel().getServer().getAdvancements().getAdvancement(Psitweaks.location("main/" + id));
        helper.assertTrue(holder != null, "Advancement " + id + " is missing");
        var criteria = holder.getCriteria();
        helper.assertTrue(criteria.size() == 1, id + " must have one criterion, got " + criteria.keySet());
        var trigger = criteria.values().iterator().next().getTrigger();
        helper.assertTrue(trigger instanceof InventoryChangeTrigger.TriggerInstance, id + " must use inventory_changed");
        var items = items((InventoryChangeTrigger.TriggerInstance) trigger);
        helper.assertTrue(items.size() == 1, id + " must have one item predicate (all of them are required), got " + items.size());
        helper.assertTrue(items.get(0).matches(new ItemStack(first)) && items.get(0).matches(new ItemStack(second)),
                id + " must accept either item");
    }

    /** The item predicates of an inventory_changed criterion; private in 1.20.1. */
    private static List<ItemPredicate> items(InventoryChangeTrigger.TriggerInstance trigger) {
        ItemPredicate[] predicates = ObfuscationReflectionHelper.getPrivateValue(InventoryChangeTrigger.TriggerInstance.class, trigger,
                "f_43179_");
        return predicates == null ? List.of() : Arrays.asList(predicates);
    }
}
