package com.moratan251.psitweaks.common.caster;

import com.moratan251.psitweaks.common.compat.PsiCapabilities;
import com.moratan251.psitweaks.common.spells.memory.CadPlainMemory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import vazkii.psi.api.cad.CADStatEvent;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ICADComponent;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.base.ModItems;

/**
 * 自律詠唱機の内蔵仮想 CAD。
 * <p>
 * 性能値は部品に依らず、{@link #BASE_STATS} に機械のアップグレードの分（{@link #rebuild} の bonuses）を足した値にする。
 * CAD として組み立てるための素体・コア・弾倉は隠し部品で、
 * 機械のスロットに入れられるのは着色器だけ。バッテリーは持たず、詠唱コストは機械の内部 Psi だけから払う。
 * 時刻・ベクトル記憶・Psitweaks の記憶領域（{@link Memory}）は組み替えても引き継ぎ、機械を回収したときはブロックアイテムに残す。
 * <p>
 * 装弾数は機械の術式弾スロットの数（{@link #SOCKETS}）に固定する。弾倉に弾は入れず、選択ソケット（{@link #selectedSlot}）を
 * 機械の選択中の術式弾スロットと同じにしておくので、Trick: Spin Chamber・Trick: Russian Roulette が選ぶソケットは
 * そのまま機械のスロットになる。
 * <p>
 * 1.20.1 の Psi は、時刻とベクトル記憶を CAD の Capability（{@link ICADData}）に、部品・弾・選択ソケットと Psitweaks の記憶領域を
 * CAD のタグに持つ。
 */
public final class VirtualCad {
    /** 内蔵 CAD の装弾数。機械の術式弾スロットの数と同じで、Psi の CAD が持てる上限にする。 */
    public static final int SOCKETS = ISocketable.MAX_ASSEMBLER_SLOTS;
    /** アップグレードなしの内蔵 CAD の性能値。容量（バッテリーなしで 0）は使わない。 */
    public static final Map<EnumCADStat, Integer> BASE_STATS = baseStats();
    /** 内蔵 CAD の目印。{@link #onCadStat} はこれが付いた CAD の性能値だけを置き換える。 */
    private static final String TAG_VIRTUAL_CAD = "psitweaks_autonomous_caster_cad";
    /** アップグレードで足す性能値。性能値の名前（小文字）ごとに足す量を持つ。 */
    private static final String TAG_STAT_BONUS = "psitweaks_autonomous_caster_stat_bonus";
    /** Psi が CAD のタグに書くもの（部品・弾・選択ソケット）。{@link Memory#data} には含めない。 */
    private static final String[] PSI_TAG_PREFIXES = {"component", "bullet", "selectedSlot"};
    private static final String CAD_DATA_TIME = "Time";
    private static final String CAD_DATA_BATTERY = "Battery";
    private static final String CAD_DATA_MEMORY = "Memory";

    private VirtualCad() {
    }

