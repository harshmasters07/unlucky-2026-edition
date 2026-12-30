package com.unlucky.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.unlucky.GameData;
import com.unlucky.inventory.Item;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ItemDropTest {

    private final ResourceManager rm = GameData.load();

    /** Stage levels run from 1 (Slime Forest) to 38 (Frosty Cave). */
    @ParameterizedTest
    @ValueSource(ints = {1, 3, 4, 9, 10, 24, 38})
    void everyRarityRollGivesAnItem(int level) {
        for (int rarity = 0; rarity < 4; rarity++) {
            Item item = rm.getItem(rarity, level);
            assertNotNull(item, "rarity " + rarity + " at level " + level);
            assertTrue(item.rarity <= rarity);
            assertTrue(item.minLevel <= level && level <= item.maxLevel);
        }
    }

    @Test
    void rolledRarityIsKeptWhenItExists() {
        for (int rarity = 0; rarity < 4; rarity++) {
            assertEquals(rarity, rm.getItem(rarity, 20).rarity);
        }
    }
}
