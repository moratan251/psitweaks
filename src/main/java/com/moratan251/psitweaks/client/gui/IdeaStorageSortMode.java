package com.moratan251.psitweaks.client.gui;

import java.util.Comparator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * イデアストレージ仮想グリッドの表示順。クライアント側のみで完結し、ストレージ内部順(= sync リスト順)は変更しない。
 * PORT がデフォルト(ポート番号順 = sync リストの元順)。
 */
public enum IdeaStorageSortMode {
    PORT("port", new ItemStack(Items.ENDER_CHEST), null),
    ITEM_ID("item_id", new ItemStack(Items.NAME_TAG),
            Comparator.comparing(entry -> entry.resourceId().toString())),
    MOD_ID("mod_id", new ItemStack(Items.BOOK),
            Comparator.comparing((IdeaStorageDisplayEntry entry) -> entry.resourceId().getNamespace())
                    .thenComparing(entry -> entry.resourceId().toString())),
    COUNT("count", new ItemStack(Items.HOPPER), (left, right) -> compareDisplayAmounts(right, left));

    private final String id;
    private final ItemStack icon;
    /** PORT では null(ソートせず元順を維持)。 */
    private final Comparator<IdeaStorageDisplayEntry> comparator;

    IdeaStorageSortMode(String id, ItemStack icon, Comparator<IdeaStorageDisplayEntry> comparator) {
        this.id = id;
        this.icon = icon;
        this.comparator = comparator;
    }

    public Component displayName() {
        return Component.translatable("gui.psitweaks.idea_storage.sort." + id);
    }

    public ItemStack icon() {
        return icon;
    }

    public Comparator<IdeaStorageDisplayEntry> comparator() {
        return comparator;
    }

    /**
     * {@link IdeaStorageDisplayEntry#amountInDisplayUnits} の大小（BigDecimal の compareTo と同じ結果）を、BigDecimal を作らずに
     * 比べる。表示の桁（スケール）が違うときは、小さいほうを 10 の累乗倍して 128 ビットで比べる（long のあふれを避ける）。
     */
    static int compareDisplayAmounts(IdeaStorageDisplayEntry left, IdeaStorageDisplayEntry right) {
        int leftScale = left.displayAmountScale();
        int rightScale = right.displayAmountScale();
        if (leftScale == rightScale) {
            return Long.compare(left.amount(), right.amount());
        }
        int scale = Math.max(leftScale, rightScale);
        long leftFactor = powerOfTen(scale - leftScale);
        long rightFactor = powerOfTen(scale - rightScale);
        long leftHigh = Math.multiplyHigh(left.amount(), leftFactor);
        long rightHigh = Math.multiplyHigh(right.amount(), rightFactor);
        if (leftHigh != rightHigh) {
            return Long.compare(leftHigh, rightHigh);
        }
        return Long.compareUnsigned(left.amount() * leftFactor, right.amount() * rightFactor);
    }

    private static long powerOfTen(int exponent) {
        long value = 1L;
        for (int i = 0; i < exponent; i++) {
            value *= 10L;
        }
        return value;
    }

    public IdeaStorageSortMode next() {
        IdeaStorageSortMode[] modes = values();
        return modes[(ordinal() + 1) % modes.length];
    }
}
