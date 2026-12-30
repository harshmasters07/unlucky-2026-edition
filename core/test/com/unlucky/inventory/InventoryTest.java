package com.unlucky.inventory;

import static org.junit.jupiter.api.Assertions.*;

import com.badlogic.gdx.utils.Array;
import com.unlucky.GameData;
import com.unlucky.resource.ResourceManager;
import org.junit.jupiter.api.Test;

class InventoryTest {

    private final ResourceManager rm = GameData.load();
    private final Inventory inventory = new Inventory();

    @Test
    void fullInventoryRefusesAnotherItem() {
        for (int i = 0; i < Inventory.NUM_SLOTS; i++) assertTrue(inventory.addItem(rm.getItem(0)));
        assertTrue(inventory.isFull());
        assertFalse(inventory.addItem(rm.getItem(0)));
    }

    @Test
    void takenItemFreesItsSlotForTheNextOne() {
        Item first = rm.getItem(0);
        inventory.addItem(first);
        inventory.addItem(rm.getItem(0));
        assertSame(first, inventory.takeItem(0));
        Item next = rm.getItem(1);
        inventory.addItem(next);
        assertSame(next, inventory.getItem(0));
        assertEquals(0, next.index);
    }

    @Test
    void occupiedSlotIsNotOverwritten() {
        Item kept = rm.getItem(0);
        inventory.addItemAtIndex(kept, 5);
        assertFalse(inventory.addItemAtIndex(rm.getItem(0), 5));
        assertSame(kept, inventory.getItem(5));
    }

    @Test
    void shopItemsCannotBeResoldAtAProfit() {
        for (Array<ShopItem> rarity : rm.shopItems) {
            for (ShopItem item : rarity) assertTrue(item.price > item.sell, item.name);
        }
    }
}
