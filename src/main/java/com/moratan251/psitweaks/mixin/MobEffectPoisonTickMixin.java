package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.handler.PoisonTicks;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the Poison effect's tick so its magic damage can be told apart ({@link PoisonTicks}). */
@Mixin(MobEffect.class)
public abstract class MobEffectPoisonTickMixin {
    @Inject(method = "applyEffectTick", at = @At("HEAD"))
    private void psitweaks$beginPoisonTick(LivingEntity entity, int amplifier, CallbackInfo ci) {
        if ((Object) this == MobEffects.POISON && !entity.level().isClientSide) {
            PoisonTicks.begin();
        }
    }

    @Inject(method = "applyEffectTick", at = @At("RETURN"))
    private void psitweaks$endPoisonTick(LivingEntity entity, int amplifier, CallbackInfo ci) {
        if ((Object) this == MobEffects.POISON && !entity.level().isClientSide) {
            PoisonTicks.end();
        }
    }
}
