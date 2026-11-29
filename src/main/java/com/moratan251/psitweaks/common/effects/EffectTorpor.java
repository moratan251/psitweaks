package com.moratan251.psitweaks.common.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 効果「減速」（Torpor）: 減速領域の中の生き物にかける。強さ（レベル = 増幅値 + 1）1 ごとに、移動速度と飛ぶ速さを 1%、攻撃速度
 * （プレイヤー）を 0.6% 下げる。減速領域は中の威力 P に対してレベル P × 5 でかけるので、移動速度は P × 5%、攻撃速度は
 * P × 3% 下がる（{@code EntityDecelerationZone#amplifierFor}）。
 */
public class EffectTorpor extends MobEffect {
    /** レベル 1 あたりの移動速度・飛ぶ速さの下げ幅（合計への掛け算）。 */
    public static final double MOVEMENT_PER_LEVEL = -0.01;
    /** レベル 1 あたりの攻撃速度の下げ幅（合計への掛け算）。 */
    public static final double ATTACK_SPEED_PER_LEVEL = -0.006;
    /** 色: ソウルサンドの茶色。 */
    public static final int COLOR = 0x7A5A3C;

    public EffectTorpor() {
        super(MobEffectCategory.HARMFUL, COLOR);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "adbdff3e-5a70-5a75-b60e-af603ecc97f7",
                MOVEMENT_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, "8caacb14-1e55-5501-953e-430cd3f2a536",
                MOVEMENT_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.ATTACK_SPEED, "74c0e2e5-18ad-5fea-b9cd-36de5a35ddad",
                ATTACK_SPEED_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}
