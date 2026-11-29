package com.moratan251.psitweaks.common.compat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public final class MekanismCompat {
    private static final String MEKANISM_MOD_ID = "mekanism";
    private static final String GENERATORS_MOD_ID = "mekanismgenerators";

    private MekanismCompat() {
    }

    public static boolean isIdeaStorageChemicalContainer(net.minecraft.world.item.ItemStack stack) {
        return isMekanismLoaded() && IdeaStorageMekanismIntegration.isIdeaStorageChemicalContainer(stack);
    }

    public static boolean isMekanismLoaded() {
        return ModList.get().isLoaded(MEKANISM_MOD_ID);
    }

    /**
     * 作動式: 放射線注入を登録するか。偽のあいだは、ピース・ピースの絵・プログラム・クリエイティブタブ・研究のアンロック・設定と、
     * 生成する研究レシピ・アンロック・アイテムのモデルと名前・言語・ピースのグループを作らず、解説書の項目も隠し、保存された魔法式からは
     * このピースを外す（{@link OptionalSpellPieceCompat}）。戻すときは真にして runData する。
     */
    public static final boolean RADIATION_INJECTION_ENABLED = false;
    /** 解説書（Patchouli）で 作動式: 放射線注入 の項目を出すかのフラグ。 */
    public static final String RADIATION_INJECTION_BOOK_FLAG = "psitweaks_radiation_injection";

    /** 作動式: 放射線注入を登録するか（{@link #RADIATION_INJECTION_ENABLED} で、Mekanism があるとき）。 */
    public static boolean isRadiationInjectionEnabled() {
        return RADIATION_INJECTION_ENABLED && isMekanismLoaded();
    }

    public static boolean isGeneratorsLoaded() {
        return isMekanismLoaded() && ModList.get().isLoaded(GENERATORS_MOD_ID);
    }

    public static void register(IEventBus modEventBus) {
        if (isMekanismLoaded()) {
            MekanismIntegration.register(modEventBus);
        }
    }

    public static void commonSetup(FMLCommonSetupEvent event) {
        if (isMekanismLoaded()) {
            MekanismIntegration.commonSetup(event);
        }
    }

    public static void enqueueIMC() {
        if (isMekanismLoaded()) {
            MekanismIntegration.enqueueIMC();
        }
    }

    public static void registerClient(IEventBus modEventBus) {
        if (isMekanismLoaded()) {
            MekanismIntegration.registerClient(modEventBus);
        }
    }

    public static void registerNetworkMessages(int firstMessageId) {
        if (isMekanismLoaded()) {
            MekanismIntegration.registerNetworkMessages(firstMessageId);
        }
    }

    public static void addCreativeTabContents(CreativeModeTab.Output output) {
        if (isMekanismLoaded()) {
            MekanismIntegration.addCreativeTabContents(output);
        }
    }

    public static SoundEvent laserSound() {
        return isMekanismLoaded() ? MekanismIntegration.laserSound() : SoundEvents.BEACON_ACTIVATE;
    }

    public static net.minecraft.resources.ResourceKey<DamageType> laserDamageType() {
        return isMekanismLoaded() ? MekanismIntegration.laserDamageType() : DamageTypes.MAGIC;
    }

    public static void supplyLaserEnergy(BlockEntity blockEntity, long energy) {
        if (isMekanismLoaded()) {
            MekanismIntegration.supplyLaserEnergy(blockEntity, energy);
        }
    }
    @org.jetbrains.annotations.Nullable
    public static com.moratan251.psitweaks.common.storage.idea.IdeaStorageChemicalTransfer planIdeaStorageChemicalTransfer(
            com.moratan251.psitweaks.common.storage.idea.PlayerIdeaStorage storage, net.minecraft.world.item.ItemStack container,
            @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceLocation target,
            com.moratan251.psitweaks.common.storage.idea.IdeaStorageTransferDirection direction) {
        return isMekanismLoaded() ? IdeaStorageMekanismIntegration.plan(storage, container, target, direction) : null;
    }
}