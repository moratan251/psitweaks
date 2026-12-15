package com.moratan251.psitweaks.common.items.curios;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import vazkii.psi.api.exosuit.IPsiEventArmor;
import vazkii.psi.api.exosuit.PsiArmorEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Curiosのmagic_calculation_areaスロットをチェックして
 * 指定されたクラスのアイテムがあるかを確認するユーティリティクラス
 */

public class CuriosSlotChecker {
    public static final String MAGIC_CALCULATION_AREA = "magic_calculation_area";

    public static boolean hasItemInMagicSlot(Player player, Class<?> itemClass) {
        return findInMagicSlot(player, itemClass, null) != 0;
    }

    /**
     * Which of two item classes the magic slots hold, in one pass that stops early: bit 1 for {@code first}, bit 2 for
     * {@code second} (null to look for one class). The range check asks for both of the range devices on every block it
     * checks, thousands of times in one cast.
     */
    public static int findInMagicSlot(Player player, Class<?> first, @Nullable Class<?> second) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return 0;
        }
        Optional<ICurioStacksHandler> slots = curios.get().getStacksHandler(MAGIC_CALCULATION_AREA);
        if (slots.isEmpty()) {
            return 0;
        }
        ICurioStacksHandler slotInventory = slots.get();
        int wanted = second == null ? 1 : 3;
        int found = 0;
        for (int slot = 0; slot < slotInventory.getSlots() && found != wanted; slot++) {
            ItemStack stack = slotInventory.getStacks().getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (first.isInstance(stack.getItem())) {
                found |= 1;
            }
            if (second != null && second.isInstance(stack.getItem())) {
                found |= 2;
            }
        }
        return found;
    }

    public static ItemStack getItemFromMagicSlot(Player player, Class<?> itemClass) {
        LazyOptional<ICuriosItemHandler> maybeCuriosInventory = CuriosApi.getCuriosInventory(player);

        return maybeCuriosInventory.map(curiosInventory -> {
            Optional<ICurioStacksHandler> maybeSlotInventory = curiosInventory.getStacksHandler("magic_calculation_area");

            return maybeSlotInventory.map(slotInventory -> {
                for (int i = 0; i < slotInventory.getSlots(); i++) {
                    ItemStack stack = slotInventory.getStacks().getStackInSlot(i);

                    if (!stack.isEmpty() && itemClass.isInstance(stack.getItem())) {
                        return stack;
                    }
                }
                return ItemStack.EMPTY;
            }).orElse(ItemStack.EMPTY);
        }).orElse(ItemStack.EMPTY);
    }

    public static ItemStack getItemFromSelectedMagicSlot(Player player, int slot) {
        LazyOptional<ICuriosItemHandler> maybeCuriosInventory = CuriosApi.getCuriosInventory(player);

        return maybeCuriosInventory.map(curiosInventory -> {
            Optional<ICurioStacksHandler> maybeSlotInventory = curiosInventory.getStacksHandler("magic_calculation_area");

            return maybeSlotInventory
                    .filter(slotInventory -> slot >= 0 && slot < slotInventory.getSlots())
                    .map(slotInventory -> slotInventory.getStacks().getStackInSlot(slot))
                    .orElse(ItemStack.EMPTY);
        }).orElse(ItemStack.EMPTY);
    }





    public static List<ItemStack> getAllItemsFromMagicSlot(Player player, Class<?> itemClass) {
        List<ItemStack> items = new ArrayList<>();
        LazyOptional<ICuriosItemHandler> maybeCuriosInventory = CuriosApi.getCuriosInventory(player);

        maybeCuriosInventory.ifPresent(curiosInventory -> {
            curiosInventory.getStacksHandler("magic_calculation_area").ifPresent(slotInventory -> {
                for (int i = 0; i < slotInventory.getSlots(); i++) {
                    ItemStack stack = slotInventory.getStacks().getStackInSlot(i);

                    if (!stack.isEmpty() && itemClass.isInstance(stack.getItem())) {
                        items.add(stack);
                    }
                }
            });
        });

        return items;
    }

    public static void performActionIfItemExists(Player player, Class<?> itemClass, Runnable action) {
        CuriosApi.getCuriosInventory(player).ifPresent(curiosInventory -> {
            curiosInventory.getStacksHandler("magic_calculation_area").ifPresent(slotInventory -> {
                for (int i = 0; i < slotInventory.getSlots(); i++) {
                    ItemStack stack = slotInventory.getStacks().getStackInSlot(i);

                    if (!stack.isEmpty() && itemClass.isInstance(stack.getItem())) {
                        action.run();
                        return; // 最初の一つが見つかったら実行して終了
                    }
                }
            });
        });
    }



}