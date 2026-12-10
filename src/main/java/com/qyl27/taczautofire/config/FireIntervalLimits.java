package com.qyl27.taczautofire.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;

/**
 * Resolves the fire interval limiter configured through {@link AutoFireConfig#FIRE_INTERVAL_LIMITS}.
 *
 * <p>Each entry uses the {@code gun_id=milliseconds} form, for example {@code tacz:glock_18c=300}.
 * The special entry {@code *=milliseconds} provides the fallback for every gun that has no entry of
 * its own. A configured interval is a lower bound only: it can slow a gun down but never speed one up,
 * so an interval shorter than the gun's own TACZ data has no effect.
 */
public final class FireIntervalLimits {
    public static final String WILDCARD = "*";

    private static volatile Map<String, Long> cache = Map.of();
    private static List<? extends String> cacheSource;

    private FireIntervalLimits() {
    }

    /**
     * @param gunId          complete TACZ gun ID, such as {@code tacz:ak47}
     * @param naturalInterval the interval TACZ reports for this gun, in milliseconds
     * @return the interval to use, which is never shorter than {@code naturalInterval}
     */
    public static long limit(String gunId, long naturalInterval) {
        long configured = configuredInterval(gunId);
        return configured > naturalInterval ? configured : naturalInterval;
    }

    /**
     * Validates one {@code gun_id=milliseconds} entry from the configuration file.
     */
    public static boolean isValidEntry(Object entry) {
        if (!(entry instanceof String text)) {
            return false;
        }
        int separator = text.indexOf('=');
        if (separator <= 0 || separator == text.length() - 1) {
            return false;
        }
        String id = text.substring(0, separator).trim();
        if (!WILDCARD.equals(id) && (!id.contains(":") || ResourceLocation.tryParse(id) == null)) {
            return false;
        }
        return parseMillis(text.substring(separator + 1)) > 0L;
    }

    private static long configuredInterval(String gunId) {
        List<? extends String> entries = AutoFireConfig.FIRE_INTERVAL_LIMITS.get();
        if (entries != cacheSource) {
            cache = parse(entries);
            cacheSource = entries;
        }
        Map<String, Long> table = cache;
        Long perGun = table.get(gunId);
        if (perGun != null) {
            return perGun;
        }
        Long fallback = table.get(WILDCARD);
        return fallback != null ? fallback : 0L;
    }

    private static Map<String, Long> parse(List<? extends String> entries) {
        Map<String, Long> table = new HashMap<>();
        for (String raw : entries) {
            int separator = raw.indexOf('=');
            if (separator <= 0 || separator == raw.length() - 1) {
                continue;
            }
            String id = raw.substring(0, separator).trim();
            String key;
            if (WILDCARD.equals(id)) {
                key = WILDCARD;
            } else {
                ResourceLocation location = ResourceLocation.tryParse(id);
                if (location == null) {
                    continue;
                }
                key = location.toString();
            }
            long millis = parseMillis(raw.substring(separator + 1));
            if (millis > 0L) {
                table.put(key, millis);
            }
        }
        return Map.copyOf(table);
    }

    private static long parseMillis(String value) {
        try {
            long millis = Long.parseLong(value.trim());
            return millis > 0L ? millis : 0L;
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }
}
