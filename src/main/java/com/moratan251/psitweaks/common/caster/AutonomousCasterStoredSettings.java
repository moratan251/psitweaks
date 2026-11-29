package com.moratan251.psitweaks.common.caster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

/**
 * 回収した自律詠唱機のブロックアイテムに残す設定。置き直したときに機械へ戻す。
 * 値の範囲は戻すときに機械の側で収めるので、ここでは確かめない。
 *
 * @param bullet      選択中の術式弾スロット（0 始まり）
 * @param itemSlot    選択中のアイテムスロット（0 始まり）
 * @param trigger     トリガーの種類（{@code AutonomousCasterBlockEntity.TriggerMode} の序数）
 * @param interval    詠唱間隔（tick）
 * @param yaw         正面からの左右の角度
 * @param pitch       上下の角度
 */
public record AutonomousCasterStoredSettings(int bullet, int itemSlot, int trigger, int interval, int yaw, int pitch) {
    public static final Codec<AutonomousCasterStoredSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("bullet", 0).forGetter(AutonomousCasterStoredSettings::bullet),
            Codec.INT.optionalFieldOf("item_slot", 0).forGetter(AutonomousCasterStoredSettings::itemSlot),
            Codec.INT.optionalFieldOf("trigger", 0).forGetter(AutonomousCasterStoredSettings::trigger),
            Codec.INT.fieldOf("interval").forGetter(AutonomousCasterStoredSettings::interval),
            Codec.INT.optionalFieldOf("yaw", 0).forGetter(AutonomousCasterStoredSettings::yaw),
            Codec.INT.optionalFieldOf("pitch", 0).forGetter(AutonomousCasterStoredSettings::pitch)
    ).apply(instance, AutonomousCasterStoredSettings::new));

    public CompoundTag toTag() {
        Tag tag = CODEC.encodeStart(NbtOps.INSTANCE, this).result().orElseGet(CompoundTag::new);
        return tag instanceof CompoundTag compound ? compound : new CompoundTag();
    }

    /** {@link #toTag} で書いたもの。読めない値（詠唱間隔がない）なら、新しく置いた機械と同じ設定として読む。 */
    public static AutonomousCasterStoredSettings fromTag(CompoundTag tag) {
        return CODEC.parse(NbtOps.INSTANCE, tag).result()
                .orElseGet(() -> new AutonomousCasterStoredSettings(0, 0, 0, AutonomousCasterSettings.defaultCastInterval(), 0, 0));
    }
}
