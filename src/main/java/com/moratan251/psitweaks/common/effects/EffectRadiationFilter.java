package com.moratan251.psitweaks.common.effects;

import java.util.Set;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;

public class EffectRadiationFilter extends MobEffect {
    public EffectRadiationFilter() {
        super(MobEffectCategory.BENEFICIAL, 0x74FF8A);
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effectInstance) {
        super.fillEffectCures(cures, effectInstance);
        PsitweaksEffects.removeMilkCure(cures);
    }
}
