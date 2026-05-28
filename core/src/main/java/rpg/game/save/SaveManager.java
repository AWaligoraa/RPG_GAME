package rpg.game.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Json;
import rpg.game.items.Inventory;
import rpg.game.items.Item;
import rpg.game.items.ItemType;
import rpg.game.player.Player;
import rpg.game.quest.GraveyardQuest;
import rpg.game.quest.OldManQuest;
import rpg.game.quest.QuestState;

// Zapisuje i wczytuje stan gry: gracza, questy, inventory i ekwipunek.
public final class SaveManager {
    private static final String SAVE_FILE = "save.json";
    private static final Json JSON = new Json();

    private SaveManager() {
    }

    // Sprawdza, czy istnieje plik zapisu.
    public static boolean hasSave() {
        return Gdx.files.local(SAVE_FILE).exists();
    }

    // Usuwa zapis, np. po smierci gracza i rozpoczeciu gry od nowa.
    public static void deleteSave() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    // Zapisuje gotowe dane gry do save.json.
    public static void save(GameSaveData data) {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(JSON.prettyPrint(data), false);
        Gdx.app.log("SaveManager", "Gra zapisana.");
    }

    // Wczytuje dane gry z save.json.
    public static GameSaveData load() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }
        return JSON.fromJson(GameSaveData.class, file);
    }

    // Buduje obiekt zapisu z aktualnego stanu gry.
    public static GameSaveData createFrom(Player player, QuestState questState, String mapPath) {
        GameSaveData data = new GameSaveData();
        data.mapPath = mapPath;
        data.playerX = player.getX();
        data.playerY = player.getY();
        data.gold = player.getGold();
        data.hp = player.getHp();
        data.maxHp = player.getMaxHp();
        data.exp = player.getExp();
        data.level = player.getLevel();

        data.quests = questState.createSaveData();

        Inventory inventory = player.getInventory();
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            data.inventory[i] = toSavedItem(inventory.getItem(i));
        }
        for (int i = 0; i < 5; i++) {
            data.equipment[i] = toSavedItem(inventory.getEquipment(i));
        }
        return data;
    }

    // Naklada zapis na aktualne obiekty gry po wybraniu "kontynuuj".
    public static void applyTo(Player player, QuestState questState, GameSaveData data, Texture iconsTexture) {
        player.applySaveState(data.playerX, data.playerY, data.gold, data.hp, data.maxHp, data.exp, data.level);

        if (data.quests != null && data.quests.length > 0) {
            questState.applySaveData(data.quests);
        } else {
            // Fallback dla starych zapisow sprzed generycznego zapisu questow.
            questState.getQuest(OldManQuest.class).setSaveState(data.grandfatherTalked, data.swordFound, data.completed);
            questState.getQuest(GraveyardQuest.class).setSaveState(data.mysteriousPersonTalked, data.gateKeyFound, data.forestUnlocked);
        }

        Inventory inventory = player.getInventory();
        inventory.clearAll();
        for (int i = 0; i < data.inventory.length && i < Inventory.INVENTORY_SIZE; i++) {
            inventory.setItem(i, fromSavedItem(data.inventory[i], iconsTexture));
        }
        for (int i = 0; i < data.equipment.length && i < 5; i++) {
            inventory.setEquipment(i, fromSavedItem(data.equipment[i], iconsTexture));
        }
    }

    // Zamienia Item z gry na mala strukture mozliwa do zapisania w JSON.
    private static SavedItemData toSavedItem(Item item) {
        if (item == null) {
            return null;
        }
        SavedItemData saved = new SavedItemData();
        saved.name = item.getName();
        saved.type = item.getType().name();
        saved.price = item.getPrice();
        saved.value = item.getValue();
        saved.iconX = item.getIconX();
        saved.iconY = item.getIconY();
        return saved;
    }

    // Odtwarza Item z danych zapisanych w JSON.
    private static Item fromSavedItem(SavedItemData saved, Texture iconsTexture) {
        if (saved == null || saved.name == null || saved.type == null) {
            return null;
        }
        TextureRegion icon = new TextureRegion(iconsTexture, saved.iconX, saved.iconY, 32, 32);
        return new Item(saved.name, icon, ItemType.valueOf(saved.type), saved.price, saved.value);
    }
}
