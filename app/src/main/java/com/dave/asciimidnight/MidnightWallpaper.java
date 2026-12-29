// ASCII Midnight, adapted from ASCII Spruce by dcatlin7921. Original tree
// designed by Jesse C. Hale (JesseCHale), Copyright (c) 2026, MIT License.
// https://github.com/JesseCHale/HaleHound-ASCII-Tree

package com.dave.asciimidnight;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.ViewConfiguration;

import java.time.ZoneId;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class MidnightWallpaper extends WallpaperService {
    private static final String TAG = "AsciiMidnight";

    @Override public Engine onCreateEngine() {
        return new MidnightEngine();
    }

    private final class MidnightEngine extends Engine {
        private final HandlerThread thread = new HandlerThread("Midnight GL");
        private Handler worker;
        private RenderLoop loop;
        private float downX, downY;
        private TapSequence taps;
        private int slop;
        private boolean moving;

        @Override public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            holder.setFormat(PixelFormat.RGBA_8888);
            setOffsetNotificationsEnabled(false);
            setTouchEventsEnabled(true);
            Context display = getDisplayContext();
            ViewConfiguration config = ViewConfiguration.get(display);
            slop = config.getScaledTouchSlop();
            taps = new TapSequence(ViewConfiguration.getDoubleTapTimeout(),
                    config.getScaledDoubleTapSlop(), slop);
            thread.start();
            worker = new Handler(thread.getLooper());
            worker.post(() -> loop = new RenderLoop(worker, display));
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
            Surface surface = holder.getSurface();
            worker.post(() -> loop.attach(surface, w, h));
        }

        @Override public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            // Android may reveal the new surface as soon as this callback returns.
            long requestedNanos = System.nanoTime();
            runSurfaceTask("redraw", () -> loop.redraw(requestedNanos));
        }

        @Override public void onVisibilityChanged(boolean visible) {
            taps.reset();
            worker.post(() -> loop.setVisible(visible));
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            // Release EGL on its owning thread before Android reuses the Surface.
            runSurfaceTask("release", () -> loop.detach());
            super.onSurfaceDestroyed(holder);
        }

        private void runSurfaceTask(String name, Runnable task) {
            CountDownLatch done = new CountDownLatch(1);
            if (!worker.post(() -> {
                try {
                    task.run();
                } finally {
                    done.countDown();
                }
            })) return;
            // A stalled graphics driver must never block the service indefinitely.
            try {
                if (!done.await(1, TimeUnit.SECONDS)) Log.w(TAG, "Surface " + name + " delayed");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override public void onDestroy() {
            worker.post(() -> {
                loop.detach();
                thread.quitSafely();
            });
            super.onDestroy();
        }

        @Override public WallpaperColors onComputeColors() {
            return new WallpaperColors(Color.valueOf(0xff070b23),
                    Color.valueOf(0xff175799), Color.valueOf(0xfff1af57));
        }

        @Override public void onTouchEvent(MotionEvent event) {
            float x = event.getX(), y = event.getY();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    downX = x;
                    downY = y;
                    moving = false;
                }
                case MotionEvent.ACTION_POINTER_DOWN -> moving = true;
                case MotionEvent.ACTION_MOVE -> moving |= Math.hypot(x - downX, y - downY) >= slop;
                case MotionEvent.ACTION_UP -> {
                    if (!moving && Math.hypot(x - downX, y - downY) < slop
                            && event.getEventTime() - event.getDownTime() < ViewConfiguration.getLongPressTimeout())
                        tap(x, y, event.getEventTime(), false);
                }
                case MotionEvent.ACTION_CANCEL -> moving = true;
            }
        }

        // Some launchers send a command, others relay MotionEvents, some do both.
        @Override public Bundle onCommand(String action, int x, int y, int z, Bundle extras, boolean result) {
            if (WallpaperManager.COMMAND_TAP.equals(action)) tap(x, y, SystemClock.uptimeMillis(), true);
            return null;
        }

        private void tap(float x, float y, long eventTime, boolean command) {
            int n = taps.accept(eventTime, SystemClock.uptimeMillis(), x, y, command);
            long now = SystemClock.elapsedRealtime();
            if (n != 0) worker.post(() -> loop.scene.tap(x, y, now, n == 2));
        }
    }

    /** All rendering, animation time and EGL calls are confined to this handler. */
    private static final class RenderLoop implements Runnable {
        private static final int FIRST_RETRY_MS = 125, MAX_RETRY_MS = 4000;
        final Scene scene = new Scene();
        private final Handler handler;
        private final Context display;
        private final PowerManager power;
        private final GlWindow window = new GlWindow();
        private Surface surface;
        private boolean visible;
        private long nextPowerCheck, lastPresentNanos;
        private long clockSecond;
        private ZoneId zone;
        private boolean use24Hour;
        private int interval = 33, retryMs = FIRST_RETRY_MS;

        RenderLoop(Handler handler, Context display) {
            this.handler = handler;
            this.display = display;
            this.power = display.getSystemService(PowerManager.class);
        }

        void attach(Surface s, int w, int h) {
            detach();
            if (w <= 0 || h <= 0) return;
            surface = s;
            zone = null;
            retryMs = FIRST_RETRY_MS;
            scene.resize(w, h);
            requestFrame();
        }

        void detach() {
            handler.removeCallbacks(this);
            window.close();
            surface = null;
            lastPresentNanos = 0;
        }

        void setVisible(boolean value) {
            visible = value;
            nextPowerCheck = 0;
            if (visible) {
                zone = null;
                retryMs = FIRST_RETRY_MS;
                requestFrame();
            } else {
                handler.removeCallbacks(this);
            }
        }

        void requestFrame() {
            handler.removeCallbacks(this);
            if (surface != null) handler.post(this);
        }

        void redraw(long requestedNanos) {
            // An in-flight frame may already have satisfied this request.
            if (lastPresentNanos != 0 && lastPresentNanos >= requestedNanos) return;
            handler.removeCallbacks(this);
            run();
        }

        private void retrySurface() {
            window.close();
            // A surface can recover without another Android callback. Keep one
            // retry pending while visible. Hide and detach cancel it like a frame.
            if (visible && surface != null) {
                handler.postDelayed(this, retryMs);
                retryMs = Math.min(MAX_RETRY_MS, retryMs * 2);
            }
        }

        @Override public void run() {
            if (surface == null) return;
            if (!surface.isValid()) {
                retrySurface();
                return;
            }
            long start = SystemClock.uptimeMillis();
            try {
                if (!window.ready()) window.open(surface);
                long now = System.currentTimeMillis();
                if (zone == null || now / 1000 != clockSecond) {
                    zone = ZoneId.systemDefault();
                    use24Hour = DateFormat.is24HourFormat(display);
                    clockSecond = now / 1000;
                }
                window.sprites.draw(scene.render(now, zone, use24Hour, SystemClock.elapsedRealtime()));
                window.present();
                lastPresentNanos = System.nanoTime();
                retryMs = FIRST_RETRY_MS;
            } catch (IllegalStateException | IllegalArgumentException e) {
                // Fold and launcher transitions can invalidate an in-flight swap.
                if (retryMs == FIRST_RETRY_MS) Log.w(TAG, "Recreating wallpaper surface", e);
                retrySurface();
                return;
            }
            if (visible) {
                if (start >= nextPowerCheck) {
                    interval = power.isPowerSaveMode() ? 67 : 33;
                    nextPowerCheck = start + 5000;
                }
                // Never put a late frame ahead of pending resize or detach callbacks.
                handler.postAtTime(this, Math.max(SystemClock.uptimeMillis(), start + interval));
            }
        }
    }
}
