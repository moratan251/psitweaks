package com.moratan251.psitweaks.common.items.curios;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.moratan251.psitweaks.common.attributes.PsitweaksAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.item.Rarity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * 魔法演算領域スロットに 1 つだけ装備でき、事象干渉力を {@value #SPELL_DAMAGE_BONUS} 上げる。
 * <p>
 * 2 つ目は {@link #canEquip} で装備させない。重複不可にする前のワールドでは複数装備したまま読み込まれる
 * （Curios は読み込み中のほかのスロットを見せないので {@code canEquip} では外れない）ため、修飾子の ID を
 * スロットごとではなく共通の {@link #BONUS_ID} にして、何個付けていても効果は 1 つ分にする。
 */
public class ItemSorceryBooster extends Item implements ICurioItem {
    static final double SPELL_DAMAGE_BONUS = 0.3D;
    static final UUID BONUS_ID = UUID.fromString("5d2f8a3c-3b0e-4f7a-9c61-2a4e8d1b7f30");
    private static final String BONUS_NAME = "psitweaks.sorcery_booster.spell_damage_factor";

    public ItemSorceryBooster(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return CuriosSlotChecker.MAGIC_CALCULATION_AREA.equals(slotContext.identifier())
                && !isWornInAnotherSlot(slotContext, false);
    }

    @Override
    public @NotNull Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid,
                                                                                ItemStack stack) {
        Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
        if (CuriosSlotChecker.MAGIC_CALCULATION_AREA.equals(slotContext.identifier())) {
            modifiers.put(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get(), bonus());
        }

        return modifiers;
    }

    /**
     * 修飾子の ID が共通なので、外した 1 つと一緒に効果が消える。ほかのスロットにまだ残っていれば付け直す
     * （重複不可にする前から複数装備していた場合）。
     */
    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity.level().isClientSide() || !isWornInAnotherSlot(slotContext, true)) {
            return;
        }
        AttributeInstance instance = entity.getAttribute(PsitweaksAttributes.SPELL_DAMAGE_FACTOR.get());
        if (instance != null && instance.getModifier(BONUS_ID) == null) {
            instance.addTransientModifier(bonus());
        }
    }

    private static AttributeModifier bonus() {
        return new AttributeModifier(BONUS_ID, BONUS_NAME, SPELL_DAMAGE_BONUS, AttributeModifier.Operation.ADDITION);
    }

    /**
     * {@code slotContext} 以外の魔法演算領域スロットにソーサリーブースターがあるか。1.20.1 の Curios のスロットは
     * いつも有効なので、{@code activeOnly} でも同じスロットを見る。
     */
    private static boolean isWornInAnotherSlot(SlotContext slotContext, boolean activeOnly) {
        if (!CuriosSlotChecker.MAGIC_CALCULATION_AREA.equals(slotContext.identifier())) {
            return false;
        }
        return CuriosApi.getCuriosInventory(slotContext.entity()).resolve()
                .flatMap(curios -> curios.getStacksHandler(CuriosSlotChecker.MAGIC_CALCULATION_AREA))
                .map(handler -> hasBoosterOutside(handler, slotContext.index(), activeOnly))
                .orElse(false);
    }

    private static boolean hasBoosterOutside(ICurioStacksHandler handler, int ownIndex, boolean activeOnly) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (slot == ownIndex) {
                continue;
            }
            if (handler.getStacks().getStackInSlot(slot).getItem() instanceof ItemSorceryBooster) {
                return true;
            }
        }
        return false;
    }
}
