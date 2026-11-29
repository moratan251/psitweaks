package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.caster.AutonomousCasterPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.common.network.MessageRegister;

/**
 * 自律詠唱機専用 Caster 宛ての Psi のメッセージをダミー接続へ送らず止める。
 * エラー位置とスパム抑制デバッグだけは作動ログへ渡す。
 */
@Mixin(value = MessageRegister.class, remap = false)
public abstract class PsiNetworkAutonomousCasterMixin {
    @Inject(method = "sendToPlayer", at = @At("HEAD"), cancellable = true)
    private static void psitweaks$captureAutonomousCasterPayload(Object message, Player player, CallbackInfo ci) {
        if (player instanceof AutonomousCasterPlayer caster) {
            caster.capturePsiPayload(message);
            ci.cancel();
        }
    }
}
