/*
 * Copper Kingdom - copper-based weapons and armor with mythic lore mechanics.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.copperkingdom.events;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-free helpers for the lore listener's hot paths: the move-event early exit, the
 * per-player grounding-scan throttle, and radius clamping. Kept Bukkit-free so the logic
 * can be unit tested headlessly.
 */
final class LoreMath {

    /** Largest grounding scan radius honoured; a radius-8 cube is already 4,913 blocks. */
    static final int MAX_GROUNDING_RADIUS = 8;
    /** Largest lightning damage radius honoured. */
    static final int MAX_LIGHTNING_RADIUS = 16;

    private final Map<UUID, Long> lastScanTick = new ConcurrentHashMap<>();

    /** True when a move crossed into a different block (head-only turns return false). */
    static boolean changedBlock(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        return fromX != toX || fromY != toY || fromZ != toZ;
    }

    /** Clamps a configured radius into {@code [0, max]}. */
    static int clampRadius(int configured, int max) {
        return Math.max(0, Math.min(configured, max));
    }

    /**
     * Converts a per-tick chance into the chance for one scan that stands in for
     * {@code ticks} ticks, so throttling the scan doesn't change the average rate.
     */
    static double chanceOverTicks(double perTick, int ticks) {
        if (perTick <= 0) {
            return 0;
        }
        if (perTick >= 1) {
            return 1;
        }
        return 1 - Math.pow(1 - perTick, Math.max(1, ticks));
    }

    /**
     * Returns true (and records the tick) when this player's last grounding scan was at
     * least {@code intervalTicks} ago, or there was none.
     */
    boolean tryScan(UUID player, long nowTick, int intervalTicks) {
        Long last = lastScanTick.get(player);
        if (last != null && nowTick - last < intervalTicks) {
            return false;
        }
        lastScanTick.put(player, nowTick);
        return true;
    }

    void forget(UUID player) {
        lastScanTick.remove(player);
    }

    int tracked() {
        return lastScanTick.size();
    }
}
