// ASCII Midnight. Based on the ASCII Spruce renderer by dcatlin7921.
// The original ASCII tree is by Jesse C. Hale, MIT license.
// https://github.com/JesseCHale/HaleHound-ASCII-Tree
package com.dave.asciimidnight;

import static android.opengl.GLES30.*;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.opengl.GLUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;

/** Draw one fixed-width font atlas over an empty terminal. No scene geometry lives here. */
final class Sprites {
    private float advance;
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

    void draw(AsciiFrame frame) {
        int w = frame.width, h = frame.height;
        glClearColor(.009f, .014f, .042f, 1);
        glClear(GL_COLOR_BUFFER_BIT);
        vertices.clear();
        glViewport(0, 0, w, h);
        glUniform2f(viewport, w, h);
        float pitch = frame.pitch, spacing = pitch * AsciiFrame.ASPECT;
        float side = pitch * 60 / advance;
        float top = (h - spacing * frame.rows) * .5f;
        for (int y = 0, j = 0; y < frame.rows; y++) {
            for (int x = 0; x < frame.cols; x++, j++) {
                char ch = frame.text[j];
                if (ch == ' ') continue;
                float cx = (x + .5f) * pitch, cy = top + (y + .5f) * spacing;
                float size = side;
                if (j >= frame.clockStart && j < frame.clockEnd) {
                    cx -= (frame.clockEnd - j - .5f) * pitch * (frame.clockScale - 1);
                    size *= frame.clockScale;
                }
                glyph(ch, cx - size * .5f, cy - size * .5f, size, 0xff000000 | frame.rgb[j]);
            }
        }
        flush();
    }

    private void flush() {
        int bytes = vertices.position();
        if (bytes == 0) return;
        vertices.flip();
        glBufferData(GL_ARRAY_BUFFER, bytes, vertices, GL_STREAM_DRAW);
        glDrawElements(GL_TRIANGLES, bytes / (4 * STRIDE) * 6, GL_UNSIGNED_SHORT, 0);
        vertices.clear();
    }

    // Android's native little-endian integers appear as BGRA in the vertex buffer.
    private void vertex(float x, float y, int u, int v, int color) {
        vertices.putFloat(x).putFloat(y).putShort((short)u).putShort((short)v).putInt(color);
    }

    private void glyph(char ch, float x, float y, float side, int color) {
        if (vertices.remaining() < 4 * STRIDE) flush();
        int u = (ch & 15) * 64 + 2, v = (ch >> 4) * 64 + 2;
        vertex(x, y, u, v, color);
        vertex(x + side, y, u + 60, v, color);
        vertex(x, y + side, u, v + 60, color);
        vertex(x + side, y + side, u + 60, v + 60, color);
    }

    private Bitmap makeAtlas() {
        Bitmap bitmap = Bitmap.createBitmap(1024, 512, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bitmap);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setColor(Color.WHITE);
        p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        p.setTextSize(40);
        p.setTextAlign(Paint.Align.CENTER);
        p.setShadowLayer(3.7f, 0, 0, 0x75ffffff);
        advance = p.measureText("M");
        // Preserve a common baseline, even for periods, quotes and underscores.
        float baseline = 32 - (p.ascent() + p.descent()) * .5f;
        for (int ch = '!'; ch <= '~'; ch++) {
            c.drawText(String.valueOf((char)ch), (ch & 15) * 64 + 32, (ch >> 4) * 64 + baseline, p);
        }
        return bitmap;
    }
}
