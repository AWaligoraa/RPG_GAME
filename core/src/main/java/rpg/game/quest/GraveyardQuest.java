package rpg.game.quest;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;
import rpg.game.items.Item;
import rpg.game.items.ItemType;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.world.MapHandler;

// Quest z cmentarzem: znalezienie klucza i otwarcie przejscia do lasu.
public class GraveyardQuest extends Quest {
    private static final String PICKUP_NAME = "klucz_brama";
    private static final String FLAG_TALKED = "talked";
    private static final String FLAG_KEY_FOUND = "keyFound";
    private static final String FLAG_FOREST_UNLOCKED = "forestUnlocked";

    private boolean talked;
    private boolean keyFound;
    private boolean forestUnlocked;

    public GraveyardQuest() {
        super("graveyard", "Klucz do bramy", QuestReward.of(80, 150));
    }

    public void talkToMysteriousPerson(GameScreen gameScreen) {
        if (!talked) {
            gameScreen.showConversation(
                "Moge otworzyc dla ciebie brame, ale zgubilem do niej klucz. Prawdopodobnie wypadl mi na cmentarzu na polnocy...",
                new DialogOption("Poszukam go.", () -> {
                    talked = true;
                    gameScreen.hideMessage();
                }),
                new DialogOption("Nie mam na to czasu.", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (!keyFound) {
            gameScreen.showConversation(
                "I jak, znalazles klucz? Szukaj uwaznie miedzy nagrobkami na cmentarzu.",
                new DialogOption("Szukam dalej.", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (!forestUnlocked) {
            gameScreen.showConversation(
                "Masz klucz! Niesamowite. Czy jestes gotow, abym otworzyl brame do Zarazonego Lasu?",
                new DialogOption("Tak, wpusc mnie!", () -> {
                    forestUnlocked = true;
                    gameScreen.removePlayerItemByName("Klucz do bramy");
                    gameScreen.claimQuestReward(getReward());
                    gameScreen.hideMessage();
                }),
                new DialogOption("Jeszcze sie przygotuje.", () -> gameScreen.hideMessage())
            );
            return;
        }

        gameScreen.showConversation(
            "Brama jest otwarta. Uwazaj na siebie w tym lesie!",
            new DialogOption("Dzieki!", () -> gameScreen.hideMessage())
        );
    }

    @Override
    public boolean isCompleted() {
        return forestUnlocked;
    }

    @Override
    public String getCurrentObjective() {
        if (!talked || forestUnlocked) {
            return null;
        }

        if (!keyFound) {
            return "Znajdz klucz na cmentarzu";
        }

        return "Wroc do tajemniczej osoby";
    }

    @Override
    public String getPickupHint(String itemName) {
        if (talked && !keyFound && PICKUP_NAME.equals(itemName)) {
            return "Podnies: Klucz do bramy [E]";
        }

        return null;
    }

    @Override
    public boolean handlePickup(Rectangle interactionArea, MapHandler mapHandler, Player player, GameScreen gameScreen) {
        if (!talked || keyFound || !mapHandler.pickUpItem(interactionArea, PICKUP_NAME)) {
            return false;
        }

        keyFound = true;
        TextureRegion keyIcon = new TextureRegion(gameScreen.getIconsTexture(), 288, 352, 32, 32);
        player.getInventory().addItem(new Item("Klucz do bramy", keyIcon, ItemType.KEY, 0, 0));
        gameScreen.showConversation(
            "Znalazles Zardzewialy Klucz! Wroc do bramy.",
            new DialogOption("OK", () -> gameScreen.hideMessage())
        );
        return true;
    }

    public boolean isTalked() {
        return talked;
    }

    public boolean isKeyFound() {
        return keyFound;
    }

    public boolean isForestUnlocked() {
        return forestUnlocked;
    }

    public void setSaveState(boolean talked, boolean keyFound, boolean forestUnlocked) {
        this.talked = talked;
        this.keyFound = keyFound;
        this.forestUnlocked = forestUnlocked;
    }

    @Override
    public String[] getSaveFlags() {
        List<String> flags = new ArrayList<>();

        if (talked) {
            flags.add(FLAG_TALKED);
        }
        if (keyFound) {
            flags.add(FLAG_KEY_FOUND);
        }
        if (forestUnlocked) {
            flags.add(FLAG_FOREST_UNLOCKED);
        }

        return flags.toArray(new String[0]);
    }

    @Override
    public void loadSaveFlags(String[] flags) {
        talked = hasSaveFlag(flags, FLAG_TALKED);
        keyFound = hasSaveFlag(flags, FLAG_KEY_FOUND);
        forestUnlocked = hasSaveFlag(flags, FLAG_FOREST_UNLOCKED);
    }
}
