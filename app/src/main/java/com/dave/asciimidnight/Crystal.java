package com.dave.asciimidnight;

import java.util.ArrayList;
import java.util.HashMap;
import static com.dave.asciimidnight.Scene.*;

/** Geodesic crystal. Split each face of an icosahedron into 25 triangular panels. */
final class Crystal {
    private static final int N = 5;
    private static final String MARKS = "*+&@#%01XZ><%/*$";
    private static final int[] COLORS = {
            0x33ebff, 0x138cff, 0x6253ff, 0xbd5bff, 0xff428b, 0xffb138, 0xffefa6, 0x22f1ed
    };
    private final Point[] points;
    private final Face[] faces;

    private static final class Point {
        final float x, y, z;
        float px, py, depth;
        Point(float x, float y, float z) {
            float len = (float)Math.sqrt(x * x + y * y + z * z);
            this.x = x / len;
            this.y = y / len;
            this.z = z / len;
        }
    }

    private static final class Face {
        final Point a, b, c;
        final float seed;
        final char mark;
        float area;
        int color;
        Face(Point a, Point b, Point c, int i) {
            this.a = a;
            // Orient all the panels outward before projecting them.
            float facing = a.x * (b.y * c.z - b.z * c.y)
                    + a.y * (b.z * c.x - b.x * c.z) + a.z * (b.x * c.y - b.y * c.x);
            this.b = facing > 0 ? b : c;
            this.c = facing > 0 ? c : b;
            seed = noise(i + 51);
            mark = MARKS.charAt((int)(seed * 999) % MARKS.length());
        }
    }

