package com.example.autoclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import java.util.ArrayList;
import java.util.List;

public class ClickService extends AccessibilityService {
    static ClickService instance;
    Handler handler = new Handler(Looper.getMainLooper());
    List<int[]> steps = new ArrayList<>();
    int index = 0;
    boolean running = false;

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(Intent intent) {
        instance = null;
        stop();
        return super.onUnbind(intent);
    }

    void start(List<int[]> s) {
        steps = s;
        index = 0;
        running = true;
        next();
    }

    void stop() {
        running = false;
        handler.removeCallbacksAndMessages(null);
    }

    void next() {
        if (!running || steps.isEmpty()) return;
        int[] s = steps.get(index);
        index = (index + 1) % steps.size();
        Path p = new Path();
        p.moveTo(s[0], s[1]);
        GestureDescription g = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p, 0, 50))
            .build();
        dispatchGesture(g, null, null);
        handler.postDelayed(this::next, s[2]);
    }
}
