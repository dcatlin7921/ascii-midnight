package com.dave.asciimidnight;

import java.time.LocalDate;
import java.time.ZoneId;

/** Run this with a millisecond offset to print the actual character buffer at midnight. */
public final class AsciiFrameTest {
    public static void main(String[] args) {
        long midnight = LocalDate.of(2027, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Scene scene = new Scene();
        if (args.length != 0) {
            scene.resize(1080, 2520);
            System.out.print(scene.render(midnight + Integer.parseInt(args[0])));
            return;
        }
        int[][] sizes = {{1080,2520}, {1968,2184}, {2184,1968}, {2520,1080}, {448,840}};
        for (int[] size : sizes) {
            scene.resize(size[0], size[1]);
            for (int ms = -60000; ms <= 22000; ms += 250) {
                AsciiFrame frame = scene.render(midnight + ms);
                for (char c : frame.text)
                    if (c < 32 || c > 126) throw new AssertionError("Not printable ASCII");
                if (frame.text.length != frame.cols * frame.rows) throw new AssertionError("Grid size");
                if (ms == -1000 && !frame.toString().contains("C O U N T D O W N"))
                    throw new AssertionError("Missing countdown");
                if (ms == 0 && !frame.toString().contains("H A P P Y   N E W   Y E A R"))
                    throw new AssertionError("Missing midnight");
            }
        }
        System.out.println("Printable ASCII verified across " + sizes.length + " display sizes.");
    }
}
