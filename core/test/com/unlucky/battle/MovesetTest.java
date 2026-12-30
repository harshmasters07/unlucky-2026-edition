package com.unlucky.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.MathUtils;
import com.unlucky.GameData;
import com.unlucky.resource.ResourceManager;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Rolls many seeded move sets, because one lucky roll proves nothing. */
class MovesetTest {

    private final ResourceManager rm = GameData.load();

    private static void assertUsable(Move move, long seed) {
        String where = move.name + " (seed " + seed + ")";
        float min = move.type == 3 ? move.minHeal : move.minDamage;
        float max = move.type == 3 ? move.maxHeal : move.maxDamage;
        assertTrue(min >= 0 && max > 0 && min <= max, where + ": " + min + " to " + max);
    }

    @Test
    void newPlayerGetsFourDifferentUsableMoves() {
        for (long seed = 0; seed < 500; seed++) {
            MathUtils.random.setSeed(seed);
            Moveset set = new Moveset(rm);
            set.reset(10, 16, 75);
            Set<String> names = new HashSet<>();
            for (Move move : set.moveset) {
                assertUsable(move, seed);
                names.add(move.type + move.name);
            }
            assertEquals(4, names.size(), "seed " + seed);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void bossMovesAreUsable(int bossId) {
        for (long seed = 0; seed < 200; seed++) {
            MathUtils.random.setSeed(seed);
            Moveset set = new Moveset(rm);
            set.reset(5, 15, 120, bossId);
            for (Move move : set.moveset) assertUsable(move, seed);
        }
    }
}
