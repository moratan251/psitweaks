package com.moratan251.psitweaks.mixin;

import net.minecraft.world.entity.projectile.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** トライデントがもう当たったか（当たったトライデントは誰にも当たらない。作動式: ダンシングブレイズの守りの刃が落とさないのに使う）。 */
@Mixin(ThrownTrident.class)
public interface ThrownTridentAccessor {
    @Accessor("dealtDamage")
    boolean psitweaks$hasDealtDamage();
}
