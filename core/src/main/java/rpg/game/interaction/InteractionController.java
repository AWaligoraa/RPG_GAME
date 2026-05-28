package rpg.game.interaction;

import com.badlogic.gdx.math.Rectangle;
import rpg.game.loot.GoldDrop;
import rpg.game.npc.NPC;
import rpg.game.player.Player;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.world.MapHandler;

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

        QuestState questState = gameScreen.getQuestState();

        String itemName = mapHandler.getPickupItemNameInArea(interactionArea);
        String questPickupHint = questState.getPickupHint(itemName);
        if (questPickupHint != null) {
            return questPickupHint;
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

        QuestState questState = gameScreen.getQuestState();

        if (questState.handlePickup(interactionArea, mapHandler, player, gameScreen)) {
            return;
        }

        String signText = mapHandler.getSignText(interactionArea);
        if (signText != null) {
            gameScreen.showConversation(signText, new DialogOption("Zamknij", () -> gameScreen.hideMessage()));
            return;
        }

        NPC npc = mapHandler.getNPCAt(interactionArea);
        if (npc != null) {
            npc.interact(gameScreen, player, mapHandler);
        }
    }
}
