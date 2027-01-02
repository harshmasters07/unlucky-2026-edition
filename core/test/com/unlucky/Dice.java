package com.unlucky;

import com.badlogic.gdx.math.MathUtils;

import java.util.Random;

/** Loads the dice while one action runs. */
public final class Dice {

    private Dice() {}

    /** The rolls come out as given, and the last one repeats. A chance of p% succeeds on a roll below p. */
    public static void rolling(Runnable action, int... rolls) {
        Random fair = MathUtils.random;
        MathUtils.random = new Random() {
            private int next = 0;

            @Override
            public int nextInt(int sides) {
                return Math.min(rolls[Math.min(next++, rolls.length - 1)], sides - 1);
            }
        };
        try {
            action.run();
        } finally {
            MathUtils.random = fair;
        }
    }
}
