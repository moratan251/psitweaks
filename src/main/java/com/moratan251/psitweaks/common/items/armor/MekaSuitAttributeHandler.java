package com.moratan251.psitweaks.common.items.armor;

import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.providers.IModuleDataProvider;
import mekanism.common.registries.MekanismItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;

import static com.moratan251.psitweaks.common.items.armor.ArmorSpellDamageAttributeHandler.addSpellDamageModifier;
import static com.moratan251.psitweaks.common.items.armor.ArmorSpellDamageAttributeHandler.addPsiRegenModifier;
import static com.moratan251.psitweaks.common.items.armor.ArmorSpellDamageAttributeHandler.addMaxPsiModifier;

public final class MekaSuitAttributeHandler {
    private static final double MEKASUIT_PSYON_SUPPLYING_REGEN_BONUS = 5.0D;
    private static final double MEKASUIT_PSYON_CAPACITY_MAX_PSI_BONUS = 1_000.0D;
    private static final double MEKASUIT_PHENOMENON_INTERFERENCE_SPELL_DAMAGE_BONUS = 0.075D;

    private MekaSuitAttributeHandler() {
    }

    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        EquipmentSlot slot = event.getSlotType();
        if (slot == EquipmentSlot.HEAD && isMekaSuitHelmet(stack)) {
            addSpellDamageModifier(event, slot,
                    getInstalledModuleCount(stack, PsitweaksModules.PHENOMENON_INTERFERENCE_ENHANCEMENT_UNIT)
                            * MEKASUIT_PHENOMENON_INTERFERENCE_SPELL_DAMAGE_BONUS);
        } else if (slot == EquipmentSlot.CHEST && isMekaSuitBodyarmor(stack)) {
            addPsiRegenModifier(event, slot,
                    getInstalledModuleCount(stack, PsitweaksModules.PSYON_SUPPLYING_UNIT)
                            * MEKASUIT_PSYON_SUPPLYING_REGEN_BONUS);
            addMaxPsiModifier(event, slot,
                    getInstalledModuleCount(stack, PsitweaksModules.PSYON_CAPACITY_UNIT)
                            * MEKASUIT_PSYON_CAPACITY_MAX_PSI_BONUS);
        }
    }

    private static boolean isMekaSuitHelmet(ItemStack stack) {
        return stack.getItem() == MekanismItems.MEKASUIT_HELMET.get();
    }

    private static boolean isMekaSuitBodyarmor(ItemStack stack) {
        return stack.getItem() == MekanismItems.MEKASUIT_BODYARMOR.get();
    }

    private static int getInstalledModuleCount(ItemStack stack, IModuleDataProvider<?> moduleProvider) {
        IModule<?> module = IModuleHelper.INSTANCE.load(stack, moduleProvider);
        return module == null ? 0 : module.getInstalledCount();
    }
}
