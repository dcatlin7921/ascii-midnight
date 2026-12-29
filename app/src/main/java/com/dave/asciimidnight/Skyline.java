package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** Roofs, windows and silhouettes painted directly into terminal rows. */
final class Skyline {
    private static final int[] HUES = {0x46dcff, 0x7797ff, 0xf26eca, 0xffbb62, 0xafa4ff};
    private static final String SKY = ".,'.+.:.*'";
    private static final String RAIN = "01  +. 10  :";
    private static final String WINDOWS = "..:i:+=H#o";

    void sky(AsciiFrame out, Scene s, float flash) {
        int area = out.cols * out.rows;
        for (int i = 0; i < area / 39; i++) {
            int n = i * 479 + 19;
            int x = (int)(noise(n) * out.cols);
            int y = (int)(noise(n + 1) * out.rows * .71f);
            float a = .46f + .36f * sin(s.seconds * TAU / 5 + i * 10.4) + .18f * flash;
            out.put(x, y, SKY.charAt(i % SKY.length()), light(i % 4 == 0 ? 0xffd48f : 0x95c5ff, a));
        }
        for (int i = 0; i < out.cols / 6; i++) {
            int x = (int)(out.cols * noise(i + 9));
            int y = (int)(((s.seconds * (i % 3 + 1) / 40 + noise(i + 60)) % 1) * out.rows);
            for (int j = 0; j < 6; j++) {
                char ch = RAIN.charAt((i + j * 7) % RAIN.length());
                if (ch != ' ') out.put(x, y - j, ch, light(0x7187ff, .33f - j * .052f));
            }
        }
    }

    void buildings(AsciiFrame out, Scene s) {
        for (int layer = 0; layer < 2; layer++) {
            for (int x = -1, index = 0; x < out.cols; index++) {
                int seed = 71 + layer * 302 + index * 163;
                int w = layer == 0 ? 4 + (int)(4 * noise(seed)) : 6 + (int)(6 * noise(seed));
                float distance = Math.abs(x + .5f * w - s.center) / s.center;
                int y = Math.round(out.rows * (.56f + .13f * layer + .116f * noise(seed + 1)));
                if (distance > .71f && layer == 0) y -= 7;
                int hue = HUES[seed % HUES.length];
                block(out, x, y, w, seed, hue, layer, s.seconds);
                x += w;
            }
        }
    }

    private void block(AsciiFrame out, int left, int roof, int width, int seed, int hue, int layer, float time) {
        int cx = left + width / 2;
        float alpha = layer == 0 ? .77f : .61f;
        int edge = light(hue, alpha);
        if (seed % 3 != 0 && width > 4) {
            int mast = (seed % 4) + 3;
            for (int i = 2; i < mast; i++) out.put(cx, roof - i, '|', edge);
            out.put(cx, roof - mast, '*', light(0xff6164, .67f + .33f * cos(time * TAU / 2 + seed)));
            out.center(cx, roof - 1, "/^\\", edge);
        }
        for (int j = 0; j < out.rows - roof; j++) {
            float fade = sat((out.rows - roof - j) / (out.rows * .23f));
            for (int k = 0; k < width; k++) {
                boolean side = k == 0 || k == width - 1;
                int n = seed + j * 277 + k * 97;
                float value = noise(n);
                char c;
                int rgb;
                if (j == 0) {
                    c = side ? '+' : '-';
                    rgb = edge;
                } else if (side) {
                    c = j % 6 == 0 ? '+' : '|';
                    rgb = light(hue, .35f);
                } else if (j % 6 == 0) {
                    c = '=';
                    rgb = light(hue, .32f);
                } else if (value < .48f) {
                    c = ' ';
                    rgb = 0;
                } else {
                    c = WINDOWS.charAt((int)(noise(n + 1) * 115) % WINDOWS.length());
                    float a = alpha * (.72f + .21f * sin(n + time * TAU / 8));
                    rgb = light(value > .85f ? 0xffbd6d : hue, a);
                }
                out.put(left + k, roof + j, c, light(rgb, fade));
            }
        }
    }
}
