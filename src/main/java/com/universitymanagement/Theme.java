package com.universitymanagement;

import java.awt.*;

public final class Theme {
    public static final Color BG = new Color(18, 19, 22);
    public static final Color PANEL = new Color(29, 30, 35);
    public static final Color PANEL_2 = new Color(38, 39, 45);
    public static final Color GOLD = new Color(218, 177, 82);
    public static final Color GOLD_DARK = new Color(164, 125, 43);
    public static final Color TEXT = new Color(242, 239, 230);
    public static final Color MUTED = new Color(166, 164, 157);
    public static final Color RED = new Color(190, 80, 75);
    private Theme() {}

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }
}
