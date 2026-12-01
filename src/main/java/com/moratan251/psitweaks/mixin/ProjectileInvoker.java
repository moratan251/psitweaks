package com.moratan251.psitweaks.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 飛び道具に、何かに当たったときの処理をさせる（作動式: ダンシングブレイズの守りの刃がトライデントなどを弾き落とすのに使う）。 */
@Mixin(Projectile.class)
public interface ProjectileInvoker {
    @Invoker("onHit")
    void psitweaks$onHit(HitResult result);
}
