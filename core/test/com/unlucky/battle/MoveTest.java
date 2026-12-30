package com.unlucky.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MoveTest {

    private static void assertDamage(Move move, float min, float max) {
        assertEquals(min, move.minDamage, 0.001f);
        assertEquals(max, move.maxDamage, 0.001f);
    }

    @Test
    void accurateMoveStaysCloseToTheRoll() {
        Move move = new Move(0, "Jab", 1, 2);
        move.setDamage(24);
        assertDamage(move, 23, 26);
    }

    @Test
    void wideMoveSpreadsFurther() {
        Move move = new Move(1, "Bounce", 1, 3);
        move.setDamage(24);
        assertDamage(move, 12, 30);
    }

    @Test
    void critMoveHasOneBaseDamage() {
        Move move = new Move("Backstab", 4, 50);
        move.setDamage(20);
        assertDamage(move, 15, 15);
    }

    @Test
    void healUsesEveryHitPoint() {
        Move move = new Move("Rest", 1, 2, 10);
        move.setHeal(75); // the player's starting HP, not a multiple of 16
        assertEquals(75 / 16f, move.minHeal, 0.001f);
        assertEquals(75 / 8f, move.maxHeal, 0.001f);
    }

    @Test
    void damageAndHealingDoNotMix() {
        Move heal = new Move("Rest", 1, 2, 10);
        heal.setDamage(24);
        assertDamage(heal, -1, -1);
        Move attack = new Move(0, "Jab", 1, 2);
        attack.setHeal(160);
        assertEquals(-1, attack.minHeal, 0.001f);
    }
}
