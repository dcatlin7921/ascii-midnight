package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** An illuminated art-deco tower with a seven-row lamp matrix. */
final class Marquee {
    private static final int GOLD = 0xffbc56, PEARL = 0xffefba, NIGHT = 0x080922;
    private static final int[][] FONT = {
            {14, 17, 17, 17, 17, 17, 14}, {4, 12, 4, 4, 4, 4, 14},
            {14, 17, 1, 2, 4, 8, 31}, {30, 1, 1, 14, 1, 1, 30},
            {2, 6, 10, 18, 31, 2, 2}, {31, 16, 16, 30, 1, 1, 30},
            {14, 16, 16, 30, 17, 17, 14}, {31, 1, 2, 4, 8, 8, 8},
            {14, 17, 17, 14, 17, 17, 14}, {14, 17, 17, 15, 1, 1, 14}
    };

    void tower(Sprites b, Scene s) {
        float x = s.x, u = s.unit, top = s.height * .082f, base = s.landing;
        float pole = 8 * u;
        b.rect(x - pole, top, 2 * pole, base - top, 0x14152c, 1);
        for (int i = -1; i <= 1; i++) {
            float px = x + i * pole;
            b.line(px, top, px, base, (i == 0 ? 3 : 2) * u, GOLD, i == 0 ? .35f : .86f);
        }
        int count = Math.round((base - top) / (u * 17));
        for (int i = 0; i < count; i++) {
            float a = top + i * (base - top) / count, dz = (base - top) / count;
            float lit = .5f + .5f * sin(s.seconds * TAU / 2 - i * .51f);
            b.line(x - pole, a, x + pole, a + dz, u * 1.1f, GOLD, .63f);
            b.line(x + pole, a, x - pole, a + dz, u, GOLD, .58f);
            b.dot(x, a + dz / 2, 3.3f * u, PEARL, .4f + .6f * lit);
            b.glow(x, a, 32 * u, 30 * u, GOLD, .26f * lit);
        }
        for (int i = 0; i < 3; i++) {
            float w = (18 + 7 * i) * u;
            b.rect(x - w, top + u * (i * 5), w * 2, u * 2, GOLD, .9f);
        }
        b.glow(x, top, u * 102, u * 102, 0xff9432, .85f);
        b.star(x, top, u * 53, 0xfff4c8, 1);
        b.dot(x, top, u * 7, 0xffffff, 1);

        // Setbacks and ribs on the building under the clock.
        for (int i = 0; i < 4; i++) {
            float w = (102 + i * 22) * u, roof = base + (77 + i * 35) * u;
            b.gradient(x - w, roof, 2 * w, s.height - roof, 0x1c2240, 0x03030b);
            b.rect(x - w, roof, w * 2, 2 * u, GOLD, .72f);
        }
        for (int k = -12; k <= 12; k++) {
            float px = x + 13.4f * k * u, roof = base + (135 + Math.abs(k) * 5) * u;
            b.trail(px, roof, px, s.height, u * (k % 3 == 0 ? 3 : 1.5f), 0xffac57, .71f, 0);
            for (int i = 2; i < 23; i++) {
                float py = roof + i * u * 10;
                if (py > s.height) break;
                b.rect(px - 9 * u, py, u * 5, u * 6, k % 2 == 0 ? 0x6d99ff : 0xffc076,
                        noise(371 * k + i) * .52f * sat((s.height - py) / (u * 169)));
            }
        }
        for (int i = -9; i <= 9; i++) {
            float px = x + i * 17 * u;
            float py = base - (9 - Math.abs(i)) * 3 * u + 13 * u;
            b.rect(px - u * 10, py, u * 20, u * 55, NIGHT, 1);
            b.rect(px - u * 9, py, u * 18, u * 2, GOLD, .85f);
            b.rect(px - u, py, 2 * u, 42 * u, GOLD, .61f);
        }
    }

