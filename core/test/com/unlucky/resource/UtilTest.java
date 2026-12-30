package com.unlucky.resource;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UtilTest {

    @Test
    void everyLevelNeedsMoreExperienceThanTheLast() {
        for (int level = 1; level < 60; level++) {
            assertTrue(Util.calculateMaxExp(level + 1, 3) > Util.calculateMaxExp(level, 3), "level " + level);
        }
    }

    @Test
    void chanceRespectsItsLimits() {
        for (int i = 0; i < 1000; i++) {
            assertFalse(Util.isSuccess(0));
            assertTrue(Util.isSuccess(100));
        }
    }

    @Test
    void deviatedValueStaysInRange() {
        for (int i = 0; i < 1000; i++) {
            int value = Util.getDeviatedRandomValue(10, 2);
            assertTrue(value >= 8 && value <= 12, "got " + value);
        }
    }
}
