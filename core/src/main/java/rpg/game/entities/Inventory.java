package rpg.game.entities;

public class Inventory {
    public static final int INVENTORY_SIZE = 18;

    private Item[] items;

    public Inventory() {
        items = new Item[INVENTORY_SIZE];
    }

    public Item[] getItems() {
        return items;
    }

    public Item getItem(int slot) {
        if (slot >= 0 && slot < items.length) {
            return items[slot];
        }
        return null;
    }

    public boolean addItem(Item item) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                items[i] = item;
                return true;
            }
        }
        return false;
    }

    public void removeItem(int slot) {
        if (slot >= 0 && slot < items.length) {
            items[slot] = null;
        }
    }

    public void setItemInSlot(int slot, Item item) {
        if (slot >= 0 && slot < items.length) {
            items[slot] = item;
        }
    }
}
