package rpg.game.player;

import rpg.game.items.Inventory;
import rpg.game.items.Item;
import rpg.game.items.ItemType;

// Logika walki gracza: damage z broni, armor z ekwipunku i otrzymywanie obrazen.
public class PlayerCombat {
    private static final int EQUIPMENT_SLOTS = 5;
    private static final int ARMOR_PER_DAMAGE_REDUCTION = 10;

    public void refreshCombatStats(PlayerStats stats, Inventory inventory) {
        int damage = calculateDamage(inventory);
        int armor = calculateArmor(inventory);
        int reduction = calculateDamageReduction(armor);
        stats.setCombatStats(damage, armor, reduction);
    }

    public void receiveDamage(PlayerStats stats, int rawDamage) {
        if (stats.isDead() || rawDamage <= 0) {
            return;
        }

        int actualDamage = Math.max(0, rawDamage - stats.getDamageReduction());
        stats.reduceHp(actualDamage);
    }

    private int calculateDamage(Inventory inventory) {
        Item weapon = inventory.getEquipment(Inventory.EQUIP_WEAPON);

        if (weapon != null) {
            return weapon.getValue();
        }

        return 1;
    }

    private int calculateArmor(Inventory inventory) {
        int armor = 0;

        for (int slot = 0; slot < EQUIPMENT_SLOTS; slot++) {
            if (slot == Inventory.EQUIP_WEAPON) {
                continue;
            }

            Item item = inventory.getEquipment(slot);
            if (item != null && isArmorItem(item.getType())) {
                armor += item.getValue();
            }
        }

        return armor;
    }

    private int calculateDamageReduction(int armor) {
        return armor / ARMOR_PER_DAMAGE_REDUCTION;
    }

    private boolean isArmorItem(ItemType type) {
        return type == ItemType.ARMOR
            || type == ItemType.HELMET
            || type == ItemType.BOOTS
            || type == ItemType.SHIELD;
    }
}
