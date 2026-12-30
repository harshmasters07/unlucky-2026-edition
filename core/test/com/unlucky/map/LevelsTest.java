package com.unlucky.map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;
import com.unlucky.HeadlessGame;
import com.unlucky.entity.enemy.Boss;
import com.unlucky.resource.ResourceManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

class LevelsTest {

    private static ResourceManager rm;

    @BeforeAll
    static void startGame(@TempDir Path saves) {
        rm = HeadlessGame.start(saves).rm;
    }

    static List<String> levels() {
        List<String> names = new ArrayList<>();
        for (int world = 0; world < rm.worlds.size; world++) {
            for (int level = 0; level < rm.worlds.get(world).numLevels; level++) names.add("w" + world + "_l" + level);
        }
        return names;
    }

    @ParameterizedTest
    @MethodSource("levels")
    void playerCanReachTheExit(String level) {
        assertTrue(exitReachable(load(level), true), level + " cannot be finished");
    }

    @ParameterizedTest
    @ValueSource(strings = {"w0_l13", "w1_l10", "w2_l12"})
    void bossGuardsTheExit(String level) {
        assertFalse(exitReachable(load(level), false), level + " can be finished without fighting the boss");
    }

    private static TileMap load(String level) {
        return new TileMap(16, "maps/" + level + ".txt", new Vector2(), rm);
    }

    /**
     * Tries every way the player can go, by the rules of Player.handleSpecialTiles: arrows push, ice slides, and a
     * tile with a random direction may send the player any way it allows. The outer border is out of bounds.
     */
    private static boolean exitReachable(TileMap map, boolean bossBeaten) {
        // One entry for each tile and the direction the player came in, because ice and random tiles depend on it.
        boolean[] seen = new boolean[map.tileMap.length * 4];
        Deque<Integer> open = new ArrayDeque<>();
        open.add(4 * ((int) map.playerSpawn.y * map.mapWidth + (int) map.playerSpawn.x));
        while (!open.isEmpty()) {
            int state = open.remove();
            int at = state / 4;
            int x = at % map.mapWidth;
            int y = at / map.mapWidth;
            Tile tile = map.tileMap[at];
            boolean outside = x < 1 || y < 1 || x >= map.mapWidth - 1 || y >= map.mapHeight - 1;
            boolean boss = tile.getEntity() instanceof Boss;
            if (seen[state] || outside || tile.isBlocked() || (boss && !bossBeaten)) continue;
            seen[state] = true;
            if (tile.isEnd()) return true;
            int[] next = {at - map.mapWidth, at + map.mapWidth, at + 1, at - 1};
            for (int direction : directionsFrom(map, tile, next, state % 4)) open.add(4 * next[direction] + direction);
            if (tile.isTeleport()) {
                for (int i = 0; i < map.tileMap.length; i++) if (map.tileMap[i].isTeleport()) open.add(4 * i);
            }
        }
        return false;
    }

    /** Directions are numbered as in Player: 0 down, 1 up, 2 right, 3 left. */
    private static List<Integer> directionsFrom(TileMap map, Tile tile, int[] next, int cameIn) {
        int back = cameIn ^ 1;
        if (tile.isDown()) return List.of(0);
        if (tile.isUp()) return List.of(1);
        if (tile.isRight()) return List.of(2);
        if (tile.isLeft()) return List.of(3);
        if (tile.isChange()) return List.of(cameIn, back);
        if (tile.isIce() && !map.tileMap[next[cameIn]].isBlocked()) return List.of(cameIn);
        List<Integer> any = new ArrayList<>(List.of(0, 1, 2, 3));
        if (tile.isInAndOut()) any.remove(Integer.valueOf(back));
        return any;
    }
}
