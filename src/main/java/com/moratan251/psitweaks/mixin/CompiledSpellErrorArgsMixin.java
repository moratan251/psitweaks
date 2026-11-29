package com.moratan251.psitweaks.mixin;

import com.moratan251.psitweaks.common.spells.SpellErrorWithArgs;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.psi.api.spell.CompiledSpell;

/**
 * Psi 1.20.1 shows a spell error as the translation of its message alone. For a {@link SpellErrorWithArgs} just
 * thrown, the shown error gets its arguments too.
 */
@Mixin(value = CompiledSpell.class, remap = false)
public abstract class CompiledSpellErrorArgsMixin {
    @Redirect(method = "safeExecute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent psitweaks$errorWithArgs(String key) {
        SpellErrorWithArgs error = SpellErrorWithArgs.takeLast(key);
        return error == null ? Component.translatable(key) : error.component();
    }
}
