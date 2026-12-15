package com.moratan251.psitweaks.common.gametest;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import com.moratan251.psitweaks.common.items.PsitweaksItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder(Psitweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ArmorBonusesGameTests {
    @GameTest(template = "psi110_empty")
    public static void helmetsExposeTheirBonusesWithoutOptionalIntegration(GameTestHelper helper) {
        var moval = new ItemStack(PsitweaksItems.MOVAL_SUIT_HELMET.get());
        var exosuitItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation("psi", "psimetal_exosuit_helmet"));
        helper.assertTrue(exosuitItem != null, "Missing Psi exosuit helmet");
        assertBonuses(helper, moval, 0.10D, 5.0D, 500.0D);
        assertBonuses(helper, new ItemStack(exosuitItem), 0.05D, 2.0D, 250.0D);
        helper.succeed();
    }

    @GameTest(template = "psi110_empty")
    public static void installedMekaSuitModulesStillProvideBonuses(GameTestHelper helper) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("mekanism")) {
            MekanismChecks.assertMekaSuit(helper);
        }
        helper.succeed();
    }

    private static void assertBonuses(GameTestHelper helper, ItemStack helmet, double damage, double regen, double max) {
        assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get(), damage);
        assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.PSI_REGEN_BONUS.get(), regen);
        assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.MAX_PSI_BONUS.get(), max);
    }

    private static void assertBonus(GameTestHelper helper, ItemStack helmet, EquipmentSlot slot, Attribute target, double expected) {
        var amounts = helmet.getAttributeModifiers(slot).get(target);
        helper.assertTrue(amounts.size() == 1 && amounts.stream().mapToDouble(AttributeModifier::getAmount).sum() == expected,
                "Wrong helmet bonus for " + helmet + ": " + amounts);
    }

    private static final class MekanismChecks {
        private static void assertMekaSuit(GameTestHelper helper) {
            var helmet = new ItemStack(mekanism.common.registries.MekanismItems.MEKASUIT_HELMET.get());
            var chest = new ItemStack(mekanism.common.registries.MekanismItems.MEKASUIT_BODYARMOR.get());
            var helmetItem = (mekanism.common.content.gear.IModuleContainerItem) helmet.getItem();
            var chestItem = (mekanism.common.content.gear.IModuleContainerItem) chest.getItem();
            helmetItem.addModule(helmet, com.moratan251.psitweaks.common.registries.PsitweaksModules.PHENOMENON_INTERFERENCE_ENHANCEMENT_UNIT.get());
            chestItem.addModule(chest, com.moratan251.psitweaks.common.registries.PsitweaksModules.PSYON_SUPPLYING_UNIT.get());
            chestItem.addModule(chest, com.moratan251.psitweaks.common.registries.PsitweaksModules.PSYON_CAPACITY_UNIT.get());
            assertBonus(helper, helmet, EquipmentSlot.HEAD, PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get(), 0.075D);
            assertBonus(helper, chest, EquipmentSlot.CHEST, PsitweaksAttributes.PSI_REGEN_BONUS.get(), 5.0D);
            assertBonus(helper, chest, EquipmentSlot.CHEST, PsitweaksAttributes.MAX_PSI_BONUS.get(), 1_000.0D);
        }
    }
}
