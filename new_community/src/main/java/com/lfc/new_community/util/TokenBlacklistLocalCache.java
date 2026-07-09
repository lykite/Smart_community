package com.lfc.new_community.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class TokenBlacklistLocalCache {

    private final Map<String, Long> cache = new ConcurrentHashMap<>();

    public TokenBlacklistLocalCache() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "token-blacklist-cleaner");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::cleanExpired, 5, 5, TimeUnit.MINUTES);
    }

    public void add(String key, long expireMs) {
        cache.put(key, System.currentTimeMillis() + expireMs);
    }

    public boolean contains(String key) {
        Long expireAt = cache.get(key);
        if (expireAt == null) return false;
        if (System.currentTimeMillis() > expireAt) {
            cache.remove(key);
            return false;
        }
        return true;
    }

    public void remove(String key) {
        cache.remove(key);
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        cache.entrySet().removeIf(e -> now > e.getValue());
    }
}
