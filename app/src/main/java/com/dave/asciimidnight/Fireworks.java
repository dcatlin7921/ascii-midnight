package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** Each rocket is a set of curved trails sampled in character cells. */
final class Fireworks {
    private static final int[] COLORS = {0xffb638, 0x37efff, 0xff5784, 0xba81ff, 0xffcf52, 0x45ffb7};
    private static final int[] BELLS = {0xffbb33, 0xffefaf, 0xff8244, 0xffda5c};
    private static final float ORBIT_TIME = 2.4f;
    private static final String SPARKS = "*+x+*'o.";
    private static final String CONFETTI = "+*/%,\\'10";
    private final long[] times = new long[5];
    private final float[] tapX = new float[5], tapY = new float[5];
    private int next;
    private long orbitStart = -1;
    private float burstY;

    void tap(float x, float y, long now, boolean pair) {
        if (pair) {
            orbitStart = now;
            burstY = -1;
            return;
        }
        tapX[next] = sat(x);
        tapY[next] = sat(y);
        times[next] = now;
        next = (next + 1) % times.length;
    }

    void sky(AsciiFrame out, Scene s, long now) {
        float sec = s.clock.seconds;
        if (s.clock.midnight || s.clock.beforeMidnight) {
            // A matched pair of golden shells on each of the twelve strokes of midnight.
            for (int bell = 0; bell < 12; bell++) {
                float age = sec - bell;
                if (age < -1.15f || age > 2.45f) continue;
                float x = .13f + .23f * noise(134 + bell);
                float y = .13f + .15f * noise(31 + bell * 3);
                int ink = BELLS[bell % BELLS.length];
                for (int side = 0; side < 2; side++)
                    burst(out, side == 0 ? x : 1 - x, y, age, bell + side * 12, 1.03f, ink);
            }
        } else {
            minuteBursts(out, sec);
        }
        if (!s.clock.midnight && (sec > 12 || sec < -2)) {
            float age = (s.seconds % 4) - 1.15f;
            int i = (int)(s.seconds * .25f);
            if (age < 2.45f) burst(out, (i & 1) == 0 ? .16f : .84f,
                    .166f + .246f * noise(i + 34), age, i, .68f, COLORS[i % COLORS.length]);
        }
        for (int i = 0; i < times.length; i++) {
            long ms = now - times[i];
            if (ms < 0 || ms > 2450 || times[i] == 0) continue;
            float px = tapX[i], py = Math.min(.46f, Math.max(.062f, tapY[i]));
            if (Math.abs(px - .5f) * out.cols < s.radius && py > .18f) py = .155f;
            burst(out, px, py, ms * .001f, i + 19, .87f, COLORS[(i + 19) % COLORS.length]);
        }
    }

    private void minuteBursts(AsciiFrame out, float sec) {
        for (int i = 0; i < 17; i++) {
            float start = i < 2 ? i * .17f : i * .68f - .03f;
            float age = sec - start;
            if (age < -1.15f || age > 2.45f) continue;
            float side = (i & 1) == 0 ? -1 : 1;
            float x = .5f + side * (.21f + .15f * noise(i * 91 + 2));
            float y = .127f + .218f * noise(i * 37 + 1);
            if (i == 0) { x = .237f; y = .167f; }
            if (i == 1) { x = .78f; y = .217f; }
            if (i == 2 || i == 10) { x = .45f; y = .139f; }
            burst(out, x, y, age, i, i < 2 ? 1 : .62f + noise(97 + i) * .44f, COLORS[i % COLORS.length]);
        }
    }

