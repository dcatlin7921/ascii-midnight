package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** Analytic particle motion keeps the show in sync through sleep and fold transitions. */
final class Fireworks {
    private static final int[] COLORS = {0xffb334, 0x33eefe, 0xff4474, 0xa066ff, 0xffd15c, 0x3cffba};
    private static final String FLAKES = "*+*+.%01";
    private final long[] tapTime = new long[5];
    private final float[] tapX = new float[5], tapY = new float[5];
    private int next;

    void tap(float x, float y, long now) {
        tapX[next] = sat(x);
        tapY[next] = sat(y);
        tapTime[next] = now;
        next = (next + 1) % tapTime.length;
    }

    void sky(Sprites b, Scene s, long now) {
        float sec = s.clock.seconds;
        for (int i = 0; i < 19; i++) {
            float start = i < 2 ? i * .22f : i * .63f - .12f;
            float age = sec - start;
            if (age < -1.15f || age > 2.65f) continue;
            float side = (i & 1) == 0 ? -1 : 1;
            float x = .5f + side * (.22f + .18f * noise(i * 91 + 2));
            float y = .096f + .24f * noise(i * 37 + 1);
            if (i == 0) { x = .24f; y = .18f; }
            if (i == 1) { x = .772f; y = .218f; }
            if (i == 2 || i == 10) { x = .47f; y = .132f; }
            burst(b, s, x, y, age, i, i < 2 ? 1 : .6f + noise(97 + i) * .48f);
        }

        // Distant rockets between main shows. Fade out before each big drop.
        if (sec > 12 || sec < -2) {
            float age = (s.seconds % 4) - 1.15f;
            int i = (int)(s.seconds * .25f);
            float fade = sec > 0 ? sat(sec - 12) : sat((-sec - 2) * .5f);
            if (fade > .05f) burst(b, s, (i & 1) == 0 ? .12f : .88f,
                    .185f + .245f * noise(i + 34), age, i, .57f * fade);
        }

        for (int i = 0; i < tapTime.length; i++) {
            long ms = now - tapTime[i];
            if (ms < 0 || ms > 2650 || tapTime[i] == 0) continue;
            float px = tapX[i], py = Math.min(.49f, Math.max(.055f, tapY[i]));
            if (Math.abs(px - .5f) * s.width < s.radius && py > .19f) py = .163f;
            burst(b, s, px, py, ms * .001f, i + 19, .89f);
        }
    }

