package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** Layers of city lights. The silhouettes stay fixed while the windows twinkle. */
final class Skyline {
    private static final int[] LIGHTS = {0x56dcff, 0x5697ff, 0xf079c7, 0xffbd76, 0xceb7ff};
    private static final String RAIN = "010 *+% 01 *| : #";
    private int w, h;
    private float u;

    void resize(int width, int height, float unit) {
        w = width;
        h = height;
        u = unit;
    }

    void sky(Sprites b, Scene s, float flash) {
        float t = s.seconds;
        b.gradient(0, 0, w, h * .42f, 0x020411, 0x0e1741);
        b.gradient(0, h * .42f, w, h * .29f, 0x0e1741, 0x703367);
        b.gradient(0, h * .71f, w, h * .29f, 0x703367, 0x050817);
        b.glow(w * .13f, h * .54f, w * .95f, h * .72f, 0x1a65bd, .44f);
        b.glow(w * .80f, h * .59f, w, h * .55f, 0xb52177, .48f);
        b.glow(w * .53f, h * .69f, w, h * .43f, 0xff854e, .74f);
        for (int i = 1; i <= 240; i++) {
            float x = w * noise(61 * i), y = h * .66f * noise(234 * i);
            float flicker = .58f + .36f * sin(t * TAU / 5 + i * 10.4);
            int rgb = i % 3 == 0 ? 0xffdda7 : 0x96bfff;
            if (i % 11 == 0) {
                b.star(x, y, (5 + 8 * flicker) * u, rgb, flicker);
                b.glow(x, y, u * 18, u * 18, rgb, flicker * .35f);
            } else if (i % 5 == 0) b.glyph(x, y, u * 5, '+', rgb, flicker);
            else b.dot(x, y, u * (1 + noise(i) * 1.6f), rgb, flicker);
        }
        // Faint falling type is a nod to the ASCII Spruce backdrop.
        for (int i = 0; i < 15; i++) {
            float x = w * (.02f + .96f * noise(i + 55));
            float y = ((t * (1 + i % 3) / 40 + noise(203 + i)) % 1) * h * .86f;
            for (int j = 0; j < 10; j++)
                b.glyph(x, y - j * u * 9, u * 6.8f, RAIN.charAt((i * 17 + j * 31) % RAIN.length()),
                        i % 2 == 0 ? 0x6dafff : 0xe796ff, (10 - j) * .016f);
        }
        for (int i = 0; i < 4; i++) {
            float sign = i % 2 == 0 ? -1 : 1;
            float x = s.x + sign * (i < 2 ? w * .4f : w * .22f);
            float end = s.x + sign * w * (.13f + .36f * sin(t * TAU / 16 + i));
            int hue = i % 2 == 0 ? 0x83cbff : 0xfbacff;
            for (int j = 1; j <= 3; j++)
                b.trail(x, h * .76f, end, h * .13f, u * j * 7, hue, .047f + flash * .07f, 0);
        }
    }

    void buildings(Sprites b, Scene s) {
        // Fine-grained distant blocks, then larger towers framing the foreground.
        for (int depth = 0; depth < 3; depth++) {
            int count = Math.min(48, (int)(w / (u * (18 + depth * 18))) + 1);
            float span = (float)w / count;
            for (int i = 0; i <= count; i++) {
                int seed = i * 257 + depth * 4099 + 19;
                float x = span * (i - .5f);
                float roof = h * (.54f + .087f * depth + noise(seed) * .15f);
                float width = span * (.80f + .34f * noise(seed + 5));
                if (depth == 1 && (i == 1 || i == count - 1))
                    roof = h * (i == 1 ? .50f : .445f);
                block(b, x, roof, width, seed, depth, s.seconds);
            }
        }
        b.glow(w * .14f, h * .72f, w * .54f, h * .3f, 0x1d98fd, .14f);
        b.glow(w * .9f, h * .7f, w * .6f, h * .4f, 0xff469b, .15f);
        b.glow(w * .5f, h * 1.05f, w * 2.5f, h * .58f, 0x010313, .95f);
    }

    private void block(Sprites b, float x, float y, float width, int seed, int depth, float t) {
        int light = LIGHTS[seed % LIGHTS.length];
        int edge = depth == 0 ? 0x2c2a52 : depth == 1 ? 0x121e40 : 0x0a1126;
        int dark = depth == 0 ? 0x191934 : 0x040719;
        float top = y, cx = x + width * .52f;
        if ((seed % 4 != 1 && depth > 0) || seed % 3 == 0) {
            float crown = width * (.35f + .48f * noise(seed + 82));
            for (int i = 0; i < 3; i++) {
                float pad = width * (.13f + .097f * i);
                top -= crown * .33f;
                b.rect(x + pad, top, width - 2 * pad, crown * .34f, dark, 1);
                b.rect(x + pad, top, width - 2 * pad, u * 1.4f, light, .71f);
            }
            b.line(cx, top, cx, top - crown * 1.42f, u, edge, 1);
            b.line(cx, top, cx, top - crown, u * 1.8f, light, .70f);
            float blink = .65f + .35f * sin(t * TAU / 2 + seed);
            b.glow(cx, top - crown * 1.42f, u * 14, u * 14, 0xff243b, blink);
            b.dot(cx, top - crown * 1.42f, u * 2.6f, 0xff926e, blink);
        }
        b.gradient(x, y, width, h - y, edge, 0x02040e);
        b.rect(x + width * .72f, y, width * .28f, h - y, dark, .86f);
        b.rect(x, y, width, u, light, .46f);
        b.trail(x + .72f * width, y, x + .72f * width, h * .96f, u, light, .74f, 0);
        if (depth == 1) b.trail(x + u, y, x + u, h * .95f, u * 1.75f, light, .65f, 0);
        int cols = depth == 0 ? 3 : 5;
        float row = u * (6.8f + depth * 2.7f);
        for (int j = 1; j <= 32 && y + row * j < h; j++) {
            float py = y + row * j;
            float dim = sat((h - py) / (h * .29f)) * (depth == 0 ? .47f : .88f);
            for (int k = 0; k < cols; k++) {
                int n = seed + j * 277 + k * 97;
                float a = noise(n);
                if (a < .48f) continue;
                float px = x + width * ((k + .55f) / (cols + .25f));
                int rgb = a > .93f ? 0xffdb99 : light;
                float br = dim * (.1f + .74f * a + .14f * sin(n + t * TAU / 8));
                if (depth > 0 && k == 0 && seed % 3 == 0)
                    b.glyph(px, py, u * 7.5f, (j & 1) == 0 ? '1' : '0', rgb, br);
                else b.rect(px, py, width / cols * .5f, row * .38f, rgb, br);
            }
        }
    }
}
