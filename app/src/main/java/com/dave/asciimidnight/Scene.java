// ASCII Midnight by dcatlin7921. Visual inspiration from Jesse C. Hale's
// 3D ASCII Christmas Tree, https://github.com/JesseCHale/HaleHound-ASCII-Tree
package com.dave.asciimidnight;

import java.time.ZoneId;

/** The same local time drives every engine, including after folding or waking. */
final class Scene {
    static final float TAU = (float)(2 * Math.PI);
    final ShowClock clock = new ShowClock();
    private final Crystal ball = new Crystal();
    private final Fireworks fireworks = new Fireworks();
    private final Skyline city = new Skyline();
    private final Marquee sign = new Marquee();
    private ZoneId zone;
    private long checkedZone;
    int width, height;
    float x, radius, unit, seconds, landing;

    void resize(int w, int h) {
        width = w;
        height = h;
        x = w * .5f;
        unit = Math.min(h / 1000f, w / 510f);
        radius = Math.min(h * .165f, w * .322f);
        landing = h * .607f;
        city.resize(w, h, unit);
    }

    void tap(float px, float py, long now) {
        if (width > 0 && height > 0) fireworks.tap(px / width, py / height, now);
    }

    void draw(Sprites b, long now) {
        if (zone == null || now < checkedZone || now - checkedZone >= 1000) {
            zone = ZoneId.systemDefault();
            checkedZone = now;
        }
        clock.update(now, zone);
        // The light cycles use a bounded wall-clock phase to retain sub-second precision.
        seconds = Math.floorMod(now, 640_000L) * .001f;
        float start = height * .113f + radius;
        float y = start + (landing - radius - start) * clock.drop;
        float flash = clock.seconds < 0 ? 0 : sat(1 - clock.seconds * 1.35f);
        b.begin(width, height);
        city.sky(b, this, flash);
        fireworks.sky(b, this, now);
        city.buildings(b, this);
        sign.tower(b, this);
        ball.draw(b, x, y, radius, seconds, flash);
        sign.board(b, this, flash);
        fireworks.foreground(b, this);
        b.flush();
    }

    static float sin(double angle) { return (float)Math.sin(angle); }
    static float cos(double angle) { return (float)Math.cos(angle); }
    static float sat(float v) { return Math.max(0f, Math.min(1f, v)); }

    static int mix(int a, int b, float amount) {
        float v = sat(amount);
        int r = (int)((a >> 16) * (1 - v) + (b >> 16) * v);
        int g = (int)(((a >> 8) & 255) * (1 - v) + ((b >> 8) & 255) * v);
        int blue = (int)((a & 255) * (1 - v) + (b & 255) * v);
        return (r << 16) | (g << 8) | blue;
    }

    static float noise(int seed) {
        int n = seed * 0x45d9f3b;
        n = (n ^ (n >>> 16)) * 0x45d9f3b;
        return ((n ^ (n >>> 16)) & 0xffff) / 65535f;
    }
}
