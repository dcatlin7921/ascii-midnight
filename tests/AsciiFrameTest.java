package com.dave.asciimidnight;

import java.time.LocalDate;
import java.time.ZoneId;

/** Run this with a millisecond offset to print the actual character buffer at midnight. */
public final class AsciiFrameTest {
    public static void main(String[] args) {
        ZoneId zone = ZoneId.systemDefault();
        long midnight = LocalDate.of(2027, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli();
        Scene scene = new Scene();
        if (args.length != 0) {
            scene.resize(1080, 2520);
            System.out.print(scene.render(midnight + Integer.parseInt(args[0]), zone, true, 1000));
            return;
        }
        int[][] sizes = {{1080,2520}, {1968,2184}, {2184,1968}, {2520,1080}, {448,840}};
        for (int[] size : sizes) {
            scene.resize(size[0], size[1]);
            for (int ms = -60000; ms <= 22000; ms += 250) {
                AsciiFrame frame = scene.render(midnight + ms, zone, ms % 500 == 0, 1000);
                for (char c : frame.text)
                    if (c < 32 || c > 126) throw new AssertionError("Not printable ASCII");
                if (frame.text.length != frame.cols * frame.rows) throw new AssertionError("Grid size");
                int clock = frame.toString().indexOf(scene.clock.readout);
                if (clock < 0 || clock / (frame.cols + 1) > frame.rows / 8
                        || clock % (frame.cols + 1) < frame.cols * .65f)
                    throw new AssertionError("Clock obscured or misplaced");
                if (ms == -1000 && !frame.toString().contains("C O U N T D O W N"))
                    throw new AssertionError("Missing countdown");
                if (ms == 0 && !frame.toString().contains("H A P P Y   N E W   Y E A R"))
                    throw new AssertionError("Missing midnight");
            }
            long ordinary = midnight + 91_000;
            String before = scene.render(ordinary, zone, true, 500).toString();
            scene.tap(20, 80, 600, true);
            String during = scene.render(ordinary, zone, true, 1600).toString();
            if (during.equals(before) || !during.contains("00:01:31") || scene.clock.drop != 0)
                throw new AssertionError("Double-tap must animate independently of the clock");
            if (!before.equals(scene.render(ordinary, zone, true, 5600).toString()))
                throw new AssertionError("Double-tap did not finish");
            if (!scene.render(midnight + 86_400_000, zone, true, 5700).toString().contains("M I D N I G H T"))
                throw new AssertionError("Missing nightly celebration");
        }
        TapSequence seq = new TapSequence(300, 60, 10);
        if (seq.accept(1000, 1000, 10, 20, false) != 1
                || seq.accept(1010, 1010, 10, 20, true) != 0
                || seq.accept(1130, 1130, 15, 20, false) != 2
                || seq.accept(1140, 1140, 15, 20, true) != 0
                || seq.accept(1300, 1300, 15, 20, true) != 1
                || seq.accept(1420, 1420, 15, 20, true) != 2
                || seq.accept(1720, 1720, 15, 20, true) != 1
                || seq.accept(1860, 1860, 200, 20, true) != 1
                || seq.accept(2240, 2240, 200, 20, true) != 1)
            throw new AssertionError("Wrong tap sequence");
        seq.reset();
        if (seq.accept(3000, 3000, 10, 20, false) != 1
                || seq.accept(3080, 3080, 55, 20, true) != 2
                || seq.accept(4000, 4510, 10, 20, false) != 1
                || seq.accept(4000, 4511, 10, 20, true) != 0
                || seq.accept(4150, 4512, 10, 20, false) != 2
                || seq.accept(5000, 6000, 10, 20, false) != 1
                || seq.accept(5500, 6001, 10, 20, false) != 1)
            throw new AssertionError("Gesture must follow touch times");
        System.out.println("Printable ASCII verified across " + sizes.length + " display sizes.");
    }
}
