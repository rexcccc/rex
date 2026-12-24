package com.jurassicpay;

/**
 * Jurassic Park / InGen Visitor Center color palette.
 */
public final class Theme {
    private Theme() {}

    public static final int OBSIDIAN_BG     = 0xD614110F; // translucent volcanic dark
    public static final int OBSIDIAN_SOLID  = 0xFF14110F;
    public static final int PANEL_DARK      = 0xE61E1915;
    public static final int AMBER_GOLD      = 0xFFF5A623;
    public static final int AMBER_SOFT      = 0xFFFFD460;
    public static final int INGEN_RED       = 0xFFD92B2B;
    public static final int INGEN_RED_DARK  = 0xFF7A1818;
    public static final int JUNGLE_GREEN    = 0xFF2ECC71;
    public static final int CREAM_TEXT      = 0xFFF4E8C1;
    public static final int MUTED_STONE     = 0xFFA69882;
    public static final int BORDER_DARK     = 0xFF3A3129;

    public static int withAlpha(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
