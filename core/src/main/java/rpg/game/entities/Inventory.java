package rpg.game.entities;

public class Inventory {
    public static final int INVENTORY_SIZE = 16;

    // Stałe dla miejsc na ciele
    public static final int EQUIP_HELMET = 0;
    public static final int EQUIP_ARMOR = 1;
    public static final int EQUIP_BOOTS = 2;
    public static final int EQUIP_WEAPON = 3;
    public static final int EQUIP_SHIELD = 4;

    private Item[] items;
    private Item[] equipment; // NOWE: Założone przedmioty

    public Inventory() {
        items = new Item[INVENTORY_SIZE];
        equipment = new Item[5]; // 5 miejsc na postaci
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
        if (item == null) return true; // Puste pole zawsze można zamienić

        //Przy tworzeniu itemów w sklepie musisz używać tych typów!
        switch (equipSlot) {
            case EQUIP_HELMET: return item.type.equals("HELMET");
            case EQUIP_ARMOR: return item.type.equals("ARMOR");
            case EQUIP_BOOTS: return item.type.equals("BOOTS");
            case EQUIP_WEAPON: return item.type.equals("WEAPON");
            case EQUIP_SHIELD: return item.type.equals("SHIELD");
            default: return false;
        }
    }

    public void swapInventoryWithEquip(int invSlot, int equipSlot) {
        Item invItem = items[invSlot];
        Item eqItem = equipment[equipSlot];

        if (invItem != null && !canEquip(invItem, equipSlot)) {
            System.out.println("BŁĄD: Nie możesz założyć tego przedmiotu w tym miejscu!");
            return;
        }

        // Zmieniamy miejscami
        items[invSlot] = eqItem;
        equipment[equipSlot] = invItem;
    }

    public void removeItemByName(String itemName) {
        for (int i = 0; i < items.length; i++) {
            // Najpierw sprawdzamy, czy w ogóle coś w tym okienku jest (!= null)
            if (items[i] != null && items[i].getName().equals(itemName)) {
                items[i] = null;
                break;
            }
        }
    }

    public void removeItemByIndex(int index) {
        if (index >= 0 && index < items.length) { // lub items.size jeśli używasz libgdx Array
            items[index] = null; // lub items.removeIndex(index)
        }
    }
}
