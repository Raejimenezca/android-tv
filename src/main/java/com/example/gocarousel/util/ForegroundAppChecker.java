package com.example.gocarousel.util;

import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;

public class ForegroundAppChecker {

    public static String getForegroundPackageBestEffort(Context ctx) {
        try {
            UsageStatsManager usm = (UsageStatsManager) ctx.getSystemService(Context.USAGE_STATS_SERVICE);
            if (usm == null) return null;

            long end = System.currentTimeMillis();
            long begin = end - 10_000;

            UsageEvents events = usm.queryEvents(begin, end);
            UsageEvents.Event event = new UsageEvents.Event();

            String last = null;
            while (events.hasNextEvent()) {
                events.getNextEvent(event);
                if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                    last = event.getPackageName();
                }
            }
            return last;
        } catch (Throwable t) {
            return null;
        }
    }
}
