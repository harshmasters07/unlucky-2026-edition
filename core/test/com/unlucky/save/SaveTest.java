package com.unlucky.save;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.unlucky.HeadlessGame;
import com.unlucky.inventory.Item;
import com.unlucky.inventory.Shop;
import com.unlucky.main.Unlucky;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

class SaveTest {

    @TempDir
    Path saves;
    private Unlucky game;

    @BeforeEach
    void startGame() {
        game = HeadlessGame.start(saves);
    }

    /** An equip from the shop, enchanted three times and with a scroll's bonus on it. */
    private Item enchantedEquip() {
        Item item = new Shop(game.rm).items.get(1).first();
        for (int i = 0; i < 3; i++) item.enchant();
        item.bonusEnchantChance = 20;
        return item;
    }

    /** An equip dropped by an enemy, enchanted once. */
    private Item enchantedDrop() {
        Item item = game.rm.getItem(0, 1);
        while (item.type < 2 || item.type > 9) item = game.rm.getItem(0, 1);
        item.adjust(5);
        item.enchant();
        return item;
    }

    private static void assertSameEnchants(Item expected, Item actual) {
        assertEquals(expected.labelName, actual.labelName);
        assertEquals(expected.enchants, actual.enchants);
        assertEquals(expected.enchantCost, actual.enchantCost);
        assertEquals(expected.bonusEnchantChance, actual.bonusEnchantChance);
        assertEquals(expected.mhp, actual.mhp);
        assertEquals(expected.rarity, actual.rarity);
    }

    @Test
    void wornItemKeepsItsEnchantsAfterARestart() {
        Item worn = enchantedEquip();
        game.player.equips.addEquip(worn);
        game.save.save();
        Unlucky restarted = HeadlessGame.start(saves);
        assertSameEnchants(worn, restarted.player.equips.getEquipAt(worn.type - 2));
    }

    @Test
    void bagItemKeepsItsEnchantsAfterARestart() {
        Item inBag = enchantedEquip();
        game.player.inventory.addItem(inBag);
        game.save.save();
        Unlucky restarted = HeadlessGame.start(saves);
        assertSameEnchants(inBag, restarted.player.inventory.getItem(inBag.index));
    }

    @Test
    void droppedItemsKeepTheirEnchantsAfterARestart() {
        Item worn = enchantedDrop();
        Item inBag = enchantedDrop();
        game.player.equips.addEquip(worn);
        game.player.inventory.addItem(inBag);
        game.save.save();
        Unlucky restarted = HeadlessGame.start(saves);
        assertSameEnchants(worn, restarted.player.equips.getEquipAt(worn.type - 2));
        assertSameEnchants(inBag, restarted.player.inventory.getItem(inBag.index));
    }
}
