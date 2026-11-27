package com.gathin.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

public class ReturnHomeService extends AccessibilityService {
    private static final String AMAZON_LAUNCHER = "com.amazon.tv.launcher";
    private static final long RETURN_DELAY_MS = 2500;

    private boolean externalAppSeen = false;
    private long lastReturnAttempt = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        CharSequence packageName = event.getPackageName();
        if (packageName == null) {
            return;
        }

        String currentPackage = packageName.toString();

        if (getPackageName().equals(currentPackage)) {
            externalAppSeen = false;
            return;
        }

        if (AMAZON_LAUNCHER.equals(currentPackage)) {
            if (!externalAppSeen) {
                return;
            }

            long now = SystemClock.elapsedRealtime();
            if (now - lastReturnAttempt < RETURN_DELAY_MS) {
                return;
            }

            externalAppSeen = false;
            lastReturnAttempt = now;

            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.setPackage(getPackageName());
            home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

            try {
                startActivity(home);
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // Fire OS may restrict background activity launches.
            }
            return;
        }

        externalAppSeen = true;
    }

    @Override
    public void onInterrupt() {
    }
}
