package com.zoraiz.kvstore;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class KeyValueStore {

    private final ConcurrentMap<String, ValueEntry> map = new ConcurrentHashMap<>();

    /**
     * SET key value [EX seconds]
     * - If exSeconds is null => no expiry
     */
    public void set(String key, String value, Long exSeconds) {
        Long expiresAtMs = null;
        if (exSeconds != null) {
            long now = System.currentTimeMillis();
            expiresAtMs = now + exSeconds * 1000L;
        }
        map.put(key, new ValueEntry(value, expiresAtMs));
    }

    /**
     * GET key
     * - Returns null if missing or expired
     */
    public String get(String key) {
        ValueEntry entry = map.get(key);
        if (entry == null) return null;

        long now = System.currentTimeMillis();
        if (entry.isExpired(now)) {
            // Safe removal: only remove if it's still the same entry we saw
            map.remove(key, entry);
            return null;
        }
        return entry.getValue();
    }

    /**
     * DEL key
     * - Returns 1 if removed, 0 if not found (or expired)
     */
    public int del(String key) {
        // If it’s expired, treat as missing and clean up
        ValueEntry entry = map.get(key);
        if (entry == null) return 0;

        long now = System.currentTimeMillis();
        if (entry.isExpired(now)) {
            map.remove(key, entry);
            return 0;
        }

        return map.remove(key) != null ? 1 : 0;
    }

    /**
     * EXPIRE key seconds
     * - Returns 1 if expiry set, 0 if key missing/expired
     */
    public int expire(String key, long seconds) {
        if (seconds < 0) return 0;

        while (true) {
            ValueEntry current = map.get(key);
            if (current == null) return 0;

            long now = System.currentTimeMillis();
            if (current.isExpired(now)) {
                map.remove(key, current);
                return 0;
            }

            long expiresAt = now + seconds * 1000L;
            ValueEntry updated = new ValueEntry(current.getValue(), expiresAt);

            // CAS-style update to avoid race conditions:
            // only replace if no one changed it since we read it
            boolean ok = map.replace(key, current, updated);
            if (ok) return 1;
            // else: someone changed it, retry
        }
    }

    /**
     * TTL key
     * - Returns:
     *   -2 if key does not exist (or is expired)
     *   -1 if key exists but has no associated expire
     *   >=0 seconds to expire otherwise
     */
    public long ttl(String key) {
        ValueEntry entry = map.get(key);
        if (entry == null) return -2;

        long now = System.currentTimeMillis();
        if (entry.isExpired(now)) {
            map.remove(key, entry);
            return -2;
        }

        Long expiresAtMs = entry.getExpiresAtMs();
        if (expiresAtMs == null) return -1;

        long remainingMs = expiresAtMs - now;
        if (remainingMs <= 0) {
            map.remove(key, entry);
            return -2;
        }

        return remainingMs / 1000L; // floor seconds
    }
}
