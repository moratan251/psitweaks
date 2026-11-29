package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.blocks.MagiciansHeadBlock;
import com.moratan251.psitweaks.common.blocks.MagiciansWallHeadBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 魔法師の頭（床と壁）をバニラの頭のブロックエンティティ（{@link BlockEntityType#SKULL}）の対象に入れる。1.20.1 の Forge には
 * ブロックエンティティの種類に後からブロックを足す口がないので、対象かどうかの判定に足す。
 */
@Mixin(BlockEntityType.class)
public abstract class BlockEntityTypeSkullMixin {
    @Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
    private void psitweaks$acceptMagiciansHead(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == BlockEntityType.SKULL
                && (state.getBlock() instanceof MagiciansHeadBlock || state.getBlock() instanceof MagiciansWallHeadBlock)) {
            cir.setReturnValue(true);
        }
    }
}
