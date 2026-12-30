package com.unlucky.inventory;

import com.badlogic.gdx.utils.Array;
import com.unlucky.resource.ResourceManager;

/**
 * A shop selling potions and unique equips
 * The shop contains everything from beginner equips to endgame equips
 *
 * @author Ming Li
 */
public class Shop {

    // items sold separated by type
    // 0 - misc, 1 - equips, 2 - accessories (rings and necklaces)
    public Array<Array<ShopItem>> items;

    public Shop(ResourceManager rm) {
        items = new Array<Array<ShopItem>>();
        for (int i = 0; i < 3; i++) items.add(new Array<ShopItem>());

        // fill shop items with items
        for (int rarity = 0; rarity < rm.shopItems.size; rarity++) {
            for (int i = 0; i < rm.shopItems.get(rarity).size; i++) {
                ShopItem item = rm.shopItems.get(rarity).get(i);
                int tab = 0;
                if (item.type >= 2 && item.type <= 6) tab = 1;
                else if (item.type >= 7 && item.type <= 9) tab = 2;
                items.get(tab).add(item.copy(rm));
            }
        }
    }

}
