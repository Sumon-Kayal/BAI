package com.sumon.bundleapp.installer.utils;

import java.util.concurrent.ConcurrentHashMap;

public final class MapBackedLocker<T> implements Locker<T> {
    private final ConcurrentHashMap<T, Object> mLocks = new ConcurrentHashMap<>();

    private MapBackedLocker() {
    }

    public static <T> MapBackedLocker<T> create() {
        return new MapBackedLocker<>();
    }

    @Override
    public Object getLockFor(T key) {
        Object existing = mLocks.get(key);
        if (existing != null)
            return existing;

        // putIfAbsent is atomic and available on Android 6, unlike computeIfAbsent.
        Object created = new Object();
        existing = mLocks.putIfAbsent(key, created);
        return existing != null ? existing : created;
    }

    @Override
    public void clearLock(T key) {
        mLocks.remove(key);
    }
}
