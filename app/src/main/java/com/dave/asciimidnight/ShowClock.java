package com.dave.asciimidnight;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

final class ShowClock {
    private static final long REPLAY_MILLIS = 32_000;
    private static final long DROP_MILLIS = 10_000;
    private static final long MIDNIGHT_COUNTDOWN_MILLIS = 60_000;
    private static final long HOLD_MILLIS = 12_000;
    private static final long TOP_MILLIS = 17_000;
    private static final long REPLAY_END_MILLIS = REPLAY_MILLIS - DROP_MILLIS;
    private static final long LAST_REPLAY_CUTOFF_MILLIS = 2 * REPLAY_MILLIS + DROP_MILLIS;

    int year;
    int countdown;
    float drop;
    float seconds;

    private ZoneId cachedZone;
    private long halfYearStartMillis;
    private long halfYearEndMillis;
    private long newYearMillis;

    void update(long epochMillis, ZoneId zone) {
        if (!zone.equals(cachedZone)
                || epochMillis < halfYearStartMillis
                || epochMillis >= halfYearEndMillis) {
            cacheBoundaries(epochMillis, zone);
        }

        long relativeMillis = epochMillis - newYearMillis;
        long phaseMillis;
        if (relativeMillis >= -MIDNIGHT_COUNTDOWN_MILLIS && relativeMillis < REPLAY_END_MILLIS) {
            phaseMillis = relativeMillis;
        } else if (relativeMillis >= -LAST_REPLAY_CUTOFF_MILLIS
                && relativeMillis < -MIDNIGHT_COUNTDOWN_MILLIS) {
            // Skip the last replay so the ball is already at the top when the real minute starts.
            phaseMillis = REPLAY_END_MILLIS - 1;
        } else {
            phaseMillis = Math.floorMod(relativeMillis + DROP_MILLIS, REPLAY_MILLIS) - DROP_MILLIS;
        }

        seconds = phaseMillis / 1_000f;
        if (phaseMillis < 0) {
            countdown = (int) ((999 - phaseMillis) / 1_000);
            float descent = Math.max(0, phaseMillis + DROP_MILLIS) / (float) DROP_MILLIS;
            drop = ease(descent);
        } else {
            countdown = 0;
            float rise = Math.max(0, Math.min(phaseMillis, TOP_MILLIS) - HOLD_MILLIS)
                    / (float) (TOP_MILLIS - HOLD_MILLIS);
            drop = 1 - ease(rise);
        }
    }

    private void cacheBoundaries(long epochMillis, ZoneId zone) {
        LocalDate date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate();
        LocalDate yearStart = date.withDayOfYear(1);
        LocalDate julyStart = yearStart.plusMonths(6);
        LocalDate nextYearStart = yearStart.plusYears(1);
        boolean inSecondHalf = date.getMonthValue() >= 7;

        LocalDate celebration = inSecondHalf ? nextYearStart : yearStart;
        year = celebration.getYear();
        newYearMillis = startOfDayMillis(celebration, zone);
        halfYearStartMillis = inSecondHalf ? startOfDayMillis(julyStart, zone) : newYearMillis;
        halfYearEndMillis = inSecondHalf ? newYearMillis : startOfDayMillis(julyStart, zone);
        cachedZone = zone;
    }

    private static long startOfDayMillis(LocalDate date, ZoneId zone) {
        return date.atStartOfDay(zone).toInstant().toEpochMilli();
    }

    private static float ease(float progress) {
        return progress * progress * (3 - 2 * progress);
    }
}
