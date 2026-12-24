package com.sumon.bundleapp.installer.utils;

import android.app.Notification;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;

/**
 * Manages delaying notification to avoid going over notifications per second limit
 */
public class NotificationHelper {
    private static final String TAG = "NotificationHelper";
    private static final long NOTIFICATION_CD = 1000 / 4;

    private static NotificationHelper sInstance;

    private final NotificationManagerCompat mNotificationManager;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private long mLastNotificationTime = 0;

    public static NotificationHelper getInstance(Context context) {
        synchronized (NotificationHelper.class) {
            return sInstance != null ? sInstance : new NotificationHelper(context);
        }
    }

    private NotificationHelper(Context c) {
        mNotificationManager = NotificationManagerCompat.from(c.getApplicationContext());
        sInstance = this;
    }

    /**
     * Post notification when possible or skip it, if it is skipable
     *
     * @param id           id of the notification
     * @param notification notification to post
     * @param skipable     if notification can be skipped (such as progress notifications)
     */
    public void notify(int id, Notification notification, boolean skipable) {
        notify(null, id, notification, skipable);
    }

    /**
     * Post notification when possible or skip it, if it is skipable
     *
     * @param tag          tag on the notification
     * @param id           id of the notification
     * @param notification notification to post
     * @param skipable     if notification can be skipped (such as progress notifications)
     */
    public synchronized void notify(@Nullable String tag, int id, Notification notification, boolean skipable) {
        long timeSinceLastNotification = SystemClock.uptimeMillis() - mLastNotificationTime;

        if (timeSinceLastNotification < NOTIFICATION_CD) {
            if (!skipable) {
                mHandler.postAtTime(() -> postNotification(tag, id, notification), mLastNotificationTime + NOTIFICATION_CD);
                mLastNotificationTime = mLastNotificationTime + NOTIFICATION_CD;
            }
            return;
        }

        mLastNotificationTime = SystemClock.uptimeMillis();
        postNotification(tag, id, notification);
    }

    private void postNotification(@Nullable String tag, int id, Notification notification) {
        // Permission can be denied or revoked after a backup starts or a
        // notification is queued. Failing to post must not interrupt the backup.
        try {
            mNotificationManager.notify(tag, id, notification);
        } catch (SecurityException e) {
            Log.w(TAG, "Notification permission unavailable", e);
        }
    }

    public void cancel(@Nullable String tag, int id) {
        mNotificationManager.cancel(tag, id);
    }

    public void cancel(int id) {
        cancel(null, id);
    }

}
