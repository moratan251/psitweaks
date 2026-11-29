package com.moratan251.psitweaks.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 矢が地面に刺さっているか（作動式: 減速領域が刺さった矢を遅くしないのに使う）と、拾ったときのアイテム（作動式: ダンシングブレイズが
 * 耐久値のある飛び道具を消さないのに使う）。
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
    @Accessor("inGround")
    boolean psitweaks$isInGround();

    @Invoker("getPickupItem")
    ItemStack psitweaks$getPickupItem();
}
