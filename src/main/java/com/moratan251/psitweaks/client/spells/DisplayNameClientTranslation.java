package com.moratan251.psitweaks.client.spells;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

/**
 * The client's own translations for Selector: Display Name, when the caster plays on this client in the language it
 * has loaded. Called directly instead of by reflection: production 1.20.1 names these methods by their SRG names, so
 * looking them up by their mapped names finds nothing there.
 */
public final class DisplayNameClientTranslation {
    private DisplayNameClientTranslation() {
    }

    /** {@code key} with {@code args} in the client's language, or null when that is not {@code language} or lacks it. */
    @Nullable
    public static String translate(String language, String key, Object[] args) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getLanguageManager() == null) {
            return null;
        }
        String selected = minecraft.getLanguageManager().getSelected();
        if (selected == null || !selected.toLowerCase(Locale.ROOT).equals(language) || !I18n.exists(key)) {
            return null;
        }
        return I18n.get(key, args);
    }
}