    // Two comet tails wrap behind and in front of the moving ball, then burst on either side.
    void orbit(AsciiFrame out, Scene s, float cy, long elapsed, boolean front) {
        if (orbitStart < 0) return;
        float age = (elapsed - orbitStart) / 1000f;
        if (age < 0 || age > ORBIT_TIME + 2.45f) return;
        for (int side = 0; side < 2; side++) {
            int accent = COLORS[side];
            if (!front && age >= ORBIT_TIME) {
                float x = (s.center + (side == 0 ? 1 : -1) * s.radius * 1.1f) / out.cols;
                if (burstY < 0) burstY = (cy - .8f * s.radius / AsciiFrame.ASPECT) / out.rows;
                burst(out, x, burstY, age - ORBIT_TIME, 30 + side, .92f, accent);
            }
            for (int i = 40; i >= 0; i--) {
                float t = (age - i * .012f) / ORBIT_TIME;
                if (t < 0 || t > 1) continue;
                float a = (2 * t + side * .5f) * TAU;
                float depth = sin(a);
                if ((depth >= 0) != front) continue;
                float dy = .8f - 1.6f * t + .3f * depth;
                int x = s.center + Math.round(1.1f * s.radius * cos(a));
                int y = Math.round(cy + dy * s.radius / AsciiFrame.ASPECT);
                if (front && i < 23) {
                    out.put(x, y - 1, ' ', 0);
                    out.put(x, y + 1, ' ', 0);
                }
                char mark = i == 0 ? '*' : i < 5 ? '@' : i < 12 ? 'o' : i < 24 ? '+' : ':';
                out.put(x, y, mark, i == 0 ? 0xfffdec : light(accent, 1 - i / 48f));
            }
        }
    }

    private void burst(AsciiFrame out, float x, float y, float age, int n, float scale, int accent) {
        float cx = x * out.cols, cy = y * out.rows;
        float r = Math.min(19, out.cols * .287f) * scale;
        if (age < 0) {
            for (int i = 0; i < 6; i++) {
                float k = (-age + i * .022f) / 1.15f;
                int px = Math.round(cx + k * (out.cols * .5f - cx) * .35f);
                int py = Math.round(cy + k * (.5f + .5f * k) * (out.rows * .81f - cy));
                out.put(px, py, i == 0 ? '^' : i == 1 ? '|' : ':', light(0xffcf73, 1 - i * .15f));
            }
            return;
        }
        int count = Math.round(27 * scale);
        for (int j = 5; j >= 0; j--) {
            float a = age - .09f * j;
            if (a < 0) continue;
            float spread = (1 - (float)Math.exp(-a * 1.85)) * r;
            for (int i = 0; i < count; i++) {
                int seed = (n + 3) * 1801 + i * 113;
                float fade = sat((1.37f + noise(seed + 3) - age) * 1.85f);
                if (fade <= .04f) continue;
                float angle = i * TAU / count + n * .73f;
                float distance = spread * (.75f + .33f * noise(seed));
                if (i % 4 == 3) distance *= .63f;
                float dx = cos(angle), dy = sin(angle);
                int px = Math.round(cx + distance * dx);
                int py = Math.round(cy + (distance * dy + a * a * r * .202f) / AsciiFrame.ASPECT);
                int color = (i % 4 == 3) ? 0xffdf8f : accent;
                char ch;
                if (j == 0) {
                    ch = SPARKS.charAt((i + n) % SPARKS.length());
                    color = mix(color, 0xffffff, .48f);
                } else if (j >= 3 || age > .98f) ch = (j & 1) == 0 ? '.' : '\'';
                else if (Math.abs(dx) < .34f) ch = '|';
                else if (Math.abs(dy) < .32f) ch = '-';
                else ch = dx * dy > 0 ? '\\' : '/';
                out.put(px, py, ch, light(color, (1 - .14f * j) * fade));
            }
        }
        if (age < .7f) out.put(Math.round(cx), Math.round(cy), '*', light(0xfff6c8, 1 - age));
    }

    void confetti(AsciiFrame out, Scene s) {
        float t = s.clock.seconds;
        if (t < 0 || t > 17) return;
        for (int i = 1; i <= out.cols * 2; i++) {
            float a = t - 7.8f * noise(i * 237);
            if (a < 0) continue;
            int x = Math.round(out.cols * noise(i * 177) + 3 * sin(a * 1.92f + i));
            int y = Math.round(out.rows * (a * (.099f + .12f * noise(i * 81)) - .06f));
            if (y > s.landing) continue;
            int[] palette = s.clock.midnight ? BELLS : COLORS;
            out.put(x, y, CONFETTI.charAt((i + (int)(a * 3)) % CONFETTI.length()),
                    light(palette[i % palette.length], sat((17 - t) * .5f) * .73f));
        }
    }
}
