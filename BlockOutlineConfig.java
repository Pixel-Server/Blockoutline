package com.blockoutline;

public class BlockOutlineConfig {
    public static boolean outlineEnabled = true;
    public static float width = 4.47f;           // 0.5 - 10
    public static String[] MODES = {"Static", "Rainbow", "Pulse"};
    public static int mode = 0;
    public static int color = 0xFFFF0000;         // ARGB (#ff000000 im Bild = Schwarz/Standard)
    public static boolean interpolateAlpha = false;
    public static boolean accurate = true;

    public static boolean overlayEnabled = false;
    public static int overlayColor = 0x40FF0000;

    public static boolean side = false;
    public static boolean showHiddenFoliage = true;
    public static boolean multiBlock = true;
    public static boolean showInSpectator = false;
}
