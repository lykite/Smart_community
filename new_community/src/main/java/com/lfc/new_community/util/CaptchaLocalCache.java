package com.lfc.new_community.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class CaptchaLocalCache {

    private final Map<String, CacheItem> cache = new ConcurrentHashMap<>();

    public CaptchaLocalCache() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "captcha-cache-cleaner");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::cleanExpired, 30, 30, TimeUnit.SECONDS);
    }

    public void put(String key, String value, long expireMs) {
        cache.put(key, new CacheItem(value, System.currentTimeMillis() + expireMs));
    }

    public String get(String key) {
        CacheItem item = cache.get(key);
        if (item == null) return null;
        if (System.currentTimeMillis() > item.expireAt) {
            cache.remove(key);
            return null;
        }
        return item.value;
    }

    public void delete(String key) {
        cache.remove(key);
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> now > e.getValue().expireAt);
    }

    private static class CacheItem {
        final String value;
        final long expireAt;

        CacheItem(String value, long expireAt) {
            this.value = value;
            this.expireAt = expireAt;
        }
    }
}
