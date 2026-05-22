package rpg.game.save;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Json;
import rpg.game.entities.Inventory;
import rpg.game.entities.Item;
import rpg.game.entities.ItemType;
import rpg.game.entities.Player;
import rpg.game.utils.QuestState;

public final class SaveManager {
    private static final String SAVE_FILE = "save.json";
    private static final Json JSON = new Json();

    private SaveManager() {
    }

    public static boolean hasSave() {
        return Gdx.files.local(SAVE_FILE).exists();
    }

    public static void deleteSave() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    public static void save(GameSaveData data) {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(JSON.prettyPrint(data), false);
        Gdx.app.log("SaveManager", "Gra zapisana.");
    }

    public static GameSaveData load() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }
        return JSON.fromJson(GameSaveData.class, file);
    }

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

        data.grandfatherTalked = questState.isGrandfatherTalked();
        data.swordFound = questState.isSwordFound();
        data.completed = questState.isCompleted();
        data.mysteriousPersonTalked = questState.isMysteriousPersonTalked();
        data.gateKeyFound = questState.isGateKeyFound();
        data.forestUnlocked = questState.isForestUnlocked();

        Inventory inventory = player.getInventory();
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            data.inventory[i] = toSavedItem(inventory.getItem(i));
        }
        for (int i = 0; i < 5; i++) {
            data.equipment[i] = toSavedItem(inventory.getEquipment(i));
        }
        return data;
    }

    public static void applyTo(Player player, QuestState questState, GameSaveData data, Texture iconsTexture) {
        player.applySaveState(data.playerX, data.playerY, data.gold, data.hp, data.maxHp, data.exp, data.level);

        questState.setGrandfatherTalked(data.grandfatherTalked);
        questState.setSwordFound(data.swordFound);
        questState.setCompleted(data.completed);
        questState.setMysteriousPersonTalked(data.mysteriousPersonTalked);
        questState.setGateKeyFound(data.gateKeyFound);
        questState.setForestUnlocked(data.forestUnlocked);

        Inventory inventory = player.getInventory();
        inventory.clearAll();
        for (int i = 0; i < data.inventory.length && i < Inventory.INVENTORY_SIZE; i++) {
            inventory.setItem(i, fromSavedItem(data.inventory[i], iconsTexture));
        }
        for (int i = 0; i < data.equipment.length && i < 5; i++) {
            inventory.setEquipment(i, fromSavedItem(data.equipment[i], iconsTexture));
        }
    }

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

    private static Item fromSavedItem(SavedItemData saved, Texture iconsTexture) {
        if (saved == null || saved.name == null || saved.type == null) {
            return null;
        }
        TextureRegion icon = new TextureRegion(iconsTexture, saved.iconX, saved.iconY, 32, 32);
        return new Item(saved.name, icon, ItemType.valueOf(saved.type), saved.price, saved.value);
    }
}
