package com.dave.asciimidnight;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class ShowClockTest {
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final ZoneId CHICAGO = ZoneId.of("America/Chicago");
    private static final ZoneId KATHMANDU = ZoneId.of("Asia/Kathmandu");

    public static void main(String[] args) {
        testReplay();
        testRealNewYear(UTC);
        testRealNewYear(CHICAGO);
        testRealNewYear(KATHMANDU);
        testTimeChanges();
        testCalendarChanges();
        System.out.println("ShowClock tests passed.");
    }

    private static void testReplay() {
        ShowClock clock = new ShowClock();
        long replay = Instant.parse("2026-09-13T18:00:00Z").toEpochMilli();

        expect(clock, UTC, replay - 10_001, 2027, 0, 21.999f, 0);
        expect(clock, UTC, replay - 10_000, 2027, 10, -10, 0);
        expect(clock, UTC, replay - 5_000, 2027, 5, -5, 0.5f);
        expect(clock, UTC, replay - 1, 2027, 1, -0.001f, 1);
        expect(clock, UTC, replay, 2027, 0, 0, 1);
        expect(clock, UTC, replay + 11_999, 2027, 0, 11.999f, 1);
        expect(clock, UTC, replay + 12_000, 2027, 0, 12, 1);
        expect(clock, UTC, replay + 14_500, 2027, 0, 14.5f, 0.5f);
        expect(clock, UTC, replay + 17_000, 2027, 0, 17, 0);
        expect(clock, UTC, replay + 21_999, 2027, 0, 21.999f, 0);
        expect(clock, UTC, replay + 22_000, 2027, 10, -10, 0);
        expect(clock, UTC, replay + 32_000, 2027, 0, 0, 1);
    }

    private static void testRealNewYear(ZoneId zone) {
        ShowClock clock = new ShowClock();
        long midnight = LocalDate.of(2027, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli();

        expect(clock, zone, midnight - 96_000, 2027, 0, 0, 1);
        expect(clock, zone, midnight - 74_001, 2027, 0, 21.999f, 0);
        expect(clock, zone, midnight - 74_000, 2027, 0, 21.999f, 0);
        expect(clock, zone, midnight - 60_001, 2027, 0, 21.999f, 0);
        expect(clock, zone, midnight - 60_000, 2027, 60, -60, 0);
        expect(clock, zone, midnight - 59_001, 2027, 60, -59.001f, 0);
        expect(clock, zone, midnight - 59_000, 2027, 59, -59, 0);
        expect(clock, zone, midnight - 10_001, 2027, 11, -10.001f, 0);
        expect(clock, zone, midnight - 10_000, 2027, 10, -10, 0);
        expect(clock, zone, midnight - 2_500, 2027, 3, -2.5f, 0.84375f);
        expect(clock, zone, midnight - 1, 2027, 1, -0.001f, 1);
        expect(clock, zone, midnight, 2027, 0, 0, 1);
        expect(clock, zone, midnight + 14_500, 2027, 0, 14.5f, 0.5f);
        expect(clock, zone, midnight + 22_000, 2027, 10, -10, 0);
    }

    private static void testTimeChanges() {
        ShowClock clock = new ShowClock();
        long midnight = Instant.parse("2027-01-01T00:00:00Z").toEpochMilli();

        expect(clock, UTC, midnight - 42_000, 2027, 42, -42, 0);
        expect(clock, CHICAGO, midnight - 42_000, 2027, 10, -10, 0);
        expect(clock, UTC, midnight + 5_000, 2027, 0, 5, 1);
        expect(clock, UTC, midnight - 15_000, 2027, 15, -15, 0);

        long springForward = Instant.parse("2026-03-08T08:00:00Z").toEpochMilli();
        expect(clock, CHICAGO, springForward - 1_000, 2026, 1, -1, 0.972f);
        expect(clock, CHICAGO, springForward, 2026, 0, 0, 1);

        long fallBack = Instant.parse("2026-11-01T07:00:00Z").toEpochMilli();
        expect(clock, CHICAGO, fallBack - 1_000, 2027, 0, 15, 0.352f);
        expect(clock, CHICAGO, fallBack, 2027, 0, 16, 0.104f);
    }

    private static void testCalendarChanges() {
        ShowClock clock = new ShowClock();
        long july = Instant.parse("2027-07-01T00:00:00Z").toEpochMilli();

        expect(clock, UTC, july - 1, 2027, 1, -0.001f, 1);
        expect(clock, UTC, july, 2028, 0, 0, 1);
        expect(clock, CHICAGO, july, 2027, 0, 0, 1);

        long leapDayEnd = Instant.parse("2028-03-01T00:00:00Z").toEpochMilli();
        expect(clock, UTC, leapDayEnd - 1_000, 2028, 1, -1, 0.972f);
        expect(clock, UTC, leapDayEnd, 2028, 0, 0, 1);
    }

    private static void expect(ShowClock clock, ZoneId zone, long millis, int year,
            int countdown, float seconds, float drop) {
        clock.update(millis, zone);
        if (clock.year != year || clock.countdown != countdown
                || Math.abs(clock.seconds - seconds) > 0.00001f
                || Math.abs(clock.drop - drop) > 0.00001f) {
            throw new AssertionError(Instant.ofEpochMilli(millis) + " in " + zone
                    + " expected " + year + ", " + countdown + ", " + seconds + ", " + drop
                    + " but got " + clock.year + ", " + clock.countdown + ", "
                    + clock.seconds + ", " + clock.drop);
        }
    }
}
