package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import java.util.Collections;
import rpg.game.enemies.OrcManager;
import rpg.game.interaction.InteractionController;
import rpg.game.loot.GoldDropManager;
import rpg.game.player.Player;
import rpg.game.player.PlayerController;
import rpg.game.world.PortalController;

// Aktualizuje gameplay: ruch gracza, moby, interakcje, portale i level up.
// Dzieki temu GameScreen nie musi znac szczegolow update'u swiata.
class GameWorldController {
    private final GameScreen screen;
    private final Player player;
    private final PlayerController playerController;
    private final OrcManager orcManager;
    private final GoldDropManager goldDropManager;
    private final InteractionController interactionController;
    private final PortalController portalController;

    GameWorldController(
        GameScreen screen,
        Player player,
        PlayerController playerController,
        OrcManager orcManager,
        GoldDropManager goldDropManager,
        InteractionController interactionController,
        PortalController portalController
    ) {
        this.screen = screen;
        this.player = player;
        this.playerController = playerController;
        this.orcManager = orcManager;
        this.goldDropManager = goldDropManager;
        this.interactionController = interactionController;
        this.portalController = portalController;
    }

    // Glowny update rozgrywki wykonywany tylko w trybie PLAYING.
    void update(float delta) {
        if (screen.isOrcCombatMap()) {
            // Las (wioska) i oboz orkow: respawn wrogow i walka.
            playerController.update(player, delta, screen.getMapHandler(), orcManager.getOrcs());
            orcManager.update(delta, player, screen.getMapHandler());
            if (orcManager.consumeCampClearedEvent()) {
                screen.onOrcCampCleared();
            }
        } else {
            // Na innych mapach orki i zloto z dropow sa czyszczone.
            playerController.update(player, delta, screen.getMapHandler(), Collections.emptyList());
            orcManager.clear();
            goldDropManager.clear();
        }

        // Klawisz E wykonuje aktualna interakcje: NPC, item, znak itd.
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            interactionController.handleInteraction(player, screen.getMapHandler());
        }

        // Portale moga zmienic mape po wejsciu gracza w obszar przejscia.
        portalController.tick(delta);
        portalController.checkPortals(player, screen.getMapHandler());

        // Smierc gracza przelacza ekran w tryb GAME_OVER.
        if (player.isDead()) {
            screen.showGameOver();
        }

        // Po awansie pokazujemy krotkie powiadomienie na ekranie.
        if (player.consumeLevelUpNotification()) {
            screen.showNotification("Nowy level!");
        }
    }
}
