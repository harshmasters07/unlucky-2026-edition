package com.unlucky.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.badlogic.gdx.math.Vector2;
import com.unlucky.Dice;
import com.unlucky.Finger;
import com.unlucky.HeadlessGame;
import com.unlucky.inventory.Item;
import com.unlucky.inventory.Shop;
import com.unlucky.inventory.ShopItem;
import com.unlucky.main.Unlucky;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

class BagTest {

    private static final int FAIL = 99;
    private static final int DESTROYED = 0;
    private static final int GOLD = 1_000_000;

    @TempDir
    Path saves;
    private Unlucky game;
    private Item equip;
    private Item scroll;

    @BeforeEach
    void startGame() {
        game = HeadlessGame.start(saves);
        for (var tab : new Shop(game.rm).items) {
            for (ShopItem item : tab) {
                if (equip == null && item.type >= 2 && item.type <= 9) equip = item;
                if (scroll == null && item.type == 10) scroll = item;
            }
        }
        game.player.setGold(GOLD);
    }

    private Finger openBagInMenu() {
        game.setScreen(game.inventoryScreen);
        game.inventoryScreen.getStage().act(1);
        game.inventoryScreen.getStage().act(1);
        game.inventoryUI.update(0);
        return new Finger(game.inventoryScreen.getStage());
    }

    private Finger openBagInLevel() {
        game.gameScreen.init(0, 0);
        game.setScreen(game.gameScreen);
        game.inventoryUI.init(false, null);
        game.inventoryUI.start();
        for (int i = 0; i < 300; i++) game.inventoryUI.update(1 / 60f);
        return new Finger(game.inventoryUI.getStage());
    }

    private Unlucky restart() {
        return HeadlessGame.start(saves);
    }

    private void enchant(int... rolls) {
        game.player.inventory.addItem(equip);
        game.save.save();
        Finger finger = openBagInMenu();
        finger.tap(equip.actor);
        finger.tap("ENCHANT FOR");
        Dice.rolling(() -> finger.tap("Yes"), rolls);
    }

    private void dragScrollOntoEquip(String answer) {
        game.player.inventory.addItem(equip);
        game.player.inventory.addItem(scroll);
        Finger finger = openBagInMenu();
        finger.drag(scroll.actor, Finger.middle(equip.actor));
        finger.tap(answer);
    }

    @Test
    void wornItemCannotBeDraggedOffInsideALevel() {
        game.player.equips.addEquip(equip);
        Finger finger = openBagInLevel();
        finger.drag(equip.actor, new Vector2(150, 40));
        assertSame(equip, game.player.equips.getEquipAt(equip.type - 2));
        for (Item item : game.player.inventory.items) assertNull(item);
    }

    @Test
    void wornItemCanBeDraggedOffInTheMenu() {
        game.player.equips.addEquip(equip);
        Finger finger = openBagInMenu();
        finger.drag(equip.actor, new Vector2(150, 40));
        assertNull(game.player.equips.getEquipAt(equip.type - 2));
        assertSame(equip, game.player.inventory.getItem(equip.index));
    }

    @Test
    void scrollThatWasNotUsedIsStillThereAfterARestart() {
        dragScrollOntoEquip("No");
        assertNotNull(restart().player.inventory.getItem(1));
    }

    @Test
    void usedScrollIsGoneAndItsBonusStays() {
        dragScrollOntoEquip("Yes");
        Unlucky restarted = restart();
        assertNull(restarted.player.inventory.getItem(1));
        assertEquals(scroll.eChance, restarted.player.inventory.getItem(0).bonusEnchantChance);
    }

    @Test
    void failedEnchantStillCostsGoldAfterARestart() {
        int cost = equip.enchantCost;
        enchant(FAIL, FAIL);
        Unlucky restarted = restart();
        assertNotNull(restarted.player.inventory.getItem(0));
        assertEquals(GOLD - cost, restarted.player.getGold());
    }

    @Test
    void destroyedItemStaysDestroyedAfterARestart() {
        enchant(FAIL, DESTROYED);
        assertNull(restart().player.inventory.getItem(0));
    }
}
