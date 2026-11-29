package com.moratan251.psitweaks.common.compat;

import java.awt.Color;
import java.lang.reflect.Field;
import javax.annotation.Nullable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLEnvironment;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ICADColorizer;
import vazkii.psi.common.item.component.ItemCADColorizer;
import vazkii.psi.common.item.component.ItemCADColorizerEmpty;
import vazkii.psi.common.item.component.ItemCADColorizerPsi;
import vazkii.psi.common.item.component.ItemCADColorizerRainbow;

/**
 * Spell colours on either side. Psi 1.20.1 computes them only on the client ({@code ICAD#getSpellColor} and
 * {@code ICADColorizer#getColor} are client-only), so a dedicated server works them out the same way from the colorizer.
 */
public final class PsiColors {
    /** Psi's colour for a CAD without a colorizer. */
    public static final int DEFAULT_SPELL_COLOR = 0x13C5FF;
    private static final int EMPTY_COLORIZER_COLOR = 0x080808;
    @Nullable
    private static final Field DYE_COLOR = dyeColorField();

    private PsiColors() {
    }

    /** The spell colour of {@code cad}; {@code time} is the game time in ticks, for the colorizers that shift. */
    public static int cadColor(ItemStack cad, long time) {
        if (!(cad.getItem() instanceof ICAD icad)) {
            return DEFAULT_SPELL_COLOR;
        }
        if (FMLEnvironment.dist.isClient()) {
            return icad.getSpellColor(cad);
        }
        ItemStack dye = icad.getComponentInSlot(cad, EnumCADComponent.DYE);
        return !dye.isEmpty() && dye.getItem() instanceof ICADColorizer ? colorizerColor(dye, time) : DEFAULT_SPELL_COLOR;
    }

    /** The colour of a colorizer; {@code time} is the game time in ticks. */
    public static int colorizerColor(ItemStack colorizer, long time) {
        if (!(colorizer.getItem() instanceof ICADColorizer item)) {
            return DEFAULT_SPELL_COLOR;
        }
        if (FMLEnvironment.dist.isClient()) {
            return item.getColor(colorizer);
        }
        if (item instanceof ItemCADColorizerEmpty) {
            return EMPTY_COLORIZER_COLOR;
        }
        if (item instanceof ItemCADColorizerRainbow) {
            return Color.HSBtoRGB(time * 0.005F, 1.0F, 1.0F);
        }
        if (item instanceof ItemCADColorizerPsi) {
            float w = (float) (Math.sin(time * 0.4) * 0.5 + 0.5) * 0.1F;
            float r = (float) (Math.sin(time * 0.1) * 0.5 + 0.5) * 0.5F + 0.25F + w;
            float g = 0.5F + w;
            return new Color((int) (r * 255.0F), (int) (g * 255.0F), 255).getRGB();
        }
        if (item instanceof ItemCADColorizer && DYE_COLOR != null) {
            try {
                return ((DyeColor) DYE_COLOR.get(item)).getTextColor();
            } catch (IllegalAccessException e) {
                return DEFAULT_SPELL_COLOR;
            }
        }
        return DEFAULT_SPELL_COLOR;
    }

    @Nullable
    private static Field dyeColorField() {
        try {
            Field field = ItemCADColorizer.class.getDeclaredField("color");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
