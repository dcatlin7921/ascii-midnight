package com.dave.asciimidnight;

/** Some launchers report the same tap through both a touch event and a wallpaper command. */
final class TapSequence {
    private final int timeout, pairSlop, touchSlop;
    private long lastEvent, lastDelivery;
    private float lastX, lastY;
    private boolean seen, pending, lastCommand, duplicateSeen;

    TapSequence(int timeout, int pairSlop, int touchSlop) {
        this.timeout = timeout;
        this.pairSlop = pairSlop;
        this.touchSlop = touchSlop;
    }

    // Use delivery time only for duplicate callbacks. A delayed UI thread can deliver
    // two genuine touch events back-to-back, with their original event times intact.
    int accept(long event, long delivery, float x, float y, boolean command) {
        double distance = Math.hypot(x - lastX, y - lastY);
        if (seen && !duplicateSeen && command != lastCommand && distance <= touchSlop
                && delivery - lastDelivery < 100) {
            duplicateSeen = true;
            if (!command) lastEvent = event;
            return 0;
        }
        long elapsed = event - lastEvent;
        boolean pair = pending && elapsed >= 0 && elapsed <= timeout && distance <= pairSlop;
        lastEvent = event;
        lastDelivery = delivery;
        lastX = x;
        lastY = y;
        lastCommand = command;
        duplicateSeen = false;
        seen = true;
        pending = !pair;
        return pair ? 2 : 1;
    }

    void reset() { seen = pending = false; }
}
