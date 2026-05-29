package rpg.game.quest;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.utils.GameConfig;
import rpg.game.save.SavedQuestData;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// Trzyma questy aktywne w grze i daje prosty dostep dla UI, save i interakcji.
// To jest centralny rejestr questow, ale logika questow zostaje w osobnych plikach.
public class QuestState {
    private final Map<Class<? extends Quest>, Quest> quests = new LinkedHashMap<>();
    private GameScreen gameScreen;

    public QuestState() {
        // Nowy quest dodajesz tutaj: register(new TwojQuest()).
        register(new OldManQuest());
        register(new GraveyardQuest());
        register(new OrcCampQuest());
    }

    public void bindGameScreen(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    // Dodaje quest do rejestru, zeby mozna go bylo pozniej pobrac po klasie.
    private <T extends Quest> void register(T quest) {
        quests.put(quest.getClass(), quest);
    }

    // Pobiera konkretny quest, np. getQuest(OldManQuest.class).
    public <T extends Quest> T getQuest(Class<T> questClass) {
        Quest quest = quests.get(questClass);
        if (quest == null) {
            throw new IllegalArgumentException("Quest nie jest zarejestrowany: " + questClass.getSimpleName());
        }

        return questClass.cast(quest);
    }

    // Buduje liste wpisow dla QuestTrackerUI: tytul questa + aktualny cel.
    public List<QuestTrackerEntry> getTrackerEntries(Player player) {
        List<QuestTrackerEntry> entries = new ArrayList<>();

        for (Quest quest : quests.values()) {
            String objective = resolveTrackerObjective(quest, player);
            if (objective != null) {
                entries.add(new QuestTrackerEntry(quest.getTitle(), objective));
            }
        }

        return entries;
    }

    private String resolveTrackerObjective(Quest quest, Player player) {
        if (quest instanceof OrcCampQuest orcCampQuest) {
            return orcCampQuest.getTrackerObjective(
                isForestUnlocked(),
                player.getLevel(),
                isPlayerOnOrcCampMap(),
                isOrcCampExitUnlocked()
            );
        }

        return quest.getCurrentObjective();
    }

    // Pyta questy, czy dany item powinien pokazac podpowiedz typu "Podnies [E]".
    public String getPickupHint(String itemName) {
        for (Quest quest : quests.values()) {
            String hint = quest.getPickupHint(itemName);
            if (hint != null) {
                return hint;
            }
        }

        return null;
    }

    // Przekazuje probe podniesienia itemu do questow, ktore moga na to reagowac.
    public boolean handlePickup(Rectangle interactionArea, MapHandler mapHandler, Player player, GameScreen gameScreen) {
        for (Quest quest : quests.values()) {
            if (quest.handlePickup(interactionArea, mapHandler, player, gameScreen)) {
                return true;
            }
        }

        return false;
    }

    // Tworzy dane zapisu dla wszystkich zarejestrowanych questow.
    public SavedQuestData[] createSaveData() {
        List<SavedQuestData> saveData = new ArrayList<>();

        for (Quest quest : quests.values()) {
            SavedQuestData savedQuest = new SavedQuestData();
            savedQuest.id = quest.getId();
            savedQuest.flags = quest.getSaveFlags();
            saveData.add(savedQuest);
        }

        return saveData.toArray(new SavedQuestData[0]);
    }

    // Wczytuje zapisane flagi i przekazuje je do odpowiednich questow.
    public void applySaveData(SavedQuestData[] savedQuests) {
        if (savedQuests == null) {
            return;
        }

        for (SavedQuestData savedQuest : savedQuests) {
            Quest quest = getQuestById(savedQuest.id);
            if (quest != null) {
                quest.loadSaveFlags(savedQuest.flags);
            }
        }
    }

    // Szuka questa po id z zapisu, np. "old_man".
    private Quest getQuestById(String questId) {
        for (Quest quest : quests.values()) {
            if (quest.getId().equals(questId)) {
                return quest;
            }
        }

        return null;
    }

    // Krotszy dostep dla logiki mapy: czy miecz dziadka zostal znaleziony.
    public boolean isSwordFound() {
        return getQuest(OldManQuest.class).isSwordFound();
    }

    // Krotszy dostep dla logiki portalu/bramy: czy las jest juz odblokowany.
    public boolean isForestUnlocked() {
        return getQuest(GraveyardQuest.class).isForestUnlocked();
    }

    public boolean isOrcCampUnlocked() {
        return getQuest(OrcCampQuest.class).isCampUnlocked();
    }

    public boolean isOrcCampCleared() {
        return getQuest(OrcCampQuest.class).isCampCleared();
    }

    public boolean canEnterOrcCamp(int playerLevel) {
        return isForestUnlocked()
            && isOrcCampUnlocked()
            && playerLevel >= GameConfig.ORC_CAMP_REQUIRED_LEVEL;
    }

    private boolean isPlayerOnOrcCampMap() {
        if (gameScreen == null) {
            return false;
        }
        return gameScreen.isOnOrcCampMap();
    }

    private boolean isOrcCampExitUnlocked() {
        if (gameScreen == null || gameScreen.getOrcManager() == null) {
            return false;
        }
        return gameScreen.getOrcManager().isCampExitUnlocked();
    }
}
