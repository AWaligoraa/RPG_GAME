package rpg.game.controllers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.entities.Player;
import rpg.game.entities.Item;
import rpg.game.entities.NPC;
import rpg.game.ui.DialogOption;
import rpg.game.utils.QuestState;
import rpg.game.world.MapHandler;
import rpg.game.screens.GameScreen;

public class InteractionController {

    private final GameScreen gameScreen;

    public InteractionController(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public void handleInteraction(Player player, MapHandler mapHandler) {
        Rectangle interactionArea = new Rectangle(
            player.getBounds().x - 30,
            player.getBounds().y - 30,
            76, 76
        );

        // Pobieramy stan zadań
        QuestState qs = gameScreen.getQuestState();

        // 1. Sprawdzanie przedmiotu (Quest z mieczem)
        if (qs.isGrandfatherTalked() && !qs.isSwordFound() && mapHandler.pickUpItem(interactionArea, "miecz")) {
            qs.setSwordFound(true);
            TextureRegion swordIcon = new TextureRegion(gameScreen.getIconsTexture(), 0, 162, 32, 32);
            player.getInventory().addItem(new Item("Stary Miecz", swordIcon, "WEAPON", 0, 5));
            gameScreen.showConversation(
                "Znalazles Stary Miecz!",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return;
        }

        // 2. Sprawdzanie znaków/tabliczek
        String signText = mapHandler.getSignText(interactionArea);
        if (signText != null) {
            gameScreen.showConversation(
                signText,
                new DialogOption("Zamknij", () -> gameScreen.hideMessage())
            );
            return;
        }

        // 3. Sprawdzanie NPC
        NPC npc = mapHandler.getNPCAt(interactionArea);
        if (npc != null) {
            handleNpcInteraction(npc, qs, mapHandler); // Przekazujemy mapHandler do otwarcia bramy
        }
    }

    private void handleNpcInteraction(NPC npc, QuestState qs, MapHandler mapHandler) {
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
                    new DialogOption("Dzieki!", () -> gameScreen.hideMessage())
                );
            }
        }

        else if ("tajemniczaosoba".equals(npc.getType())) {

            if (!qs.isMysteriousPersonTalked()) {
                gameScreen.showConversation(
                    "Slyszalem ze most da sie przejsc tylko po wykonaniu pewnego zadania...!",
                    new DialogOption("Powiedz mi jak", () -> {
                        qs.setMysteriousPersonTalked(true);
                        gameScreen.hideMessage();
                    }),
                    new DialogOption("Nie mam czasu", () -> gameScreen.hideMessage())
                );
            }
            else if (!qs.isForestUnlocked()) {
                gameScreen.showConversation(
                    "Wiec jestes gotowy. Mam otworzyć dla Ciebie brame do Zarazonego Lasu?",
                    new DialogOption("Tak, wpuść mnie!", () -> {
                        qs.setForestUnlocked(true);
                        mapHandler.setBramaOtwarta(true);

                        gameScreen.showConversation(
                            "Droga wolna. Obyś przeżył spotkanie z Orkami...",
                            new DialogOption("Dzięki!", () -> gameScreen.hideMessage())
                        );
                    }),
                    new DialogOption("Jeszcze się przygotuję.", () -> gameScreen.hideMessage())
                );
            }
            else {
                gameScreen.showConversation(
                    "Widze, ze odblokowales przejscie. Uwazaj na siebie!",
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
