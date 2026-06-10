package rpg.game.quest;

import java.util.ArrayList;
import java.util.List;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.utils.GameConfig;

// Quest obozu orkow: odblokowanie wejscia, pokonanie wodzow i nagroda.
public class OrcCampQuest extends Quest {
    private static final String FLAG_CAMP_UNLOCKED = "campUnlocked";
    private static final String FLAG_CAMP_CLEARED = "campCleared";

    private boolean campUnlocked;
    private boolean campCleared;

    public OrcCampQuest() {
        super("orc_camp", "Oboz Wodzow", QuestReward.of(0, 0));
    }

    // Dialog straznika decyduje, czy gracz moze ruszyc do obozu.
    public void talkToGuard(GameScreen gameScreen, Player player) {
        if (!gameScreen.getQuestState().isForestUnlocked()) {
            gameScreen.showConversation(
                "Ta brama prowadzi do Zakazanego Lasu. Najpierw znajdz klucz i porozmawiaj z tajemnicza osoba w wiosce.",
                new DialogOption("Rozumiem", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (player.getLevel() < GameConfig.ORC_CAMP_REQUIRED_LEVEL) {
            gameScreen.showConversation(
                "Za slaby jestes na oboz wodzow. Orki w lesie cie pokonaja - wroc, gdy osiagniesz poziom "
                    + GameConfig.ORC_CAMP_REQUIRED_LEVEL + " .",
                new DialogOption("Dobrze, nie moga sie doczekac tego wyzwania.", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (campCleared) {
            gameScreen.showConversation(
                "Oboz wodzow zostal oczyszczony. Nie ma tam juz wrogow - mozesz przejsc spokojnie.",
                new DialogOption("Swietnie!", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (!campUnlocked) {
            gameScreen.showConversation(
                "Dobrze cie widziec na " + player.getLevel() + ". poziomie. Na polnocy lasu jest przejscie do obozu wodzow - "
                    + "tam sa najniebezpieczniejsi. Zbieraj zloto w lesie, wyposaz sie u kupca i dopiero wtedy idz.",
                new DialogOption("Ide do obozu!", () -> {
                    campUnlocked = true;
                    gameScreen.hideMessage();
                    gameScreen.showNotification("Straznik otworzyl przejscie do obozu orkow!");
                }),
                new DialogOption("Jeszcze sie przygotuje", () -> gameScreen.hideMessage())
            );
            return;
        }

        gameScreen.showConversation(
            "Farmuj orki w lesie, kup lepszy ekwipunek u kupca, a potem ruszaj na polnoc do obozu. Uwazaj na wodzow!",
            new DialogOption("Dzieki", () -> gameScreen.hideMessage())
        );
    }

    // Wolane po wyczyszczeniu obozu z mocniejszych orkow.
    public void onCampRaidCompleted(GameScreen gameScreen) {
        if (campCleared) {
            return;
        }

        campCleared = true;
        gameScreen.claimQuestReward(QuestReward.of(200, 300));
        gameScreen.showNotification("Quest ukonczony: Oboz Wodzow!");
    }

    public boolean isCampCleared() {
        return campCleared;
    }

    public boolean isCampUnlocked() {
        return campUnlocked;
    }

    @Override
    public boolean isCompleted() {
        return campCleared;
    }

    @Override
    public boolean isStarted() {
        return campUnlocked;
    }

    @Override
    public String getCurrentObjective() {
        return null;
    }

    // Cel questa zalezy od mapy, poziomu gracza i stanu wyjscia z obozu.
    public String getTrackerObjective(boolean forestUnlocked, int playerLevel, boolean inOrcCamp, boolean campExitUnlocked) {
        if (campCleared) {
            return null;
        }

        if (inOrcCamp && !campExitUnlocked) {
            return "Pokonaj wszystkich wodzow w obozie";
        }

        if (!forestUnlocked) {
            return null;
        }

        if (!campUnlocked) {
            if (playerLevel < GameConfig.ORC_CAMP_REQUIRED_LEVEL) {
                return "Farmij orki w lesie - osiagnij poziom " + GameConfig.ORC_CAMP_REQUIRED_LEVEL;
            }
            return "Porozmawiaj ze straznikiem przy bramie do lasu";
        }

        return "Udaj sie do obozu i pokonaj wodzow";
    }

    @Override
    public String[] getSaveFlags() {
        List<String> flags = new ArrayList<>();
        if (campUnlocked) {
            flags.add(FLAG_CAMP_UNLOCKED);
        }
        if (campCleared) {
            flags.add(FLAG_CAMP_CLEARED);
        }
        return flags.toArray(new String[0]);
    }

    @Override
    public void loadSaveFlags(String[] flags) {
        campUnlocked = hasSaveFlag(flags, FLAG_CAMP_UNLOCKED);
        campCleared = hasSaveFlag(flags, FLAG_CAMP_CLEARED);
    }
}
