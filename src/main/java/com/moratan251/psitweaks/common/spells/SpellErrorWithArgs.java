package com.moratan251.psitweaks.common.spells;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import vazkii.psi.api.spell.SpellRuntimeException;

/**
 * A spell error whose message takes arguments. Psi 1.20.1's {@link SpellRuntimeException} only holds a translation key,
 * so the arguments ride along here and {@code CompiledSpellErrorArgsMixin} puts them into the message Psi shows.
 */
public class SpellErrorWithArgs extends SpellRuntimeException {
    /** The last one thrown on this thread, until Psi shows it. */
    private static final ThreadLocal<SpellErrorWithArgs> LAST = new ThreadLocal<>();

    private final Object[] args;

    public SpellErrorWithArgs(String message, Object... args) {
        super(message);
        this.args = args.clone();
        LAST.set(this);
    }

    /** The error last thrown on this thread if its message is {@code key}, which is then forgotten. */
    @Nullable
    public static SpellErrorWithArgs takeLast(String key) {
        SpellErrorWithArgs last = LAST.get();
        LAST.remove();
        return last != null && key.equals(last.getMessage()) ? last : null;
    }

    public Object[] args() {
        return args.clone();
    }

    /** The message with its arguments. */
    public MutableComponent component() {
        return Component.translatable(getMessage(), args);
    }
}
