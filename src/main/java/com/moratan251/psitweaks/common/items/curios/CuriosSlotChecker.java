package com.moratan251.psitweaks.common.items.curios;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public final class CuriosSlotChecker {
    public static final String MAGIC_CALCULATION_AREA = "magic_calculation_area";

    private CuriosSlotChecker() {
    }

    public static boolean hasItemInMagicSlot(Player player, Class<?> itemClass) {
        return findInMagicSlot(player, itemClass, null) != 0;
    }

    /**
     * Which of two item classes the magic slots hold, in one pass that stops early and allocates no list: bit 1 for
     * {@code first}, bit 2 for {@code second} (null to look for one class). The range check asks for both of the range
     * devices on every block it checks, thousands of times in one cast.
     */
    public static int findInMagicSlot(Player player, Class<?> first, @Nullable Class<?> second) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player);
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
        return CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.getStacksHandler(MAGIC_CALCULATION_AREA))
                .map(slotInventory -> {
                    for (int slot = 0; slot < slotInventory.getSlots(); slot++) {
                        ItemStack stack = slotInventory.getStacks().getStackInSlot(slot);
                        if (!stack.isEmpty() && itemClass.isInstance(stack.getItem())) {
                            return stack;
                        }
                    }
                    return ItemStack.EMPTY;
                })
                .orElse(ItemStack.EMPTY);
    }

    public static ItemStack getItemFromSelectedMagicSlot(Player player, int slot) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.getStacksHandler(MAGIC_CALCULATION_AREA))
                .map(slotInventory -> getStack(slotInventory, slot))
                .orElse(ItemStack.EMPTY);
    }

    public static List<ItemStack> getAllItemsFromMagicSlot(Player player, Class<?> itemClass) {
        List<ItemStack> items = new ArrayList<>();
        CuriosApi.getCuriosInventory(player).ifPresent(curios -> curios.getStacksHandler(MAGIC_CALCULATION_AREA)
                .ifPresent(slotInventory -> {
                    for (int slot = 0; slot < slotInventory.getSlots(); slot++) {
                        ItemStack stack = slotInventory.getStacks().getStackInSlot(slot);
                        if (!stack.isEmpty() && itemClass.isInstance(stack.getItem())) {
                            items.add(stack);
                        }
                    }
                }));
        return items;
    }

    public static void performActionIfItemExists(Player player, Class<?> itemClass, Runnable action) {
        if (hasItemInMagicSlot(player, itemClass)) {
            action.run();
        }
    }

    private static ItemStack getStack(ICurioStacksHandler slotInventory, int slot) {
        if (slot < 0 || slot >= slotInventory.getSlots()) {
            return ItemStack.EMPTY;
        }
        return slotInventory.getStacks().getStackInSlot(slot);
    }
}
