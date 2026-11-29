package com.moratan251.psitweaks.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Trick: Barrier takes hits before vanilla's hurt cooldown, so it keeps {@code lastHurt} itself: for the hits it cancels
 * and for the hit that breaks a shield.
 */
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurt")
    float psitweaks$getLastHurt();

    @Accessor("lastHurt")
    void psitweaks$setLastHurt(float lastHurt);
}
