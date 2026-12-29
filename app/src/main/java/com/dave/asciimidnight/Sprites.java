// ASCII Midnight. Based on the ASCII Spruce renderer by dcatlin7921.
// The original ASCII tree is by Jesse C. Hale, MIT license.
// https://github.com/JesseCHale/HaleHound-ASCII-Tree
package com.dave.asciimidnight;

import static android.opengl.GLES30.*;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.opengl.GLUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;

/** Indexed quads for type, lights and crystal faces. All vertices use screen pixels. */
final class Sprites {
    private static final int WHITE = 1, SOFT = 2, DISC = 3, STAR = 4;
    private static final int LIMIT = 16383, STRIDE = 16;
    private final ByteBuffer vertices = ByteBuffer.allocateDirect(LIMIT * 4 * STRIDE)
            .order(ByteOrder.nativeOrder());
    private int viewport;

    private static final String VERTEX = """
            #version 300 es
            layout(location=0) in vec2 xy;
            layout(location=1) in vec2 texel;
            layout(location=2) in vec4 tint;
            uniform vec2 viewport;
            out vec2 uv;
            out lowp vec4 ink;
            void main() {
                gl_Position = vec4(xy / viewport * vec2(2.,-2.) + vec2(-1.,1.), 0., 1.);
                uv = texel / vec2(1024., 512.);
                ink = vec4(tint.bgr * tint.a, tint.a);
            }
            """;
    private static final String FRAGMENT = """
            #version 300 es
            precision highp float;
            in vec2 uv;
            in lowp vec4 ink;
            uniform sampler2D atlas;
            out vec4 pixel;
            void main() { pixel = texture(atlas, uv) * ink; }
            """;

    void init() {
        int vs = compile(GL_VERTEX_SHADER, VERTEX);
        int fs = compile(GL_FRAGMENT_SHADER, FRAGMENT);
        int program = glCreateProgram();
        glAttachShader(program, vs);
        glAttachShader(program, fs);
        glLinkProgram(program);
        glDeleteShader(vs);
        glDeleteShader(fs);
        int[] id = new int[1];
        glGetProgramiv(program, GL_LINK_STATUS, id, 0);
        if (id[0] == 0) throw new IllegalStateException(glGetProgramInfoLog(program));
        glUseProgram(program);
        viewport = glGetUniformLocation(program, "viewport");
        glGenTextures(1, id, 0);
        glBindTexture(GL_TEXTURE_2D, id[0]);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAX_LEVEL, 2);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        Bitmap atlas = makeAtlas();
        GLUtils.texImage2D(GL_TEXTURE_2D, 0, atlas, 0);
        atlas.recycle();
        glGenerateMipmap(GL_TEXTURE_2D);

