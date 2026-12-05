package com.moratan251.psitweaks.client.spells;

import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Style;

/** Fits the text that a String piece shows on its tile into the tile's width. */
public final class PieceTextFit {
    private PieceTextFit() {
    }

    /**
     * The longest start of {@code text} that is at most {@code maxWidth} wide, but never less than its first character.
     * One pass over the text: trimming one character at a time and measuring again took up to 1024 passes over a long
     * string in every frame. Unlike that trimming, it never cuts a surrogate pair in half.
     */
    public static String head(StringSplitter splitter, String text, int maxWidth) {
        String head = splitter.plainHeadByWidth(text, maxWidth, Style.EMPTY);
        if (head.isEmpty() && !text.isEmpty()) {
            return text.substring(0, Character.charCount(text.codePointAt(0)));
        }
        return head;
    }
}
