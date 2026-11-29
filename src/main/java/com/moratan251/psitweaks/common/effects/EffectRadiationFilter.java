package com.moratan251.psitweaks.common.effects;

import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class EffectRadiationFilter extends MobEffect {

    public EffectRadiationFilter() {
        super(MobEffectCategory.BENEFICIAL, 0x74FF8A);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return PsitweaksEffects.withoutMilk(super.getCurativeItems());
    }
}
