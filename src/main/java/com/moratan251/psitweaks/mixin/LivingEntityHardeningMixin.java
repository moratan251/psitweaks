package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.handler.EffectHandler;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caps a hit under Trick: Hardening after armor, enchantments and Resistance but before absorption hearts take it, where
 * NeoForge 1.21.1 fires {@code LivingDamageEvent.Pre}. Forge 1.20.1 fires {@code LivingDamageEvent} only after
 * absorption, so the cap would let absorption take the uncapped amount. {@code LivingEntity#actuallyHurt} and
 * {@code Player#actuallyHurt} both take the amount from this method right before absorption.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHardeningMixin {
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void psitweaks$capHardenedDamage(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        float damage = cir.getReturnValueF();
        float capped = EffectHandler.capHardenedDamage((LivingEntity) (Object) this, source, damage);
        if (capped != damage) {
            cir.setReturnValue(capped);
        }
    }
}
