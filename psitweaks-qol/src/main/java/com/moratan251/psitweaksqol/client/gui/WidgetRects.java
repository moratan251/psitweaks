package com.moratan251.psitweaksqol.client.gui;

import net.minecraft.client.gui.components.AbstractWidget;

/** Minecraft 1.20.1 has no {@code AbstractWidget#setRectangle}; sets the same four values one by one. */
public final class WidgetRects {
    private WidgetRects() {
    }

    public static void set(AbstractWidget widget, int width, int height, int x, int y) {
        widget.setWidth(width);
        widget.setHeight(height);
        widget.setX(x);
        widget.setY(y);
    }
}
