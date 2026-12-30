package com.unlucky.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.unlucky.HeadlessGame;
import com.unlucky.inventory.Item;
import com.unlucky.inventory.Shop;
import com.unlucky.inventory.ShopItem;
import com.unlucky.main.Unlucky;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

class ShopScreenTest {

    /** Buys one of everything through the shop screen and compares it with the game's data file. */
    @Test
    void boughtItemMatchesTheGameData(@TempDir Path saves) throws ReflectiveOperationException {
        Unlucky game = HeadlessGame.start(saves);
        game.player.addGold(Integer.MAX_VALUE / 2);
        Map<String, ShopItem> data = new HashMap<>();
        for (var rarity : game.rm.shopItems) for (ShopItem item : rarity) data.put(item.name, item);
        for (var tab : new Shop(game.rm).items) {
            for (ShopItem shown : tab) {
                game.player.inventory.clear();
                buy(game.shopScreen, shown);
                Item bought = game.player.inventory.getItem(0);
                assertEquals(stats(data.remove(shown.name)), stats(bought), shown.name);
            }
        }
        assertEquals(Set.of(), data.keySet(), "not for sale");
    }

    private static String stats(Item i) {
        return String.format("type %d rarity %d hp %d exp %d mhp %d dmg %d acc %d sell %d enchant chance +%d%%",
            i.type, i.rarity, i.hp, i.exp, i.mhp, i.dmg, i.acc, i.sell, i.eChance);
    }

    private static void buy(ShopScreen shop, ShopItem item) throws ReflectiveOperationException {
        Field selected = ShopScreen.class.getDeclaredField("currentShopItem");
        selected.setAccessible(true);
        selected.set(shop, item);
        Method buy = ShopScreen.class.getDeclaredMethod("buy");
        buy.setAccessible(true);
        buy.invoke(shop);
        for (Actor actor : shop.getStage().getActors().toArray(Actor.class)) {
            if (actor instanceof Dialog dialog) {
                dialog.remove();
                if (dialog.getTitleLabel().textEquals("BUY")) {
                    Method answer = dialog.getClass().getDeclaredMethod("result", Object.class);
                    answer.setAccessible(true);
                    answer.invoke(dialog, "yes");
                }
            }
        }
    }
}