    void board(Sprites b, Scene s, float flash) {
        float u = s.unit, x = s.x, y = s.landing + 17 * u;
        float w = 197 * u, h = 148 * u;
        boolean counting = s.clock.countdown != 0;
        float beat = counting ? sat(1 - (s.clock.countdown + s.clock.seconds) * 3) : 0;
        for (int side = -1; side <= 1; side += 2) {
            for (int j = 0; j < 3; j++) {
                float xx = x + side * (w + 6 * u + u * j * 6), step = (16 + j * 12) * u;
                b.rect(xx - u * 3, y + step, u * 6, h - 2 * step, 0x140c23, 1);
                b.line(xx, y + step, xx, y + h - step, 2 * u, GOLD, .87f);
            }
        }
        b.rect(x - w, y, 2 * w, h, 0x060818, 1);
        b.glow(x, y + h * .59f, 2 * w, h * 1.1f, counting ? 0x1067c2 : 0xcb3621, .27f);
        for (int j = 0; j < 2; j++) {
            float pad = j * u * 8, a = x - w + pad, z = x + w - pad;
            float top = y + pad, bottom = y + h - pad;
            float thickness = (j == 0 ? 2.2f : 1) * u;
            b.line(a, top, z, top, thickness, GOLD, .9f);
            b.line(a, bottom, z, bottom, thickness, GOLD, .9f);
            b.line(a, top, a, bottom, thickness, GOLD, .9f);
            b.line(z, top, z, bottom, thickness, GOLD, .9f);
        }
        for (int i = -21; i <= 21; i++) {
            float px = x + i * u * 9;
            float a = .74f + .23f * cos(i * 1.7 - s.seconds * TAU);
            b.dot(px, y + 4 * u, 3.4f * u, PEARL, a);
            b.dot(px, y + h - 4 * u, 3.4f * u, PEARL, a);
        }
        b.label(x, y + u * 29, u * 15, u * 16,
                counting ? "COUNTDOWN" : "HAPPY NEW YEAR", PEARL, 1);
        for (int side = -1; side <= 1; side += 2) {
            float px = x + side * 141 * u;
            b.star(px, y + u * 29, u * 18, GOLD, 1);
            b.line(px + side * 12 * u, y + u * 29, px + side * 31 * u, y + u * 29, u, GOLD, 1);
        }
        int number = counting ? s.clock.countdown : s.clock.year, digits = counting ? 2 : 4;
        float step = u * 12.5f, cy = y + 89 * u;
        for (int i = 0; i < digits; i++) {
            float dx = x + (digits - 1 - i * 2) * 3.32f * step;
            digit(b, dx, cy, number % 10, step, counting, flash + beat);
            number /= 10;
        }
        if (counting) {
            for (int i = 0; i < 3; i++) {
                float a = .24f + .76f * sat(beat * 1.3f - i * .12f);
                float dx = (95 + 22 * i) * u;
                b.glyph(x - dx, cy, 29 * u, '>', GOLD, a);
                b.glyph(x + dx, cy, 29 * u, '<', GOLD, a);
            }
        }
        b.glow(x, y, 2 * w, 33 * u, GOLD, .42f + flash * .56f);
    }

    private void digit(Sprites b, float x, float y, int value, float step, boolean cool, float flash) {
        for (int row = 0; row < 7; row++) {
            int mask = FONT[value][row];
            for (int k = 0; k < 5; k++) {
                float px = x + step * (k - 2), py = y + step * (row - 3);
                if ((mask & (16 >> k)) == 0) {
                    b.dot(px, py, step * .48f, 0x574566, .29f);
                    continue;
                }
                int c = cool ? 0x22dfff : 0xff962b;
                b.glow(px, py, step * 3, step * 3, c, .78f);
                b.dot(px, py, step * .93f, cool ? 0xabffff : 0xffe087, 1);
                b.dot(px, py - step * .05f, step * (.59f + flash * .26f), 0xfffff1, 1);
            }
        }
    }
}
