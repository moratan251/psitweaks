package com.moratan251.psitweaksqol.mixin.client;

import com.moratan251.psitweaksqol.client.gui.PieceRecentManager;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.client.gui.button.GuiButtonSpellPiece;

/**
 * ピース一覧のボタンが押されたこと（クリックでも Enter でも {@code onPress} を通る）を、最近使ったピースとして覚える。
 * Psi 1.20.1 の {@code GuiButtonSpellPiece} は {@code onPress} を持たないので、Minecraft の {@code Button#onPress} で
 * ピースのボタンのときだけ覚える（Psi のクラスに足した上書きは、配布環境の SRG 名にならない）。
 */
@Mixin(Button.class)
public abstract class GuiButtonSpellPieceRecentMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void psitweaks$rememberPlacedPiece(CallbackInfo callback) {
        if ((Object) this instanceof GuiButtonSpellPiece button) {
            PieceRecentManager.recordPlaced(button.getPiece());
        }
    }
}
