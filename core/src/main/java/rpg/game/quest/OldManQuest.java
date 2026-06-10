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

// Quest dziadka: rozmowa, znalezienie miecza i powrot do NPC.
public class OldManQuest extends Quest {
    private static final String PICKUP_NAME = "miecz";
    private static final String FLAG_TALKED = "talked";
    private static final String FLAG_SWORD_FOUND = "swordFound";
    private static final String FLAG_COMPLETED = "completed";

    private boolean talked;
    private boolean swordFound;
    private boolean completed;

    public OldManQuest() {
        super("old_man", "Stary Miecz", QuestReward.of(50, 100));
    }

    public void talkToOldMan(GameScreen gameScreen) {
        if (!talked) {
            gameScreen.showConversation(
                "W lesie zgubilem Stary Miecz... znajdz go, a bedzie Twoj!",
                new DialogOption("Pomoge Ci", () -> {
                    talked = true;
                    gameScreen.hideMessage();
                }),
                new DialogOption("Nie mam czasu", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (!swordFound) {
            gameScreen.showConversation(
                "Nadal go nie znalazles? Szukaj na zachodzie!",
                new DialogOption("Szukam dalej", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (!completed) {
            gameScreen.showConversation(
                "Widze, ze masz moj miecz. Uwazaj na siebie!",
                new DialogOption("Dzieki!", () -> {
                    completed = true;
                    gameScreen.claimQuestReward(getReward());
                    gameScreen.hideMessage();
                })
            );
            return;
        }

        gameScreen.showConversation(
            "Uwazaj na siebie!",
            new DialogOption("Dzieki!", () -> gameScreen.hideMessage())
        );
    }

    @Override
    public boolean isCompleted() {
        return completed;
    }

    @Override
    public boolean isStarted() {
        return talked;
    }

    @Override
    public String getCurrentObjective() {
        if (!talked || completed) {
            return null;
        }

        if (!swordFound) {
            return "Znajdz Stary Miecz na zachodzie";
        }

        return "Wroc do dziadka";
    }

    @Override
    public String getPickupHint(String itemName) {
        if (talked && !swordFound && PICKUP_NAME.equals(itemName)) {
            return "Podnies: Stary Miecz [E]";
        }

        return null;
    }

    @Override
    public boolean handlePickup(Rectangle interactionArea, MapHandler mapHandler, Player player, GameScreen gameScreen) {
        if (!talked || swordFound || !mapHandler.pickUpItem(interactionArea, PICKUP_NAME)) {
            return false;
        }

        swordFound = true;
        TextureRegion swordIcon = new TextureRegion(gameScreen.getIconsTexture(), 0, 162, 32, 32);
        player.getInventory().addItem(new Item("Stary Miecz", swordIcon, ItemType.WEAPON, 0, 5));
        gameScreen.showConversation(
            "Znalazles Stary Miecz!",
            new DialogOption("OK", () -> gameScreen.hideMessage())
        );
        return true;
    }

    public boolean isSwordFound() {
        return swordFound;
    }

    public void setSaveState(boolean talked, boolean swordFound, boolean completed) {
        this.talked = talked;
        this.swordFound = swordFound;
        this.completed = completed;
    }

    @Override
    public String[] getSaveFlags() {
        List<String> flags = new ArrayList<>();

        if (talked) {
            flags.add(FLAG_TALKED);
        }
        if (swordFound) {
            flags.add(FLAG_SWORD_FOUND);
        }
        if (completed) {
            flags.add(FLAG_COMPLETED);
        }

        return flags.toArray(new String[0]);
    }

    @Override
    public void loadSaveFlags(String[] flags) {
        talked = hasSaveFlag(flags, FLAG_TALKED);
        swordFound = hasSaveFlag(flags, FLAG_SWORD_FOUND);
        completed = hasSaveFlag(flags, FLAG_COMPLETED);
    }
}
