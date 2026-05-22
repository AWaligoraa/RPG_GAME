package rpg.game.controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.entities.Player;
import rpg.game.entities.Item;
import rpg.game.entities.ItemType;
import rpg.game.entities.NPC;
import rpg.game.ui.DialogOption;
import rpg.game.utils.QuestState;
import rpg.game.world.GoldDrop;
import rpg.game.world.GoldDropManager;
import rpg.game.world.MapHandler;
import rpg.game.screens.GameScreen;

public class InteractionController {

    private final GameScreen gameScreen;

    public InteractionController(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public static Rectangle createInteractionArea(Player player) {
        return new Rectangle(
            player.getBounds().x - 30,
            player.getBounds().y - 30,
            76, 76
        );
    }

    public String getInteractionHint(Player player, MapHandler mapHandler) {
        Rectangle interactionArea = createInteractionArea(player);
        GoldDrop goldDrop = gameScreen.getGoldDropManager().findInArea(interactionArea);
        if (goldDrop != null) {
            return "Podnies: " + goldDrop.getAmount() + " zlota [E]";
        }

        QuestState qs = gameScreen.getQuestState();

        if (qs.isGrandfatherTalked() && !qs.isSwordFound()) {
            String item = mapHandler.getPickupItemNameInArea(interactionArea);
            if ("miecz".equals(item)) {
                return "Podnies: Stary Miecz [E]";
            }
        }

        if (qs.isMysteriousPersonTalked() && !qs.isGateKeyFound()) {
            String item = mapHandler.getPickupItemNameInArea(interactionArea);
            if ("klucz_brama".equals(item)) {
                return "Podnies: Klucz do bramy [E]";
            }
        }

        if (mapHandler.getSignText(interactionArea) != null) {
            return "Przeczytaj [E]";
        }

        if (mapHandler.getNPCAt(interactionArea) != null) {
            return "Rozmawiaj [E]";
        }

        return null;
    }

    public void handleInteraction(Player player, MapHandler mapHandler) {
        Rectangle interactionArea = createInteractionArea(player);

        if (gameScreen.getGoldDropManager().tryPickup(interactionArea, player)) {
            return;
        }

        QuestState qs = gameScreen.getQuestState();

        // 1. Podnoszenie Miecza
        if (qs.isGrandfatherTalked() && !qs.isSwordFound() && mapHandler.pickUpItem(interactionArea, "miecz")) {
            qs.setSwordFound(true);
            TextureRegion swordIcon = new TextureRegion(gameScreen.getIconsTexture(), 0, 162, 32, 32);
            player.getInventory().addItem(new Item("Stary Miecz", swordIcon, ItemType.WEAPON, 0, 5));
            gameScreen.showConversation("Znalazles Stary Miecz!", new DialogOption("OK", () -> gameScreen.hideMessage()));
            return;
        }

        if (qs.isMysteriousPersonTalked() && !qs.isGateKeyFound() && mapHandler.pickUpItem(interactionArea, "klucz_brama")) {
            qs.setGateKeyFound(true);
            TextureRegion keyIcon = new TextureRegion(gameScreen.getIconsTexture(), 288, 352, 32, 32);
            player.getInventory().addItem(new Item("Klucz do bramy", keyIcon, ItemType.KEY, 0, 0));
            gameScreen.showConversation(
                "Znalazles Zardzewialy Klucz! Wroc do bramy.",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return;
        }

        String signText = mapHandler.getSignText(interactionArea);
        if (signText != null) {
            gameScreen.showConversation(signText, new DialogOption("Zamknij", () -> gameScreen.hideMessage()));
            return;
        }

        NPC npc = mapHandler.getNPCAt(interactionArea);
        if (npc != null) {
            handleNpcInteraction(npc, qs, mapHandler, player);
        }
    }

    // ZMIANA: Dodano parametr 'Player player'
    private void handleNpcInteraction(NPC npc, QuestState qs, MapHandler mapHandler, Player player) {
        if ("sprzedawca".equals(npc.getType())) {
            gameScreen.showConversation(
                "Witaj w moim sklepie! Chcesz obejrzec moje towary?",
                new DialogOption("Pokaz sklep", () -> {
                    gameScreen.hideMessage();
                    gameScreen.openShop();
                }),
                new DialogOption("Powiedz mi cos o tym miejscu.", () -> gameScreen.showConversation(
                    "To spokojna okolica, dopoki nie probujesz isc dalej bez broni.",
                    new DialogOption("Rozumiem", () -> gameScreen.hideMessage())
                )),
                new DialogOption("Nie dziekuje", () -> gameScreen.hideMessage())
            );

        } else if ("dziadek".equals(npc.getType())) {
            if (!qs.isGrandfatherTalked()) {
                gameScreen.showConversation(
                    "W lesie zgubilem Stary Miecz... znajdz go, a bedzie Twoj!",
                    new DialogOption("Pomoge Ci", () -> {
                        qs.setGrandfatherTalked(true);
                        gameScreen.hideMessage();
                    }),
                    new DialogOption("Nie mam czasu", () -> gameScreen.hideMessage())
                );
            } else if (!qs.isSwordFound()) {
                gameScreen.showConversation(
                    "Nadal go nie znalazles? Szukaj na zachodzie!",
                    new DialogOption("Szukam dalej", () -> gameScreen.hideMessage())
                );
            } else {
                gameScreen.showConversation(
                    "Widze, ze masz moj miecz. Uwazaj na siebie!",
                    new DialogOption("Dzieki!", () -> {
                        qs.setCompleted(true);
                        gameScreen.hideMessage();
                    })
                );
            }
        }

        else if ("tajemniczaosoba".equals(npc.getType())) {

            // ETAP 1: Zlecenie questa
            if (!qs.isMysteriousPersonTalked()) {
                gameScreen.showConversation(
                    "Moge otworzyc dla ciebie brame, ale zgubilem do niej klucz. Prawdopodobnie wypadl mi na cmentarzu na polnocy...",
                    new DialogOption("Poszukam go.", () -> {
                        qs.setMysteriousPersonTalked(true);
                        gameScreen.hideMessage();
                    }),
                    new DialogOption("Nie mam na to czasu.", () -> gameScreen.hideMessage())
                );
            }
            // ETAP 2: Gracz wraca, ale nie podniósł jeszcze klucza z cmentarza
            else if (!qs.isGateKeyFound()) {
                gameScreen.showConversation(
                    "I jak, znalazles klucz? Szukaj uwaznie miedzy nagrobkami na cmentarzu.",
                    new DialogOption("Szukam dalej.", () -> gameScreen.hideMessage())
                );
            }
            // ETAP 3: Otwieranie bramy i ZABIERANIE klucza
            else if (!qs.isForestUnlocked()) {
                gameScreen.showConversation(
                    "Masz klucz! Niesamowite. Czy jestes gotow, abym otworzyl brame do Zarazonego Lasu?",
                    new DialogOption("Tak, wpusc mnie!", () -> {
                        qs.setForestUnlocked(true);

                        // ZMIANA: Zabieramy klucz z ekwipunku gracza!
                        player.getInventory().removeItemByName("Klucz do bramy");

                        gameScreen.showConversation(
                            "Zamek zgrzytnal i brama stoi otworem. Obys przezyl spotkanie z Orkami...",
                            new DialogOption("Dzieki!", () -> gameScreen.hideMessage())
                        );
                    }),
                    new DialogOption("Jeszcze sie przygotuje.", () -> gameScreen.hideMessage())
                );
            }
            // ETAP 4: Brama jest już dawno otwarta
            else {
                gameScreen.showConversation(
                    "Brama jest otwarta. Uwazaj na siebie w tym lesie!",
                    new DialogOption("Dzieki!", () -> gameScreen.hideMessage())
                );
            }
        }
        else {
            gameScreen.showConversation(
                npc.getMessage(),
                new DialogOption("Odejdz", () -> gameScreen.hideMessage())
            );
        }
    }
}
