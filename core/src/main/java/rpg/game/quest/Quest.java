package rpg.game.quest;

import com.badlogic.gdx.math.Rectangle;
import java.util.Arrays;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// Prosta baza dla questow. Konkretne questy trzymaja swoje kroki i logike.
// Kazdy nowy quest dziedziczy po tej klasie.
public abstract class Quest {
    private final String id;
    private final String title;
    private final QuestReward reward;

    protected Quest(String id, String title, QuestReward reward) {
        this.id = id;
        this.title = title;
        this.reward = reward;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public QuestReward getReward() {
        return reward;
    }

    // Mowi, czy quest jest zakonczony i nie powinien byc robiony drugi raz.
    public abstract boolean isCompleted();

    // Mowi, czy gracz juz rozpoczal questa.
    public boolean isStarted() {
        return false;
    }

    // Zwraca tekst aktualnego celu widoczny w QuestTrackerUI.
    public abstract String getCurrentObjective();

    // Opcjonalna podpowiedz przy itemie lezacym na mapie.
    public String getPickupHint(String itemName) {
        return null;
    }

    // Opcjonalna reakcja questa na podniesienie itemu z mapy.
    public boolean handlePickup(Rectangle interactionArea, MapHandler mapHandler, Player player, GameScreen gameScreen) {
        return false;
    }

    // Zwraca flagi, ktore maja zostac zapisane w save.json.
    public String[] getSaveFlags() {
        return new String[0];
    }

    // Wczytuje flagi questa z save.json.
    public void loadSaveFlags(String[] flags) {
    }

    // Pomocniczo sprawdza, czy dana flaga byla zapisana.
    protected boolean hasSaveFlag(String[] flags, String flag) {
        return flags != null && Arrays.asList(flags).contains(flag);
    }
}
