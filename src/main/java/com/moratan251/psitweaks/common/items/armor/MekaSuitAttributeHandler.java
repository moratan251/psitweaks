package com.moratan251.psitweaks.common.items.armor;

import com.moratan251.psitweaks.common.registries.PsitweaksModules;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleHelper;
import mekanism.common.registration.impl.ModuleRegistryObject;
import mekanism.common.registries.MekanismItems;
import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import vazkii.psi.common.attribute.base.ModAttributes;

public final class MekaSuitAttributeHandler {
    private static final double MEKASUIT_SPELL_DAMAGE_BONUS = 0.075D;
    private static final double MEKASUIT_PSI_REGEN_BONUS = 5.0D;
    private static final double MEKASUIT_MAX_PSI_BONUS = 1_000.0D;
    private static final ResourceLocation MEKASUIT_SPELL_DAMAGE_ID = Psitweaks.location("mekasuit_spell_damage");
    private static final ResourceLocation MEKASUIT_PSI_REGEN_ID = Psitweaks.location("mekasuit_psi_regen");
    private static final ResourceLocation MEKASUIT_MAX_PSI_ID = Psitweaks.location("mekasuit_max_psi");

    private MekaSuitAttributeHandler() {
    }

    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (event.getItemStack().is(MekanismItems.MEKASUIT_HELMET.get())) {
            addMekaSuitHelmetModifiers(event);
        } else if (event.getItemStack().is(MekanismItems.MEKASUIT_BODYARMOR.get())) {
            addMekaSuitBodyarmorModifiers(event);
        }
    }

    private static void addMekaSuitHelmetModifiers(ItemAttributeModifierEvent event) {
        int installedCount = getInstalledModuleCount(event, PsitweaksModules.PHENOMENON_INTERFERENCE_ENHANCEMENT_UNIT);
        if (installedCount > 0) {
            addModifier(event, PsitweaksAttributes.SPELL_DAMAGE_FACTOR, MEKASUIT_SPELL_DAMAGE_ID,
                    installedCount * MEKASUIT_SPELL_DAMAGE_BONUS, EquipmentSlotGroup.HEAD);
        }
    }

    private static void addMekaSuitBodyarmorModifiers(ItemAttributeModifierEvent event) {
        int regenCount = getInstalledModuleCount(event, PsitweaksModules.PSYON_SUPPLYING_UNIT);
        if (regenCount > 0) {
            addModifier(event, ModAttributes.REGEN.holder(), MEKASUIT_PSI_REGEN_ID,
                    regenCount * MEKASUIT_PSI_REGEN_BONUS, EquipmentSlotGroup.CHEST);
        }

        int maxPsiCount = getInstalledModuleCount(event, PsitweaksModules.PSYON_CAPACITY_UNIT);
        if (maxPsiCount > 0) {
            addModifier(event, ModAttributes.TOTAL_PSI.holder(), MEKASUIT_MAX_PSI_ID,
                    maxPsiCount * MEKASUIT_MAX_PSI_BONUS, EquipmentSlotGroup.CHEST);
        }
    }

    private static <MODULE extends ICustomModule<MODULE>> int getInstalledModuleCount(
            ItemAttributeModifierEvent event,
            ModuleRegistryObject<MODULE> moduleType
    ) {
        IModule<MODULE> module = IModuleHelper.INSTANCE.getModule(event.getItemStack(), moduleType);
        return module == null || !module.isEnabled() ? 0 : module.getInstalledCount();
    }

    private static void addModifier(ItemAttributeModifierEvent event, Holder<Attribute> attribute,
                                    ResourceLocation id, double amount, EquipmentSlotGroup group) {
        event.addModifier(attribute, new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE), group);
    }

}
