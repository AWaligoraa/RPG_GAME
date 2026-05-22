package rpg.game.save;

public class GameSaveData {
    public String mapPath;
    public float playerX;
    public float playerY;

    public int gold;
    public int hp;
    public int maxHp;
    public int exp;
    public int level;

    public boolean grandfatherTalked;
    public boolean swordFound;
    public boolean completed;
    public boolean mysteriousPersonTalked;
    public boolean gateKeyFound;
    public boolean forestUnlocked;

    public SavedItemData[] inventory = new SavedItemData[16];
    public SavedItemData[] equipment = new SavedItemData[5];
}
