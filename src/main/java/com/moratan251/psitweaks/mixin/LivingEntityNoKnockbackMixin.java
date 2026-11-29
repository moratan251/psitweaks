package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.handler.NoKnockbackHits;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skips the knockback of damage in {@code #minecraft:no_knockback} ({@link NoKnockbackHits}). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityNoKnockbackMixin {
    @Inject(method = "hurt", at = @At("HEAD"))
    private void psitweaks$beginHit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        NoKnockbackHits.begin((LivingEntity) (Object) this, source);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void psitweaks$endHit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        NoKnockbackHits.end((LivingEntity) (Object) this);
    }

    @Inject(method = "knockback", at = @At("HEAD"), cancellable = true)
    private void psitweaks$skipKnockback(double strength, double x, double z, CallbackInfo ci) {
        if (NoKnockbackHits.suppresses((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }
}
