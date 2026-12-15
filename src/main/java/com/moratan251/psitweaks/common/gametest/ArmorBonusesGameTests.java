package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.common.attribute.base.ModAttributes;
import vazkii.psi.common.item.base.ModItems;

@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ArmorBonusesGameTests {
    @GameTest(template = "psi110_empty")
    public static void helmetsExposeTheirBonusesWithoutOptionalIntegration(GameTestHelper helper) {
        var moval = new ItemStack(PsitweaksItems.MOVAL_SUIT_HELMET.get());
        var exosuit = new ItemStack(ModItems.psimetalExosuitHelmet.get());
        assertBonuses(helper, moval, 0.10D, 5.0D, 500.0D);
        assertBonuses(helper, exosuit, 0.05D, 2.0D, 250.0D);
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void installedMekaSuitModulesStillProvideBonuses(GameTestHelper helper) {
        if (net.neoforged.fml.ModList.get().isLoaded("mekanism")) {
            MekanismChecks.assertMekaSuit(helper);
        }
        helper.succeed();
    }

    private static void assertBonuses(GameTestHelper helper, ItemStack helmet, double damage, double regen, double max) {
        assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.SPELL_DAMAGE_FACTOR, damage);
        assertBonus(helper, helmet, EquipmentSlot.HEAD, ModAttributes.REGEN.holder(), regen);
        assertBonus(helper, helmet, EquipmentSlot.HEAD, ModAttributes.TOTAL_PSI.holder(), max);
    }

    private static void assertBonus(GameTestHelper helper, ItemStack helmet, EquipmentSlot slot, Holder<Attribute> target, double expected) {
        var amounts = new java.util.ArrayList<Double>();
        helmet.forEachModifier(slot, (attribute, modifier) -> {
            if (attribute.equals(target)) {
                amounts.add(modifier.amount());
            }
        });
        helper.assertTrue(amounts.size() == 1 && amounts.getFirst() == expected,
                "Wrong helmet bonus for " + helmet + ": " + amounts);
    }

    private static final class MekanismChecks {
        private static void assertMekaSuit(GameTestHelper helper) {
            var helmet = new ItemStack(mekanism.common.registries.MekanismItems.MEKASUIT_HELMET.get());
            var chest = new ItemStack(mekanism.common.registries.MekanismItems.MEKASUIT_BODYARMOR.get());
            var lookup = helper.getLevel().registryAccess();
            mekanism.common.content.gear.ModuleContainer.EMPTY.addModule(lookup, helmet,
                    com.moratan251.psitweaks.common.registries.PsitweaksModules.PHENOMENON_INTERFERENCE_ENHANCEMENT_UNIT, 1);
            mekanism.common.content.gear.ModuleContainer.EMPTY.addModule(lookup, chest,
                    com.moratan251.psitweaks.common.registries.PsitweaksModules.PSYON_SUPPLYING_UNIT, 1);
            ((mekanism.common.content.gear.ModuleContainer) mekanism.api.gear.IModuleHelper.INSTANCE.getModuleContainer(chest))
                    .addModule(lookup, chest, com.moratan251.psitweaks.common.registries.PsitweaksModules.PSYON_CAPACITY_UNIT, 1);
            assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.SPELL_DAMAGE_FACTOR, 0.075D);
            assertBonus(helper, chest, EquipmentSlot.CHEST, ModAttributes.REGEN.holder(), 5.0D);
            assertBonus(helper, chest, EquipmentSlot.CHEST, ModAttributes.TOTAL_PSI.holder(), 1_000.0D);
        }
    }
}
