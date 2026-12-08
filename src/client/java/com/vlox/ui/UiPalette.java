package com.vlox.ui;

public final class UiPalette {
    public static final int INK = 0xE90A111D;
    public static final int PANEL = 0xE9162232;
    public static final int PANEL_HOVER = 0xF0253549;
    public static final int OUTLINE = 0xB84A6079;
    public static final int TEXT = 0xFFF2F6FC;
    public static final int MUTED = 0xFF9EADC0;
    public static final int SHADOW = 0x66000000;

    private UiPalette() { }

    public static int accent() {
        return VloxUiConfig.accentColor();
    }
}
