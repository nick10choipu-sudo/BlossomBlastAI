package com.blossomblast.ai;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/**
 * User-enabled accessibility entry point.
 * The service is intentionally passive in this foundation build:
 * no taps or game actions are issued until a tested game-analysis module exists.
 */
public class BlossomAccessibilityService extends AccessibilityService {
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Reserved for the future board-recognition and move-selection module.
    }

    @Override
    public void onInterrupt() {
        // No ongoing operation to interrupt in the foundation build.
    }
}
