package com.dave.asciimidnight;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class ShowClockTest {
    private static final ZoneId UTC = ZoneId.of("UTC");
    private static final ZoneId CHICAGO = ZoneId.of("America/Chicago");
    private static final ZoneId KATHMANDU = ZoneId.of("Asia/Kathmandu");
    private static final ShowClock clock = new ShowClock();

    public static void main(String[] args) {
        for (ZoneId zone : new ZoneId[] {UTC, CHICAGO, KATHMANDU}) {
            long jan = LocalDate.of(2027, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli();
            for (int minute = -1440; minute <= 1440; minute++) {
                long zero = jan + minute * 60_000L;
                clock.update(zero - 5_000, zone, true);
                check(clock.countdown == 5 && clock.drop == .5f && clock.readout.endsWith(":55"));
                clock.update(zero, zone, true);
                check(clock.drop == 1 && clock.seconds == 0 && clock.readout.endsWith(":00"));
                check(clock.midnight == (minute % 1440 == 0));
                check(clock.newYear == (minute == 0));
            }
            expect(jan - 60_000, zone, true, "23:59:00", 60, 1);
            expect(jan - 39_125, zone, true, "23:59:20", 40, 0);
            expect(jan - 10_000, zone, false, "11:59:50 PM", 10, 0);
            expect(jan - 2_500, zone, false, "11:59:57 PM", 3, .84375f);
            expect(jan - 1, zone, true, "23:59:59", 1, 1);
            expect(jan, zone, true, "00:00:00", 0, 1);
            expect(jan, zone, false, "12:00:00 AM", 0, 1);
            check(clock.year == 2027 && clock.gold == 1);
            expect(jan + 14_500, zone, true, "00:00:14", 0, .5f);
            expect(jan + 17_000, zone, true, "00:00:17", 0, 0);
            check(!clock.midnight && clock.gold == 0);
            expect(jan + 32_000, zone, false, "12:00:32 AM", 0, 0);
            expect(jan + 43_200_000, zone, false, "12:00:00 PM", 0, 1);
            check(!clock.midnight && clock.gold == 0);
            expect(jan + 86_400_000, zone, false, "12:00:00 AM", 0, 1);
            check(clock.midnight && !clock.newYear);
        }

        long t = epoch("2027-01-01T00:00:00Z");
        expect(t, UTC, true, "00:00:00", 0, 1);
        expect(t, CHICAGO, false, "6:00:00 PM", 0, 1);
        check(!clock.midnight);
        expect(t, KATHMANDU, true, "05:45:00", 0, 1);
        expect(t - 1_750, UTC, true, "23:59:58", 2, .91884375f);
        long spring = epoch("2026-03-08T08:00:00Z");
        expect(spring - 1_000, CHICAGO, true, "01:59:59", 1, .972f);
        expect(spring, CHICAGO, true, "03:00:00", 0, 1);
        long fall = epoch("2026-11-01T07:00:00Z");
        expect(fall - 1_000, CHICAGO, true, "01:59:59", 1, .972f);
        expect(fall, CHICAGO, true, "01:00:00", 0, 1);
        expect(epoch("2028-02-29T00:00:00Z"), UTC, true, "00:00:00", 0, 1);
        check(clock.year == 2028);
        expect(epoch("2028-07-01T00:00:00Z"), UTC, true, "00:00:00", 0, 1);
        check(clock.year == 2029);
        System.out.println("Clock tests passed across 8,643 minute boundaries, time zones and DST.");
    }

    private static long epoch(String stamp) { return Instant.parse(stamp).toEpochMilli(); }

    private static void expect(long millis, ZoneId zone, boolean use24, String time, int countdown, float drop) {
        clock.update(millis, zone, use24);
        check(clock.readout.equals(time) && clock.countdown == countdown
                && Math.abs(clock.drop - drop) < .00001f);
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError(clock.readout + " countdown " + clock.countdown + " drop " + clock.drop);
    }
}
