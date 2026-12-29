package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** All lettering and trim use the same character cells as the sky. */
final class Marquee {
    private static final int GOLD = 0xffbc51, PEARL = 0xffedaf;
    // Each segment is a row of eight cells. Slashes round the corners in plain text.
    private static final String[][] DIGITS = {
        {" /####\\ ","##    ##","##   /##","##  / ##","## /  ##","##    ##"," \\####/ "},
        {"   /##  ","  /###  ","    ##  ","    ##  ","    ##  ","    ##  ","  ######"},
        {" /####\\ ","##    ##","      ##","   /###/"," /##/   ","##/     ","########"},
        {"######\\ ","      ##","      ##","  ####/ ","      ##","      ##","######/ "},
        {"    /## ","   /### ","  /# ## "," /#  ## ","########","     ## ","     ## "},
        {"########","##      ","##      ","#######\\","      ##","      ##","#######/"},
        {" /##### ","##      ","##      ","#######\\","##    ##","##    ##"," \\####/ "},
        {"########","      ##","     ## ","    ##  ","   ##   ","  ##    ","  ##    "},
        {" /####\\ ","##    ##","##    ##"," >####< ","##    ##","##    ##"," \\####/ "},
        {" /####\\ ","##    ##","##    ##"," \\######","      ##","      ##"," #####/ "}
    };

    void tower(AsciiFrame out, Scene s) {
        int x = s.center, top = Math.round(out.rows * .075f);
        out.center(x, top - 2, ".", GOLD);
        out.center(x, top - 1, "-*-", PEARL);
        out.center(x, top, "==+==", GOLD);
        for (int y = top + 1; y < s.landing; y++) {
            float bright = .55f + .36f * cos(y * .91f - s.seconds * TAU / 2);
            out.center(x, y, y % 3 == 0 ? "+-+" : (y % 3 == 1 ? "|X|" : "|x|"), light(GOLD, bright));
        }
        out.center(x, s.landing, "___/==X==\\___", GOLD);
        int base = s.landing + 14;
        for (int y = base; y < out.rows; y++) {
            int step = y - base;
            int half = Math.min(19, 13 + (step / 2) * 2);
            float fade = sat(1 - (float)step / Math.max(1, out.rows - base));
            for (int k = -half; k <= half; k++) {
                boolean rib = k % 3 == 0 || Math.abs(k) == half;
                boolean bright = noise(k * 39 + y * 931) > .55f;
                char symbol = rib ? '|' : step % 5 == 0 ? '=' : bright ? ':' : ' ';
                int color = rib ? 0xc47455 : bright ? 0xffbf69 : 0x4554ab;
                out.put(x + k, y, symbol, light(color, (.62f + .2f * sin(k * 2)) * fade));
            }
        }
    }

    void board(AsciiFrame out, Scene s, float flash) {
        int x = s.center, y = s.landing + 1;
        boolean counting = s.clock.countdown > 0;
        float beat = counting ? sat(1 - (s.clock.countdown + s.clock.seconds) * 3) : 0;
        for (int j = 0; j < 13; j++) {
            for (int i = -23; i <= 23; i++) {
                char mark = ' ';
                if (j == 0 || j == 12) mark = Math.abs(i) == 23 ? '+' : (Math.abs(i) % 6 == 0 ? '=' : '-');
                else if (Math.abs(i) == 23) mark = j % 3 == 0 ? '+' : '|';
                out.put(x + i, y + j, mark, light(GOLD, .74f + .24f * sin(s.seconds * TAU / 4 + i * .37f)));
            }
        }
        for (int j = 2; j < 11; j++) {
            out.put(x - 24, y + j, j == 2 ? '/' : j == 10 ? '\\' : '|', 0xa5674e);
            out.put(x + 24, y + j, j == 2 ? '\\' : j == 10 ? '/' : '|', 0xa5674e);
        }
        out.center(x, y + 2, counting ? "*   C O U N T D O W N   *" : "*   H A P P Y   N E W   Y E A R   *", PEARL);
        int value = counting ? s.clock.countdown : s.clock.year, count = counting ? 2 : 4;
        for (int i = 0; i < count; i++) {
            int left = x - (11 * count - 3) / 2 + (count - i - 1) * 11;
            for (int row = 0; row < 7; row++) {
                String line = DIGITS[value % 10][row];
                float shimmer = sat(1 - Math.abs(5 * (s.seconds % 3) - row - 2));
                int color = counting ? mix(0x31ccff, 0xcaffff, .74f - row * .10f + beat)
                        : mix(0xff9a38, 0xffed9d, 1 - row * .147f);
                out.write(left, y + 4 + row, line, mix(color, 0xffffff, flash + shimmer * .47f));
            }
            value /= 10;
        }
        if (counting) {
            int color = light(GOLD, .54f + .46f * beat);
            out.write(x - 20, y + 7, ">> >>>", color);
            out.write(x + 15, y + 7, "<<< <<", color);
        }
    }
}
