package rpg.game.player;

// statystyki HP, EXP, gold, damage, armor i redukcja obrazen.
public class PlayerStats {
    private static final int EXP_PER_LEVEL = 100;
    private static final int HP_PER_LEVEL = 5;
    private static final int DAMAGE_PER_LEVEL = 1;

    private int gold = 4000;
    private int hp = 100;
    private int maxHp = 100;
    private int exp = 0;
    private int level = 1;
    private int requiredExp = calculateRequiredExp(level);

    private int damage = 1;
    private int armor = 0;
    private int damageReduction = 0;

    private boolean levelUpNotificationPending = false;

    public void applySaveState(int savedGold, int savedHp, int savedMaxHp, int savedExp, int savedLevel) {
        gold = Math.max(0, savedGold);
        maxHp = Math.max(1, savedMaxHp);
        hp = Math.max(0, Math.min(savedHp, maxHp));
        exp = Math.max(0, savedExp);
        level = Math.max(1, savedLevel);
        requiredExp = calculateRequiredExp(level);
    }

    public void setCombatStats(int damage, int armor, int damageReduction) {
        this.damage = Math.max(0, damage) + getLevelDamageBonus();
        this.armor = Math.max(0, armor);
        this.damageReduction = Math.max(0, damageReduction);
    }

    public void addGold(int amount) {
        gold = Math.max(0, gold + amount);
    }

    public void removeGold(int amount) {
        gold = Math.max(0, gold - amount);
    }

    public void heal(int amount) {
        if (hp <= 0 || amount <= 0) {
            return;
        }

        hp = Math.min(maxHp, hp + amount);
    }

    public void reduceHp(int amount) {
        if (amount <= 0) {
            return;
        }

        hp = Math.max(0, hp - amount);
    }

    public void addExp(int amount) {
        if (amount <= 0) {
            return;
        }

        exp += amount;

        while (exp >= requiredExp) {
            exp -= requiredExp;
            level++;

            // Co level zwiekszamy maksymalne HP i leczymy gracza do pelna.
            this.maxHp += HP_PER_LEVEL;
            this.hp = this.maxHp;

            requiredExp = calculateRequiredExp(level);
            levelUpNotificationPending = true;
        }
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean consumeLevelUpNotification() {
        if (!levelUpNotificationPending) {
            return false;
        }

        levelUpNotificationPending = false;
        return true;
    }

    public int getGold() { return gold; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getExp() { return exp; }
    public int getRequiredExp() { return requiredExp; }
    public int getLevel() { return level; }
    public int getDamage() { return damage; }
    public int getArmor() { return armor; }
    public int getDamageReduction() { return damageReduction; }

    private int calculateRequiredExp(int level) {
        return level * EXP_PER_LEVEL;
    }

    private int getLevelDamageBonus() {
        return (level - 1) * DAMAGE_PER_LEVEL;
    }
}