    private void burst(Sprites b, Scene s, float x, float y, float age, int n, float scale) {
        int accent = COLORS[n % COLORS.length];
        float cx = x * s.width, cy = y * s.height;
        float u = s.unit * scale, radius = 161 * u;
        if (age < 0) {
            float k = -age / 1.15f;
            float tx = cx + k * (s.x - cx) * .35f;
            float ty = cy + k * (.5f + .5f * k) * (s.height * .84f - cy);
            b.trail(tx, ty, tx + (s.x - cx) * .051f, ty + u * 90, u * 1.55f, 0xffda89, 1, 0);
            b.glow(tx, ty, 24 * u, 24 * u, 0xf7893d, .96f);
            b.dot(tx, ty, u * 4, 0xfff8d9, 1);
            return;
        }
        float fade = sat(1 - age / 2.6f);
        float boom = sat(1 - age * 3.3f);
        float spread = (1 - (float)Math.exp(-age * 1.74)) * radius;
        // Each comet leaves a curved trail along its earlier ballistic positions.
        float lag = Math.max(0, age - .44f);
        float mid = (lag + age) * .5f;
        float arc = (1 - (float)Math.exp(-mid * 1.74)) * radius;
        float tail = (1 - (float)Math.exp(-lag * 1.74)) * radius;
        float faint = Math.max(0, age - .78f);
        float ember = (1 - (float)Math.exp(-faint * 1.74)) * radius;
        float gravity = u * 29;
        b.glow(cx, cy, radius * 3, radius * 3, accent, .37f * fade);
        b.glow(cx, cy, radius * 1.7f, radius * 1.7f, 0xfff4ca, .81f * boom);
        b.star(cx, cy, radius * 1.24f, 0xffffd9, boom);
        int count = (n % 3 == 1) ? 92 : 118;
        for (int i = 0; i < count; i++) {
            int seed = 1951 * (n + 5) + 17 * i;
            float life = sat((1.2f + noise(seed + 1) * 1.4f - age) * 1.6f);
            if (life == 0) continue;
            float angle = 2.39996f * i + n * .77f;
            float distance = .70f + .34f * noise(seed);
            if (i % 3 == 0) distance *= .36f + .29f * noise(seed + 10);
            if (n % 3 == 1 && i % 2 == 0) distance = .98f;
            float dx = cos(angle) * distance, dy = sin(angle) * distance;
            float px = cx + spread * dx, py = cy + spread * dy + age * age * gravity;
            int rgb = i % 3 == 0 ? 0xffda99 : accent;
            float flicker = .81f + .19f * sin(28 * age + seed);
            float alpha = life * flicker;
            float ax = cx + arc * dx, ay = cy + arc * dy + mid * mid * gravity;
            float tx = cx + tail * dx, ty = cy + tail * dy + lag * lag * gravity;
            float width = u * (i % 3 == 0 ? 1.28f : 1.98f);
            b.trail(ax, ay, px, py, width, rgb, .62f * alpha, alpha);
            b.trail(tx, ty, ax, ay, width * .77f, rgb, .21f * alpha, .62f * alpha);
            if (age > .44f)
                b.trail(cx + ember * dx, cy + ember * dy + faint * faint * gravity,
                        tx, ty, width * .64f, rgb, 0, .26f * alpha);
            b.glow(px, py, 13 * u, 13 * u, rgb, .85f * alpha);
            if (i % 4 == 1)
                b.glyph(px, py, u * 6.5f, FLAKES.charAt(i % 8), 0xfff2d1, alpha);
            else b.dot(px, py, 3 * u, mix(rgb, 0xffffff, .59f), alpha);
            if (i % 12 == 0) b.star(px, py, 11 * u, 0xfff5ca, alpha);
            if (age > .23f && i % 2 == 0) {
                for (int j = 1; j <= 4; j++) {
                    float p = j * .19f;
                    float old = age - p * (age - lag);
                    float r = p < .5f ? spread + (arc - spread) * 2 * p
                            : arc + (tail - arc) * (2 * p - 1);
                    b.dot(cx + r * dx, cy + r * dy + old * old * gravity,
                            1.54f * u, 0xffd898, (1 - p) * alpha);
                }
            }
        }
    }

    void foreground(Sprites b, Scene s) {
        float t = s.clock.seconds;
        if (t < 0 || t > 17) return;
        float u = s.unit;
        for (int i = 1; i <= 235; i++) {
            float age = t - 7.8f * noise(i * 237);
            if (age < 0) continue;
            float px = s.width * noise(i * 177) + u * 29 * sin(age * 1.92f + i);
            float y = s.height * (age * (.099f + .12f * noise(i * 81)) - .06f);
            if (y > s.height || (y > s.landing && Math.abs(px - s.x) < u * 210)) continue;
            float d = u * (2.4f + noise(i * 92) * 3.9f);
            float a = (7 + noise(i) * 5) * age + i;
            int color = COLORS[i % COLORS.length];
            float opacity = sat((17 - t) * .5f) * sat((s.height - y) / (s.height * .26f));
            if (i % 3 == 0) b.glyph(px, y, d * 1.6f, FLAKES.charAt(i % 8), color, opacity);
            else b.line(px, y, px + d * cos(a), y + d * sin(a), d * .55f, color,
                    opacity * (.4f + .55f * Math.abs(cos(a * .67f))));
        }
    }
}