        glGenBuffers(1, id, 0);
        glBindBuffer(GL_ARRAY_BUFFER, id[0]);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, STRIDE, 0);
        glVertexAttribPointer(1, 2, GL_UNSIGNED_SHORT, false, STRIDE, 8);
        glVertexAttribPointer(2, 4, GL_UNSIGNED_BYTE, true, STRIDE, 12);
        for (int i = 0; i < 3; i++) glEnableVertexAttribArray(i);

        ShortBuffer indices = ByteBuffer.allocateDirect(LIMIT * 6 * Short.BYTES)
                .order(ByteOrder.nativeOrder()).asShortBuffer();
        for (int i = 0; i < LIMIT * 4; i += 4) {
            indices.put((short)i).put((short)(i + 1)).put((short)(i + 2));
            indices.put((short)(i + 2)).put((short)(i + 1)).put((short)(i + 3));
        }
        indices.flip();
        glGenBuffers(1, id, 0);
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, id[0]);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indices.remaining() * 2, indices, GL_STATIC_DRAW);
        glDisable(GL_DEPTH_TEST);
        glEnable(GL_BLEND);
        glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
        int error = glGetError();
        if (error != GL_NO_ERROR) throw new IllegalStateException("GL init " + error);
    }

    private static int compile(int type, String src) {
        int id = glCreateShader(type);
        glShaderSource(id, src);
        glCompileShader(id);
        int[] ok = new int[1];
        glGetShaderiv(id, GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException(glGetShaderInfoLog(id));
        return id;
    }

    void begin(int w, int h) {
        vertices.clear();
        glViewport(0, 0, w, h);
        glUniform2f(viewport, w, h);
    }

    void flush() {
        int bytes = vertices.position();
        if (bytes == 0) return;
        vertices.flip();
        glBufferData(GL_ARRAY_BUFFER, bytes, vertices, GL_STREAM_DRAW);
        glDrawElements(GL_TRIANGLES, bytes / (4 * STRIDE) * 6, GL_UNSIGNED_SHORT, 0);
        vertices.clear();
    }

    // Android's native little-endian integers appear as BGRA in the vertex buffer.
    private static int tint(int rgb, float a) {
        return (Math.round(Scene.sat(a) * 255) << 24) | (rgb & 0xffffff);
    }

    private void vertex(float x, float y, int u, int v, int color) {
        vertices.putFloat(x).putFloat(y).putShort((short)u).putShort((short)v).putInt(color);
    }

    private void reserve() {
        if (vertices.remaining() < 4 * STRIDE) flush();
    }

    private void sprite(int tile, float x, float y, float w, float h, int top, int bottom) {
        reserve();
        int u = (tile & 15) * 64 + 2, v = (tile >> 4) * 64 + 2;
        vertex(x, y, u, v, top);
        vertex(x + w, y, u + 60, v, top);
        vertex(x, y + h, u, v + 60, bottom);
        vertex(x + w, y + h, u + 60, v + 60, bottom);
    }

    void rect(float x, float y, float w, float h, int rgb, float a) {
        int c = tint(rgb, a);
        sprite(WHITE, x, y, w, h, c, c);
    }

    void gradient(float x, float y, float w, float h, int top, int bottom) {
        sprite(WHITE, x, y, w, h, tint(top, 1), tint(bottom, 1));
    }

    private void tile(int id, float x, float y, float w, float h, int rgb, float a) {
        if (a < .002f) return;
        int c = tint(rgb, a);
        sprite(id, x - w * .5f, y - h * .5f, w, h, c, c);
    }

    void glow(float x, float y, float w, float h, int rgb, float a) {
        tile(SOFT, x, y, w, h, rgb, a);
    }

    void dot(float x, float y, float d, int rgb, float a) {
        tile(DISC, x, y, d, d, rgb, a);
    }

    void star(float x, float y, float d, int rgb, float a) {
        tile(STAR, x, y, d * .78f, d, rgb, a);
    }

    void glyph(float x, float y, float h, char ch, int rgb, float a) {
        if (ch > ' ') tile(ch, x, y, h * 1.55f, h * 1.55f, rgb, a);
    }

    void label(float x, float y, float height, float spacing, String text, int color, float a) {
        float left = x - (text.length() - 1) * spacing * .5f;
        for (int i = 0; i < text.length(); i++)
            glyph(left + i * spacing, y, height, text.charAt(i), color, a);
    }

    void tri(float x, float y, float u, float v, float s, float t,
             int c1, int c2, int c3, float a) {
        reserve();
        vertex(x, y, 96, 32, tint(c1, a));
        vertex(u, v, 96, 32, tint(c2, a));
        int last = tint(c3, a);
        vertex(s, t, 96, 32, last);
        vertex(s, t, 96, 32, last);
    }

    void line(float x, float y, float u, float v, float width, int color, float a) {
        trail(x, y, u, v, width, color, a, a);
    }

    void trail(float x, float y, float u, float v, float width, int color, float a, float b) {
        float dx = u - x, dy = v - y;
        float k = width * .5f / (float)Math.sqrt(.0001f + dx * dx + dy * dy);
        float nx = -dy * k, ny = dx * k;
        int from = tint(color, a), to = tint(color, b);
        reserve();
        vertex(x - nx, y - ny, 96, 32, from);
        vertex(x + nx, y + ny, 96, 32, from);
        vertex(u - nx, v - ny, 96, 32, to);
        vertex(u + nx, v + ny, 96, 32, to);
    }

    private static Bitmap makeAtlas() {
        Bitmap bitmap = Bitmap.createBitmap(1024, 512, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        p.setTextSize(49);
        Rect box = new Rect();
        for (int i = 33; i <= 126; i++) {
            String s = String.valueOf((char)i);
            p.getTextBounds(s, 0, 1, box);
            c.drawText(s, (i % 16) * 64 + 32 - box.exactCenterX(),
                    (i / 16) * 64 + 32 - box.exactCenterY(), p);
        }
        c.drawRect(64, 0, 128, 64, p);
        c.drawCircle(224, 32, 27, p);
        Path star = new Path();
        star.moveTo(288, 2);
        star.quadTo(289, 31, 318, 32);
        star.quadTo(289, 33, 288, 62);
        star.quadTo(287, 33, 258, 32);
        star.quadTo(287, 31, 288, 2);
        c.drawPath(star, p);
        p.setShader(new RadialGradient(160, 32, 30,
                new int[]{0xffffffff, 0xbaffffff, 0x40ffffff, 0x0affffff, 0},
                new float[]{0, .14f, .45f, .78f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(128, 0, 192, 64, p);
        return bitmap;
    }
}
