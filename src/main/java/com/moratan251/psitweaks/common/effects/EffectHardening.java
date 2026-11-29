package com.moratan251.psitweaks.common.effects;

import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class EffectHardening extends MobEffect {

    public EffectHardening() {
        super(MobEffectCategory.BENEFICIAL, 0x0fa339);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return PsitweaksEffects.withoutMilk(super.getCurativeItems());
    }
}
