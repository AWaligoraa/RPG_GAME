package rpg.game.entities;

public class Inventory {
    public static final int INVENTORY_SIZE = 16;

    public static final int EQUIP_HELMET = 0;
    public static final int EQUIP_ARMOR = 1;
    public static final int EQUIP_BOOTS = 2;
    public static final int EQUIP_WEAPON = 3;
    public static final int EQUIP_SHIELD = 4;

    private Item[] items;
    private Item[] equipment;

    public Inventory() {
        items = new Item[INVENTORY_SIZE];
        equipment = new Item[5];
    }

    public Item[] getItems() { return items; }

    public Item getItem(int slot) {
        if (slot >= 0 && slot < items.length) return items[slot];
        return null;
    }

    public Item getEquipment(int slot) {
        if (slot >= 0 && slot < equipment.length) return equipment[slot];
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
        if (slot >= 0 && slot < items.length) items[slot] = null;
    }

    public void swapItems(int slotA, int slotB) {
        if (slotA >= 0 && slotA < items.length && slotB >= 0 && slotB < items.length) {
            Item temp = items[slotA];
            items[slotA] = items[slotB];
            items[slotB] = temp;
        }
    }

    public boolean canEquip(Item item, int equipSlot) {
        if (item == null) return true;

        switch (equipSlot) {
            case EQUIP_HELMET: return item.getType() == ItemType.HELMET;
            case EQUIP_ARMOR: return item.getType() == ItemType.ARMOR;
            case EQUIP_BOOTS: return item.getType() == ItemType.BOOTS;
            case EQUIP_WEAPON: return item.getType() == ItemType.WEAPON;
            case EQUIP_SHIELD: return item.getType() == ItemType.SHIELD;
            default: return false;
        }
    }

    public void swapInventoryWithEquip(int invSlot, int equipSlot) {
        Item invItem = items[invSlot];
        Item eqItem = equipment[equipSlot];

        if (invItem != null && !canEquip(invItem, equipSlot)) {
            System.out.println("BLAD: Nie mozesz zalozyc tego przedmiotu w tym miejscu!");
            return;
        }

        items[invSlot] = eqItem;
        equipment[equipSlot] = invItem;
    }

    public void clearAll() {
        for (int i = 0; i < items.length; i++) {
            items[i] = null;
        }
        for (int i = 0; i < equipment.length; i++) {
            equipment[i] = null;
        }
    }

    public void setItem(int slot, Item item) {
        if (slot >= 0 && slot < items.length) {
            items[slot] = item;
        }
    }

    public void setEquipment(int slot, Item item) {
        if (slot >= 0 && slot < equipment.length) {
            equipment[slot] = item;
        }
    }

    public void removeItemByName(String itemName) {
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null && items[i].getName().equals(itemName)) {
                items[i] = null;
                break;
            }
        }
    }
}
