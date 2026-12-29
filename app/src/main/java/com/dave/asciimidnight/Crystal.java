package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** Sample the lit hemisphere once per terminal cell. Both density and color carry depth. */
final class Crystal {
    private static final String SHADE = " .:;~-=+ox*%#8@";
    private static final int[] HUES = {
            0x49ffff, 0x29dcff, 0x5295ff, 0xac79ff, 0xff60bd, 0xff7693, 0xffcb54
    };

    void draw(AsciiFrame out, int cx, float cy, float radius, float t, float flash, float gold) {
        float spin = t * TAU / 16;
        float tilt = .27f * sin(t * TAU / 20);
        float ct = cos(tilt), st = sin(tilt);
        int extent = (int)Math.ceil(radius);
        for (int row = (int)(cy - radius / AsciiFrame.ASPECT); row <= cy + radius / AsciiFrame.ASPECT; row++) {
            float y = (row - cy) * AsciiFrame.ASPECT / radius;
            if (Math.abs(y) > 1) continue;
            for (int i = -extent; i <= extent; i++) {
                float x = i / radius;
                float d = 1 - x * x - y * y;
                if (d < 0) continue;
                float z = (float)Math.sqrt(d);
                // Rotate a lattice of diamonds around the axis of the ball.
                float lat = (float)Math.asin(Math.min(1, Math.max(-1, y * ct + z * st)));
                float lon = (float)Math.atan2(x, z * ct - y * st) + spin;
                float u = 8 * lon / TAU, v = 11 * lat / TAU;
                float p = wave(u + v), q = wave(u - v);
                float ridge = Math.max(p, q);
                float shine = sat((ridge - .65f) * 3.4f);
                float cut = .47f * p + .53f * q;
                float light = sat(-.48f * x - .6f * y + .62f * z);
                float glint = light * light;
                glint *= glint;
                glint *= glint;
                float fleck = sat((sin(lon * 12 + lat * 8) - .8f) * 5) * shine;
                float level = .17f + .24f * z + .17f * light + .16f * cut
                        + .34f * shine + .30f * glint + .11f * fleck + .17f * flash;
                // A moving band of type sets off the lit crown and the shadowed underside.
                float ribbon = sin(12 * lat + .76f * sin(3 * lon));
                level -= .27f * sat((ribbon - .5f) * 2) * (1 - shine);
                char ch = SHADE.charAt((int)(sat(level) * (SHADE.length() - 1) + .5f));
                float hue = 2.92f + 1.8f * x + 1.6f * y + .57f * sin(3 * lon + lat) + .45f * cos(spin);
                hue = Math.max(0, Math.min(HUES.length - 1.001f, hue));
                int key = (int)hue;
                int color = mix(HUES[key], HUES[key + 1], hue - key);
                if (gold > 0) {
                    float sparkle = .5f + .5f * cos(4 * lon + 7 * lat - t * TAU);
                    color = mix(color, mix(0xff8435, 0xffea82, sparkle), gold);
                }
                float specular = .75f * glint + .52f * fleck + .29f * shine;
                color = mix(color, 0xfff8fc, specular);
                color = mix(color, 0xffdf91, flash * .9f);
                if (d < .085f) {
                    ch = rim(x, y);
                    color = mix(color, 0xceffff, .50f);
                    level = .96f;
                } else if (shine > .95f && p + q > 1.73f) {
                    ch = '*';
                    color = 0xfffbd1;
                    level = 1;
                }
                out.put(cx + i, row, ch, light(color, .32f + .84f * level));
            }
        }
    }

    private static float wave(float v) {
        return 1 - 2 * Math.abs(v - Math.round(v));
    }

    private static char rim(float x, float y) {
        if (Math.abs(y) < .29f) return x < 0 ? '(' : ')';
        if (Math.abs(x) < .42f) return y < 0 ? '_' : '-';
        if (Math.abs(x) < .67f) return y < 0 ? '.' : '\'';
        return x * y > 0 ? '/' : '\\';
    }
}