    Crystal() {
        ArrayList<Face> panels = new ArrayList<>();
        HashMap<Integer, Point> mesh = new HashMap<>();
        Point[] ring = new Point[10];
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10;
            ring[i] = new Point(cos(a), (i & 1) == 0 ? -.5f : .5f, sin(a));
        }
        Point top = new Point(0, -1, 0), bottom = new Point(0, 1, 0);
        for (int i = 0; i < 10; i++) {
            Point a = ring[i], b = ring[(i + 2) % 10];
            divide(mesh, panels, a, b, (i & 1) == 0 ? top : bottom);
            divide(mesh, panels, a, b, ring[(i + 1) % 10]);
        }
        points = mesh.values().toArray(new Point[0]);
        faces = panels.toArray(new Face[0]);
    }

    private static void divide(HashMap<Integer, Point> mesh, ArrayList<Face> panels,
                               Point a, Point b, Point c) {
        Point[][] grid = new Point[N + 1][N + 1];
        for (int i = 0; i <= N; i++) {
            for (int j = 0; i + j <= N; j++) {
                int k = N - i - j;
                Point p = new Point(a.x * i + b.x * j + c.x * k, a.y * i + b.y * j + c.y * k,
                        a.z * i + b.z * j + c.z * k);
                int key = (Math.round(400 * p.x + 500) << 20)
                        | (Math.round(400 * p.y + 500) << 10) | Math.round(400 * p.z + 500);
                Point old = mesh.putIfAbsent(key, p);
                grid[i][j] = old == null ? p : old;
            }
        }
        for (int i = 0; i < N; i++) {
            for (int j = 0; i + j < N; j++) {
                Point u = grid[i][j + 1], v = grid[i + 1][j];
                panels.add(new Face(grid[i][j], u, v, panels.size()));
                if (i + j < N - 1) panels.add(new Face(u, v, grid[i + 1][j + 1], panels.size()));
            }
        }
    }

    void draw(Sprites s, float x, float y, float r, float t, float flash) {
        float spin = t * TAU / 16, tilt = .23f * sin(t * TAU / 20);
        float cs = cos(spin), sn = sin(spin), ct = cos(tilt), st = sin(tilt);
        s.glow(x, y, r * 4.4f, r * 4.4f, 0x494dff, .69f);
        s.glow(x - r * .48f, y - r * .3f, r * 2.8f, r * 2.8f, 0x00daff, .63f);
        s.glow(x + r * .55f, y + r * .22f, r * 2.8f, r * 2.8f, 0xec258e, .52f);
        s.dot(x, y, r * 2.20f, 0x061542, 1);
        for (Point p : points) {
            float dx = p.x * cs + p.z * sn, z = p.z * cs - p.x * sn;
            p.px = x + r * dx;
            p.py = y + r * (p.y * ct - z * st);
            p.depth = z * ct + p.y * st;
        }

        for (Face f : faces) {
            Point a = f.a, b = f.b, c = f.c;
            f.area = ((b.px - a.px) * (c.py - a.py) - (b.py - a.py) * (c.px - a.px)) / (r * r);
            if (f.area <= 0) continue;
            float u = ((a.px + b.px + c.px) / 3 - x) / r;
            float v = ((a.py + b.py + c.py) / 3 - y) / r;
            float z = (a.depth + b.depth + c.depth) / 3;
            float band = 2.3f + 1.52f * u + 1.45f * v + .52f * sin(6 * v - 2 * spin + u)
                    + (f.seed - .5f) * 1.1f + .48f * sin(spin);
            int cell = (int)Math.floor(band);
            int color = mix(COLORS[cell & 7], COLORS[(cell + 1) & 7], band - cell);
            float spec = sat(-.49f * u - .56f * v + .67f * z);
            spec *= spec;
            spec *= spec;
            spec *= spec;
            float glint = sat((sin(16 * u + v * 5 + spin * 3 + f.seed * 14) - .86f) * 7);
            float light = .25f + .57f * f.seed + spec * .25f;
            int dark = mix(0x030722, color, light * .29f);
            int bright = mix(color, 0xffffff, glint * .6f + spec * .55f + flash);
            int middle = mix(dark, bright, light);
            int face = mix(dark, middle, .27f + glint * .52f);
            float cx = (a.px + b.px + c.px) / 3, cy = (a.py + b.py + c.py) / 3;
            s.tri(a.px, a.py, b.px, b.py, cx, cy, middle, dark, face, 1);
            s.tri(b.px, b.py, c.px, c.py, cx, cy, dark, bright, middle, 1);
            s.tri(c.px, c.py, a.px, a.py, cx, cy, middle, face, dark, 1);
            f.color = mix(bright, 0xf4ffff, .48f + glint * .48f);
        }
        for (Face f : faces) {
            if (f.area <= 0) continue;
            Point a = f.a, b = f.b, c = f.c;
            float stroke = Math.max(.72f, r * .005f);
            s.line(a.px, a.py, b.px, b.py, stroke, f.color, .48f);
            s.line(b.px, b.py, c.px, c.py, stroke, f.color, .48f);
            s.line(c.px, c.py, a.px, a.py, stroke, f.color, .48f);
            if (f.area > .009f) {
                float size = r * (.044f + .039f * sat(f.area * 20));
                s.glyph((a.px + b.px + c.px) / 3, (a.py + b.py + c.py) / 3,
                        size, f.mark, f.color, .92f);
            }
        }
        for (int i = 0; i < points.length; i++) {
            Point p = points[i];
            if (p.depth < -.07f) continue;
            float sparkle = sat((sin(i * 754.7 + spin * 4) - .95f) * 20);
            float d = r * (.023f + .032f * sparkle);
            s.glow(p.px, p.py, 6 * d, 6 * d, 0xbbeeff, .36f + .57f * sparkle);
            s.dot(p.px, p.py, d, 0xffffff, 1);
            if (sparkle > 0) s.star(p.px, p.py, r * .35f * sparkle, 0xffffff, 1);
        }
        s.glow(x - .45f * r, y - .59f * r, r * .78f, r * .78f, 0xbefbff, .5f);
        s.glow(x, y, r * 3.8f, r * 3.8f, 0xffeca9, flash * .75f);
    }
}
