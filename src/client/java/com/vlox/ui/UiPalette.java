package com.vlox.ui;

public final class UiPalette {
    public static final int INK = 0xD9F4F8FC;
    public static final int PANEL = 0xDDF6FAFF;
    public static final int PANEL_HOVER = 0xF2FFFFFF;
    public static final int OUTLINE = 0xB3AABACB;
    public static final int TEXT = 0xFF17283B;
    public static final int MUTED = 0xFF66788A;
    public static final int SHADOW = 0x3D12243A;

    private UiPalette() { }

    public static int accent() {
        return VloxUiConfig.accentColor();
    }
}
