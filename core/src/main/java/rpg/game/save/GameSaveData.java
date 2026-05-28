package rpg.game.save;

// Prosta struktura danych zapisywana do pliku save.json.
public class GameSaveData {
    public String mapPath;
    public float playerX;
    public float playerY;

    public int gold;
    public int hp;
    public int maxHp;
    public int exp;
    public int level;

    // Stare pola zostaja tylko dla kompatybilnosci ze starszymi zapisami.
    public boolean grandfatherTalked;
    public boolean swordFound;
    public boolean completed;
    public boolean mysteriousPersonTalked;
    public boolean gateKeyFound;
    public boolean forestUnlocked;

    // Nowy zapis questow: kazdy quest zapisuje swoje id i flagi.
    public SavedQuestData[] quests = new SavedQuestData[0];

    // Zapis itemow w plecaku i zalozonym ekwipunku.
    public SavedItemData[] inventory = new SavedItemData[16];
    public SavedItemData[] equipment = new SavedItemData[5];
}
