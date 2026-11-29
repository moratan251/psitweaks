package com.moratan251.psitweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vazkii.psi.common.network.message.MessageSpellError;

/** Psi 1.20.1 のエラー位置のメッセージの中身（自律詠唱機の作動ログへ写すのに読む）。 */
@Mixin(value = MessageSpellError.class, remap = false)
public interface MessageSpellErrorAccessor {
    @Accessor("message")
    String psitweaks$message();

    @Accessor("x")
    int psitweaks$x();

    @Accessor("y")
    int psitweaks$y();
}
