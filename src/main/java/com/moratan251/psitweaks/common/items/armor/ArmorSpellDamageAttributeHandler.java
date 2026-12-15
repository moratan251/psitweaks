package com.moratan251.psitweaks.common.items.armor;

import com.moratan251.psitweaks.Psitweaks;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import vazkii.psi.common.attribute.base.ModAttributes;
import vazkii.psi.common.item.base.ModItems;
import vazkii.psi.common.item.tool.IPsimetalTool;

public final class ArmorSpellDamageAttributeHandler {
    private static final double PSI_EXOSUIT_SPELL_DAMAGE_BONUS = 0.05D;
    private static final double PSI_EXOSUIT_PSI_REGEN_BONUS = 2.0D;
    private static final double PSI_EXOSUIT_MAX_PSI_BONUS = 250.0D;
    private static final double MOVAL_SUIT_SPELL_DAMAGE_BONUS = 0.10D;
    private static final double MOVAL_SUIT_PSI_REGEN_BONUS = 5.0D;
    private static final double MOVAL_SUIT_MAX_PSI_BONUS = 500.0D;

    private static final Map<EquipmentSlot, ResourceLocation> PSI_EXOSUIT_SPELL_DAMAGE_IDS =
            modifierIds("psi_exosuit_spell_damage");
    private static final Map<EquipmentSlot, ResourceLocation> PSI_EXOSUIT_PSI_REGEN_IDS =
            modifierIds("psi_exosuit_psi_regen");
    private static final Map<EquipmentSlot, ResourceLocation> PSI_EXOSUIT_MAX_PSI_IDS =
            modifierIds("psi_exosuit_max_psi");
    private static final Map<EquipmentSlot, ResourceLocation> SPELL_DAMAGE_IDS = modifierIds("moval_suit_spell_damage");
    private static final Map<EquipmentSlot, ResourceLocation> PSI_REGEN_IDS = modifierIds("moval_suit_psi_regen");
    private static final Map<EquipmentSlot, ResourceLocation> MAX_PSI_IDS = modifierIds("moval_suit_max_psi");

    private ArmorSpellDamageAttributeHandler() {
    }

    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        if (event.getItemStack().getItem() instanceof ItemMovalSuitArmor armor) {
            addMovalSuitModifiers(event, armor);
            return;
        }

        addPsiExosuitModifiers(event);
    }

    private static void addMovalSuitModifiers(ItemAttributeModifierEvent event, ItemMovalSuitArmor armor) {
        if (!IPsimetalTool.isEnabled(event.getItemStack())) {
            return;
        }

        EquipmentSlot slot = armor.getEquipmentSlot();
        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);

        addModifier(event, PsitweaksAttributes.SPELL_DAMAGE_FACTOR, SPELL_DAMAGE_IDS.get(slot), MOVAL_SUIT_SPELL_DAMAGE_BONUS, group);
        addModifier(event, ModAttributes.REGEN.holder(), PSI_REGEN_IDS.get(slot), MOVAL_SUIT_PSI_REGEN_BONUS, group);
        addModifier(event, ModAttributes.TOTAL_PSI.holder(), MAX_PSI_IDS.get(slot), MOVAL_SUIT_MAX_PSI_BONUS, group);
    }

    private static boolean addPsiExosuitModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        EquipmentSlot slot = getPsiExosuitSlot(stack);
        if (slot == null) {
            return false;
        }

        if (!IPsimetalTool.isEnabled(stack)) {
            return true;
        }

        EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(slot);
        addModifier(event, PsitweaksAttributes.SPELL_DAMAGE_FACTOR, PSI_EXOSUIT_SPELL_DAMAGE_IDS.get(slot),
                PSI_EXOSUIT_SPELL_DAMAGE_BONUS, group);
        addModifier(event, ModAttributes.REGEN.holder(), PSI_EXOSUIT_PSI_REGEN_IDS.get(slot),
                PSI_EXOSUIT_PSI_REGEN_BONUS, group);
        addModifier(event, ModAttributes.TOTAL_PSI.holder(), PSI_EXOSUIT_MAX_PSI_IDS.get(slot),
                PSI_EXOSUIT_MAX_PSI_BONUS, group);
        return true;
    }

    private static EquipmentSlot getPsiExosuitSlot(ItemStack stack) {
        if (stack.is(ModItems.psimetalExosuitHelmet.get())) {
            return EquipmentSlot.HEAD;
        } else if (stack.is(ModItems.psimetalExosuitChestplate.get())) {
            return EquipmentSlot.CHEST;
        } else if (stack.is(ModItems.psimetalExosuitLeggings.get())) {
            return EquipmentSlot.LEGS;
        } else if (stack.is(ModItems.psimetalExosuitBoots.get())) {
            return EquipmentSlot.FEET;
        }
        return null;
    }

    private static void addModifier(ItemAttributeModifierEvent event, Holder<Attribute> attribute,
                                    ResourceLocation id, double amount, EquipmentSlotGroup group) {
        event.addModifier(attribute, new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE), group);
    }

    private static Map<EquipmentSlot, ResourceLocation> modifierIds(String prefix) {
        EnumMap<EquipmentSlot, ResourceLocation> ids = new EnumMap<>(EquipmentSlot.class);
        ids.put(EquipmentSlot.HEAD, Psitweaks.location(prefix + "_head"));
        ids.put(EquipmentSlot.CHEST, Psitweaks.location(prefix + "_chest"));
        ids.put(EquipmentSlot.LEGS, Psitweaks.location(prefix + "_legs"));
        ids.put(EquipmentSlot.FEET, Psitweaks.location(prefix + "_feet"));
        return ids;
    }
}
