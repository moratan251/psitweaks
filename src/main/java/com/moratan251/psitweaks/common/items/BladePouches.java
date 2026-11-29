package com.moratan251.psitweaks.common.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Contents and lookup of Blade Pouches, the sword holders Trick: Dancing Blades draws its blades from. The swords are
 * kept in the pouch's {@code Items} tag, as a shulker box keeps its items. Only one pouch is in use: the first one
 * found, in the same order as Filter Cards ({@link CarriedItems}).
 */
public final class BladePouches {
    public static final int SLOT_COUNT = 5;
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_SLOT = "Slot";

    private BladePouches() {
    }

    public static boolean isPouch(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ItemBladePouch;
    }

    /** What a pouch accepts: anything in {@code #minecraft:swords}. */
    public static boolean isSword(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ItemTags.SWORDS);
    }

    /** Copies of the pouch's slots, always {@link #SLOT_COUNT} entries; empty slots are {@link ItemStack#EMPTY}. */
    public static NonNullList<ItemStack> contents(ItemStack pouch) {
        NonNullList<ItemStack> contents = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        CompoundTag tag = pouch.getTag();
        if (tag != null && tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            ContainerHelper.loadAllItems(tag, contents);
        }
        return contents;
    }

    /** Copies of the swords in the pouch, in slot order, without the empty slots. */
    public static List<ItemStack> swords(ItemStack pouch) {
        List<ItemStack> swords = new ArrayList<>();
        for (ItemStack stack : contents(pouch)) {
            if (isSword(stack)) {
                swords.add(stack);
            }
        }
        return swords;
    }

    /**
     * Whether a sword has no durability left. Vanilla swords break away before that, but a psimetal sword stays as a
     * broken tool that neither hits hard nor casts, and a blade (which strikes with a fresh copy) must not revive it.
     */
    public static boolean isBroken(ItemStack sword) {
        return sword.isDamageableItem() && sword.getDamageValue() >= sword.getMaxDamage();
    }

    /** The swords Trick: Dancing Blades deploys: those in the pouch that are not broken. */
    public static List<ItemStack> deployableSwords(ItemStack pouch) {
        List<ItemStack> swords = swords(pouch);
        swords.removeIf(BladePouches::isBroken);
        return swords;
    }

    /** Stores the slots. Entries past {@link #SLOT_COUNT} are ignored. */
    public static void setContents(ItemStack pouch, List<ItemStack> contents) {
        NonNullList<ItemStack> normalized = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        boolean empty = true;
        for (int i = 0; i < SLOT_COUNT && i < contents.size(); i++) {
            normalized.set(i, contents.get(i).copy());
            empty &= normalized.get(i).isEmpty();
        }
        if (empty) {
            clearContents(pouch);
        } else {
            ContainerHelper.saveAllItems(pouch.getOrCreateTag(), normalized);
        }
    }

    /** Empties the pouch and drops the tag it kept the swords in. */
    public static void clearContents(ItemStack pouch) {
        CompoundTag tag = pouch.getTag();
        if (tag != null) {
            tag.remove(TAG_ITEMS);
            if (tag.isEmpty()) {
                pouch.setTag(null);
            }
        }
    }

    /** Copies of every stored stack, slots past {@link #SLOT_COUNT} included. */
    public static List<ItemStack> allStored(ItemStack pouch) {
        List<ItemStack> stored = new ArrayList<>();
        CompoundTag tag = pouch.getTag();
        if (tag != null && tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = ItemStack.of(items.getCompound(i));
                if (!stack.isEmpty()) {
                    stored.add(stack);
                }
            }
        }
        return stored;
    }

    /**
     * True for a pouch the player carries that is not the pouch in use. The comparison is by identity, so a copy (a
     * creative tab entry, a recipe viewer, the cursor stack) is never idle.
     */
    public static boolean isIdle(Player player, ItemStack stack) {
        if (!isPouch(stack)) {
            return false;
        }
        List<ItemStack> pouches = CarriedItems.find(player, BladePouches::isPouch);
        for (int i = 1; i < pouches.size(); i++) {
            if (pouches.get(i) == stack) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gives back the swords a pouch holds past its {@link #SLOT_COUNT} slots (pouches made when it held eight), into the
     * player's inventory or dropped at their feet when it is full, so the slot count going down never eats a sword.
     *
     * @return whether anything was given back
     */
    public static boolean returnOverflow(Player player, ItemStack pouch) {
        if (!isPouch(pouch) || player.level().isClientSide) {
            return false;
        }
        CompoundTag tag = pouch.getTag();
        if (tag == null || !tag.contains(TAG_ITEMS, Tag.TAG_LIST)) {
            return false;
        }
        List<ItemStack> overflow = new ArrayList<>();
        ListTag items = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            if ((item.getByte(TAG_SLOT) & 255) >= SLOT_COUNT) {
                ItemStack stack = ItemStack.of(item);
                if (!stack.isEmpty()) {
                    overflow.add(stack);
                }
            }
        }
        if (overflow.isEmpty()) {
            return false;
        }
        setContents(pouch, contents(pouch));
        for (ItemStack stack : overflow) {
            player.getInventory().placeItemBackInInventory(stack);
        }
        return !overflow.isEmpty();
    }

    /** The pouch spells draw from, or empty when the player carries none. */
    public static Optional<ItemStack> findActive(Player player) {
        List<ItemStack> pouches = CarriedItems.find(player, BladePouches::isPouch);
        return pouches.isEmpty() ? Optional.empty() : Optional.of(pouches.get(0));
    }
}
