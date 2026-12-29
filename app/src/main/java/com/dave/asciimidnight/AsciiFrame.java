package com.dave.asciimidnight;

import java.util.Arrays;

/** The entire picture, before color or fonts. A blank cell occludes whatever was behind it. */
final class AsciiFrame {
    static final float ASPECT = 1.5f;
    final int width, height, cols, rows;
    final float pitch;
    final char[] text;
    final int[] rgb;
    // One right-aligned run of text may use a larger font on wide displays.
    int clockStart, clockEnd;
    final float clockScale;

    AsciiFrame(int w, int h) {
        width = w;
        height = h;
        // One central column for the mast. Keep roughly the same letter size when unfolding.
        cols = Math.min(321, Math.max(55, Math.round(w * 122f / h) | 1));
        pitch = (float)w / cols;
        rows = Math.max(1, Math.min(185, (int)(h / (pitch * ASPECT))));
        clockScale = Math.min(2.2f, Math.max(1.1f, 1.4f * (float)Math.sqrt((double)w / h)));
        text = new char[rows * cols];
        rgb = new int[text.length];
    }

    void clear() { Arrays.fill(text, ' '); }

    void put(int x, int y, char ch, int color) {
        if (x < 0 || x >= cols || y < 0 || y >= rows) return;
        int i = y * cols + x;
        text[i] = ch;
        rgb[i] = color;
    }

    void write(int x, int y, String line, int color) {
        for (int i = 0; i < line.length(); i++) put(x + i, y, line.charAt(i), color);
    }

    void center(int x, int y, String line, int color) {
        write(x - line.length() / 2, y, line, color);
    }

    @Override public String toString() {
        StringBuilder result = new StringBuilder(text.length + rows);
        for (int row = 0; row < rows; row++) result.append(text, row * cols, cols).append('\n');
        return result.toString();
    }
}
