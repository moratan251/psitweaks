package com.moratan251.psitweaks.common.attributes;

import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * 事象干渉力の属性。1.20.1 のバニラは属性のツールチップの書式を属性ごとに変えられないので、値は小数第 2 位までで出る。
 */
public class SpellDamageFactorAttribute extends RangedAttribute {
    public SpellDamageFactorAttribute(String descriptionId, double defaultValue, double min, double max) {
        super(descriptionId, defaultValue, min, max);
    }
}