    public static boolean acceptsDye(@Nullable HolderLookup.Provider registries, ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof ICAD)
                && stack.getItem() instanceof ICADComponent component
                && component.getComponentType(stack) == EnumCADComponent.DYE;
    }

    /** アップグレードなしで組み立て直す。 */
    public static ItemStack rebuild(@Nullable HolderLookup.Provider registries, ItemStack dye, ItemStack previous) {
        return rebuild(registries, dye, previous, Map.of());
    }

    /**
     * 着色器スロットの内容とアップグレードから仮想 CAD を組み立て直す。
     *
     * @param dye      着色器スロットの中身。空や着色器以外なら既定の術式の色になる
     * @param previous 引き継ぎ元の仮想 CAD。初回は空
     * @param bonuses  アップグレードで {@link #BASE_STATS} に足す量
     */
    public static ItemStack rebuild(@Nullable HolderLookup.Provider registries, ItemStack dye, ItemStack previous,
                                    Map<EnumCADStat, Integer> bonuses) {
        return rebuild(registries, dye, memoryOf(previous), bonuses);
    }

    /**
     * 着色器スロットの内容とアップグレードから仮想 CAD を組み立て、{@code memory} の時刻と記憶を持たせる。
     * 回収したブロックアイテムに残したメモリを、置き直した機械に戻すときにも使う。
     */
    public static ItemStack rebuild(@Nullable HolderLookup.Provider registries, ItemStack dye, Memory memory,
                                    Map<EnumCADStat, Integer> bonuses) {
        ItemStack assembly = new ItemStack(ModItems.cadAssemblyIron);
        List<ItemStack> components = new ArrayList<>(4);
        components.add(assembly);
        components.add(new ItemStack(ModItems.cadCoreBasic));
        components.add(new ItemStack(ModItems.cadSocketBasic));
        if (acceptsDye(registries, dye)) {
            components.add(dye.copyWithCount(1));
        }

        ItemStack cad = ItemCAD.makeCADWithAssembly(assembly, components);
        if (!(cad.getItem() instanceof ICAD)) {
            cad = ItemCAD.makeCAD(components);
        }
        ICADData data = PsiCapabilities.cadData(cad);
        if (data != null) {
            CompoundTag cadData = memory.cad().copy();
            cadData.putInt(CAD_DATA_BATTERY, 0);
            data.deserializeNBT(cadData);
            data.setBattery(0);
            data.markDirty(true);
        }
        CompoundTag tag = cad.getOrCreateTag();
        for (String key : memory.data().getAllKeys()) {
            Tag value = memory.data().get(key);
            if (value != null) {
                tag.put(key, value.copy());
            }
        }
        tag.putBoolean(TAG_VIRTUAL_CAD, true);
        // 前の CAD の分は引き継がず、今のアップグレードの分で書き直す
        CompoundTag bonusTag = new CompoundTag();
        bonuses.forEach((stat, value) -> {
            if (value != 0 && BASE_STATS.containsKey(stat)) {
                bonusTag.putInt(statKey(stat), value);
            }
        });
        if (bonusTag.isEmpty()) {
            tag.remove(TAG_STAT_BONUS);
        } else {
            tag.put(TAG_STAT_BONUS, bonusTag);
        }
        return cad;
    }

    /**
     * 仮想 CAD の時刻と記憶（ベクトル記憶・Psitweaks の記憶領域）。組み立て直しで引き継ぐもので、
     * 機械を回収したときはブロックアイテムに残す。仮想 CAD の目印とアップグレードの分は含めない。
     */
    public static Memory memoryOf(ItemStack cad) {
        if (cad.isEmpty()) {
            return Memory.EMPTY;
        }
        ICADData data = PsiCapabilities.cadData(cad);
        CompoundTag cadData = new CompoundTag();
        if (data != null) {
            cadData = data.serializeNBT();
            cadData.putInt(CAD_DATA_BATTERY, 0);
        }
        CompoundTag kept = new CompoundTag();
        CompoundTag tag = cad.getTag();
        if (tag != null) {
            for (String key : tag.getAllKeys()) {
                if (isKeptKey(key)) {
                    Tag value = tag.get(key);
                    if (value != null) {
                        kept.put(key, value.copy());
                    }
                }
            }
        }
        return new Memory(cadData, kept);
    }

    private static boolean isKeptKey(String key) {
        if (key.equals(TAG_VIRTUAL_CAD) || key.equals(TAG_STAT_BONUS)) {
            return false;
        }
        for (String prefix : PSI_TAG_PREFIXES) {
            if (key.startsWith(prefix)) {
                return false;
            }
        }
        return true;
    }

    /** 値が入っているメモリの数。ベクトル記憶と Psitweaks の記憶領域の、どちらかに値がある番号を数える。 */
    public static int storedValueCount(ItemStack cad) {
        return cad.isEmpty() ? 0 : memoryOf(cad).storedValueCount();
    }

    /** メモリ（ベクトル記憶と Psitweaks の記憶領域）を消す。時刻は残す。消したものがあれば true。 */
    public static boolean clearMemory(ItemStack cad) {
        if (cad.isEmpty()) {
            return false;
        }
        boolean changed = false;
        ICADData data = PsiCapabilities.cadData(cad);
        if (data != null) {
            List<Vector3> vectors = vectors(data.serializeNBT());
            for (int i = 0; i < vectors.size(); i++) {
                Vector3 vector = vectors.get(i);
                if (vector != null && !vector.isZero()) {
                    data.setSavedVector(i, new Vector3());
                    changed = true;
                }
            }
            if (changed) {
                data.markDirty(true);
            }
        }
        return CadPlainMemory.clear(cad) || changed;
    }

    /** 詠唱前の確認用。仮想 CAD として使えない stack を弾く。 */
    public static boolean isUsable(ItemStack cad) {
        return !cad.isEmpty() && cad.getItem() instanceof ICAD;
    }

    public static boolean isVirtualCad(ItemStack cad) {
        CompoundTag tag = cad.getTag();
        return tag != null && tag.contains(TAG_VIRTUAL_CAD);
    }

    /** 内蔵 CAD の選択ソケット（機械の選択中の術式弾スロットに対応する）。CAD でなければ -1。 */
    public static int selectedSlot(ItemStack cad) {
        ISocketable sockets = cad.isEmpty() ? null : PsiCapabilities.socketable(cad);
        return sockets == null ? -1 : sockets.getSelectedSlot();
    }

    /** 内蔵 CAD の選択ソケットを、機械の選択中の術式弾スロットに合わせる。 */
    public static void select(ItemStack cad, int slot) {
        ISocketable sockets = PsiCapabilities.socketable(cad);
        if (sockets != null && sockets.getSelectedSlot() != slot) {
            sockets.setSelectedSlot(slot);
        }
    }

    /** Psi の CADStatEvent handler。内蔵 CAD の性能値を、基本値とアップグレードの分の和に置き換える。 */
    public static void onCadStat(CADStatEvent event) {
        Integer base = BASE_STATS.get(event.getStat());
        CompoundTag tag = base == null ? null : event.getCad().getTag();
        if (tag == null || !tag.contains(TAG_VIRTUAL_CAD)) {
            return;
        }
        int bonus = tag.contains(TAG_STAT_BONUS, Tag.TAG_COMPOUND)
                ? tag.getCompound(TAG_STAT_BONUS).getInt(statKey(event.getStat()))
                : 0;
        event.setStatValue(base + bonus);
    }

    private static String statKey(EnumCADStat stat) {
        return stat.name().toLowerCase(Locale.ROOT);
    }

    private static Map<EnumCADStat, Integer> baseStats() {
        Map<EnumCADStat, Integer> stats = new EnumMap<>(EnumCADStat.class);
        stats.put(EnumCADStat.EFFICIENCY, 175);
        stats.put(EnumCADStat.POTENCY, 1500);
        stats.put(EnumCADStat.COMPLEXITY, 46);
        stats.put(EnumCADStat.PROJECTION, 10);
        stats.put(EnumCADStat.BANDWIDTH, 9);
        stats.put(EnumCADStat.SOCKETS, SOCKETS);
        stats.put(EnumCADStat.SAVED_VECTORS, 21);
        return Collections.unmodifiableMap(stats);
    }

    /** {@link ICADData#serializeNBT} の形のタグから、ベクトル記憶を読む（空の番号は null）。 */
    private static List<Vector3> vectors(CompoundTag cadData) {
        List<Vector3> vectors = new ArrayList<>();
        ListTag memory = cadData.getList(CAD_DATA_MEMORY, Tag.TAG_LIST);
        for (int i = 0; i < memory.size(); i++) {
            ListTag vector = memory.getList(i);
            vectors.add(vector.getElementType() == Tag.TAG_DOUBLE && vector.size() >= 3
                    ? new Vector3(vector.getDouble(0), vector.getDouble(1), vector.getDouble(2))
                    : null);
        }
        return vectors;
    }

    /**
     * 仮想 CAD の時刻と記憶。{@link #memoryOf} で取り出し、{@link #rebuild(HolderLookup.Provider, ItemStack, Memory, Map)} で戻す。
     *
     * @param cad  時刻とベクトル記憶（{@link ICADData#serializeNBT} の形、バッテリーは使わないので 0）
     * @param data Psitweaks の記憶領域など、CAD のタグのうち Psi の部品・弾と仮想 CAD の目印・アップグレードの分を除いたもの
     */
    public record Memory(CompoundTag cad, CompoundTag data) {
        public static final Memory EMPTY = new Memory(new CompoundTag(), new CompoundTag());
        private static final String TAG_CAD = "cad";
        private static final String TAG_DATA = "data";

        public Memory {
            cad = cad.copy();
            data = data.copy();
        }

        @Override
        public CompoundTag cad() {
            return cad.copy();
        }

        @Override
        public CompoundTag data() {
            return data.copy();
        }

        public CompoundTag toTag() {
            CompoundTag tag = new CompoundTag();
            if (!cad.isEmpty()) {
                tag.put(TAG_CAD, cad.copy());
            }
            if (!data.isEmpty()) {
                tag.put(TAG_DATA, data.copy());
            }
            return tag;
        }

        public static Memory fromTag(CompoundTag tag) {
            return new Memory(tag.getCompound(TAG_CAD), tag.getCompound(TAG_DATA));
        }

        /** 値が入っているメモリの数。ベクトル記憶と Psitweaks の記憶領域の、どちらかに値がある番号を数える。 */
        public int storedValueCount() {
            Set<Integer> slots = new HashSet<>(CadPlainMemory.storedSlots(data));
            List<Vector3> vectors = vectors(cad);
            for (int i = 0; i < vectors.size(); i++) {
                if (vectors.get(i) != null && !vectors.get(i).isZero()) {
                    slots.add(i);
                }
            }
            return slots.size();
        }

        /** 時刻も記憶もなければ空。設置してから一度も動いていない機械がこれになる。 */
        public boolean isEmpty() {
            return cad.getInt(CAD_DATA_TIME) == 0 && data.isEmpty()
                    && vectors(cad).stream().allMatch(vector -> vector == null || vector.isZero());
        }
    }
}
