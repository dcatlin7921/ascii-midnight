package com.dave.asciimidnight;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One snapshot of the phone clock controls the readout, drop and celebration. */
final class ShowClock {
    // This wallpaper's font atlas contains printable ASCII only.
    private static final DateTimeFormatter H12 = DateTimeFormatter.ofPattern("h:mm:ss a", Locale.US);
    private static final DateTimeFormatter H24 = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US);
    private static final int DROP_START = 50;

    int year, countdown;
    float drop, seconds, beat, gold;
    String readout;
    boolean midnight, newYear, beforeMidnight;

    private long cachedSecond;
    private ZoneId cachedZone;
    private boolean cached24;
    private int second;
    private boolean midnightMinute;

    void update(long epochMillis, ZoneId zone, boolean use24Hour) {
        long wholeSecond = Math.floorDiv(epochMillis, 1000L);
        if (wholeSecond != cachedSecond || !zone.equals(cachedZone) || use24Hour != cached24) {
            ZonedDateTime local = Instant.ofEpochSecond(wholeSecond).atZone(zone);
            readout = (use24Hour ? H24 : H12).format(local);
            second = local.getSecond();
            midnightMinute = local.getHour() == 0 && local.getMinute() == 0;
            newYear = midnightMinute && local.getDayOfYear() == 1;
            year = local.getYear() + (local.getMonthValue() >= 7 ? 1 : 0);
            beforeMidnight = local.getHour() == 23 && local.getMinute() == 59 && second >= DROP_START;
            boolean finalMinute = local.getMonthValue() == 12 && local.getDayOfMonth() == 31
                    && local.getHour() == 23 && local.getMinute() == 59;
            countdown = finalMinute || second >= DROP_START ? 60 - second : 0;
            cachedSecond = wholeSecond;
            cachedZone = zone;
            cached24 = use24Hour;
        }

        // Keep the landing at 23:59:00 even as the special one-minute countdown begins.
        int ms = second * 1000 + (int)Math.floorMod(epochMillis, 1000L);
        seconds = (second >= DROP_START ? ms - 60_000 : ms) / 1000f;
        beat = 1 - Math.min(1f, (ms % 1000) * .003f);
        if (second >= DROP_START) {
            drop = ease((ms - 50_000) / 10_000f);
        } else {
            drop = 1 - ease(Math.max(0, Math.min(5_000, ms - 12_000)) / 5_000f);
        }
        midnight = midnightMinute && second < 17;
        gold = midnight ? Math.min(1, (17 - seconds) / 4f) : 0;
    }

    private static float ease(float t) { return t * t * (3 - 2 * t); }
}
