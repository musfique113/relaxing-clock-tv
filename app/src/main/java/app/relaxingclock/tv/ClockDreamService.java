package app.relaxingclock.tv;

import android.service.dreams.DreamService;

public class ClockDreamService extends DreamService {
    private ClockSurface clock;
    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        clock = new ClockSurface(this);
        setContentView(clock);
    }
    @Override public void onDreamingStarted() { super.onDreamingStarted(); if (clock != null) clock.resume(); }
    @Override public void onDreamingStopped() { if (clock != null) clock.pause(); super.onDreamingStopped(); }
    @Override public void onDetachedFromWindow() {
        if (clock != null) { clock.close(); clock = null; }
        super.onDetachedFromWindow();
    }
}
