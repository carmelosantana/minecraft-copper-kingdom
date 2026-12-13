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

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoreMathTest {

    @Test
    void headOnlyAndSubBlockMovesAreIgnored() {
        assertFalse(LoreMath.changedBlock(10, 64, -3, 10, 64, -3));
        assertTrue(LoreMath.changedBlock(10, 64, -3, 11, 64, -3));
        assertTrue(LoreMath.changedBlock(10, 64, -3, 10, 65, -3));
        assertTrue(LoreMath.changedBlock(10, 64, -3, 10, 64, -4));
    }

    @Test
    void scanIsThrottledPerPlayer() {
        LoreMath throttle = new LoreMath();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        assertTrue(throttle.tryScan(a, 100, 10));
        assertFalse(throttle.tryScan(a, 105, 10));
        assertTrue(throttle.tryScan(b, 105, 10), "throttle is per player");
        assertTrue(throttle.tryScan(a, 110, 10));
    }

    @Test
    void forgetDropsThePlayer() {
        LoreMath throttle = new LoreMath();
        UUID a = UUID.randomUUID();
        throttle.tryScan(a, 1, 10);
        throttle.forget(a);
        assertEquals(0, throttle.tracked());
    }

    @Test
    void radiiAreClamped() {
        assertEquals(8, LoreMath.clampRadius(500, LoreMath.MAX_GROUNDING_RADIUS));
        assertEquals(0, LoreMath.clampRadius(-3, LoreMath.MAX_GROUNDING_RADIUS));
        assertEquals(2, LoreMath.clampRadius(2, LoreMath.MAX_LIGHTNING_RADIUS));
    }

    @Test
    void chanceScalesWithThrottleInterval() {
        assertEquals(0.01, LoreMath.chanceOverTicks(0.01, 1), 1e-9);
        assertEquals(1 - Math.pow(0.99, 10), LoreMath.chanceOverTicks(0.01, 10), 1e-9);
        assertEquals(0, LoreMath.chanceOverTicks(0, 10));
        assertEquals(1, LoreMath.chanceOverTicks(2, 10));
    }
}
