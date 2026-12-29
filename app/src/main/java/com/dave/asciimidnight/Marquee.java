package com.dave.asciimidnight;

import static com.dave.asciimidnight.Scene.*;

/** All lettering and trim use the same character cells as the sky. */
final class Marquee {
    private static final int GOLD = 0xffbc51, PEARL = 0xffedaf;
    private static final int HALF_WIDTH = 20, HEIGHT = 12;
    // Six rows of seven cells, with two columns of air between digits.
    private static final String[][] DIGITS = {
        {" /###\\ ","##   ##","##  /##","## / ##","##   ##"," \\###/ "},
        {"   /## ","  /### ","    ## ","    ## ","    ## ","  #####"},
        {" /###\\ ","##   ##","     ##","  /##/ ","##/    ","#######"},
        {"######\\","     ##","  ###/ ","     ##","     ##","#####/ "},
        {"   /## ","  /### "," /# ## ","#######","    ## ","    ## "},
        {"#######","##     ","######\\","     ##","     ##","######/"},
        {" /#### ","##     ","######\\","##   ##","##   ##"," \\###/ "},
        {"#######","     ##","    ## ","   ##  ","  ##   ","  ##   "},
        {" /###\\ ","##   ##"," >###< ","##   ##","##   ##"," \\###/ "},
        {" /###\\ ","##   ##","##   ##"," \\#####","     ##"," ####/ "}
    };

    void digitalClock(AsciiFrame out, String time) {
        int right = out.cols - Math.round(out.cols * .062f);
        int row = Math.round(out.rows * (out.width > out.height ? .10f : .075f));
        int left = right - time.length();
        out.clockStart = row * out.cols + left;
        out.clockEnd = row * out.cols + right;
        int margin = (int)Math.ceil(out.clockScale);
        int clearLeft = right - (int)Math.ceil(time.length() * out.clockScale) - 1;
        // Reserve a little dark sky so even the brightest bursts leave the time legible.
        for (int j = row - margin; j <= row + margin; j++)
            for (int i = clearLeft; i <= right; i++) out.put(i, j, ' ', 0);
        int colon = time.indexOf(':');
        for (int i = 0; i < time.length(); i++) {
            char c = time.charAt(i);
            int ink = c == ':' ? GOLD : i < colon + 3 ? 0xfff2d3 : i < colon + 6 ? 0x9eeaff : 0xe3b573;
            out.put(left + i, row, c, ink);
        }
    }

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
        int base = s.landing + 1 + HEIGHT;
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
        float beat = counting ? s.clock.beat : 0;
        for (int j = 0; j < HEIGHT; j++) {
            for (int i = -HALF_WIDTH; i <= HALF_WIDTH; i++) {
                boolean edge = Math.abs(i) == HALF_WIDTH;
                char mark = ' ';
                if (j == 0 || j == HEIGHT - 1) mark = edge ? '+' : (i % 5 == 0 ? '=' : '-');
                else if (edge) mark = j % 3 == 0 ? '+' : '|';
                out.put(x + i, y + j, mark, light(GOLD, .74f + .24f * sin(s.seconds * TAU / 4 + i * .37f)));
            }
        }
        for (int j = 2; j <= HEIGHT - 3; j++) {
            out.put(x - HALF_WIDTH - 1, y + j, j == 2 ? '/' : j == HEIGHT - 3 ? '\\' : '|', 0xa5674e);
            out.put(x + HALF_WIDTH + 1, y + j, j == 2 ? '\\' : j == HEIGHT - 3 ? '/' : '|', 0xa5674e);
        }
        String heading = counting ? "*   C O U N T D O W N   *"
                : s.clock.midnight && !s.clock.newYear ? "*   M I D N I G H T   *"
                : "*   H A P P Y   N E W   Y E A R   *";
        out.center(x, y + 2, heading, PEARL);
        int value = counting ? s.clock.countdown : s.clock.year, count = counting ? 2 : 4;
        for (int i = 0; i < count; i++) {
            int left = x - (9 * count - 2) / 2 + (count - i - 1) * 9;
            String[] digit = DIGITS[value % 10];
            for (int row = 0; row < digit.length; row++) {
                float shimmer = sat(1 - Math.abs(5 * (s.seconds % 3) - row - 2));
                int color = counting ? mix(0x31ccff, 0xcaffff, .74f - row * .12f + beat)
                        : mix(0xff9a38, 0xffed9d, 1 - row * .18f);
                out.write(left, y + 4 + row, digit[row], mix(color, 0xffffff, flash + shimmer * .47f));
            }
            value /= 10;
        }
        if (counting) {
            int color = light(GOLD, .54f + .46f * beat);
            out.write(x - 17, y + 7, ">> >>>", color);
            out.write(x + 12, y + 7, "<<< <<", color);
        }
    }
}
