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
    private AsciiFrame screen;
    int center, landing;
    float radius, seconds;

    void resize(int w, int h) {
        if (screen != null && screen.width == w && screen.height == h) return;
        screen = new AsciiFrame(w, h);
        center = screen.cols / 2;
        landing = Math.round(.605f * screen.rows);
        radius = Math.min(18.75f, .22f * screen.rows);
    }

    void tap(float px, float py, long elapsed, boolean pair) {
        if (screen != null) fireworks.tap(px / screen.width, py / screen.height, elapsed, pair);
    }

    AsciiFrame render(long now, ZoneId zone, boolean use24Hour, long elapsed) {
        clock.update(now, zone, use24Hour);
        // The light cycles use a bounded wall-clock phase to retain sub-second precision.
        seconds = Math.floorMod(now, 640_000L) * .001f;
        float halfHeight = radius / AsciiFrame.ASPECT;
        float start = screen.rows * .128f + halfHeight;
        float y = start + (landing - 1 - halfHeight - start) * clock.drop;
        float flash = clock.seconds < 0 ? 0 : sat(1 - clock.seconds * 1.35f);
        screen.clear();
        city.sky(screen, this, flash);
        fireworks.sky(screen, this, elapsed);
        city.buildings(screen, this);
        fireworks.confetti(screen, this);
        sign.tower(screen, this);
        fireworks.orbit(screen, this, y, elapsed, false);
        ball.draw(screen, center, y, radius, seconds, flash, clock.gold);
        fireworks.orbit(screen, this, y, elapsed, true);
        sign.board(screen, this, flash);
        sign.digitalClock(screen, clock.readout);
        return screen;
    }

    static int light(int rgb, float level) { return mix(0, rgb, level); }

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
