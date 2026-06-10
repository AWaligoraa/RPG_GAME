package rpg.game.world;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.enemies.OrcManager;
import rpg.game.player.Player;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.utils.GameConfig;

// Obsluguje wejscie gracza w portale z Tiled i blokady przejsc miedzy mapami.
public class PortalController {
    private static final float BLOCKED_PORTAL_PUSHBACK = 42f;
    private static final float MAP_CHANGE_PORTAL_COOLDOWN = 0.45f;

    private GameScreen gameScreen;
    private float portalCooldown;

    public PortalController(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    // Cooldown chroni przed natychmiastowym ponownym odpaleniem portalu po zmianie mapy.
    public void tick(float delta) {
        if (portalCooldown > 0f) {
            portalCooldown = Math.max(0f, portalCooldown - delta);
        }
    }

    public void onMapChanged() {
        portalCooldown = MAP_CHANGE_PORTAL_COOLDOWN;
    }

    // Sprawdza portal pod graczem i decyduje, czy wolno zmienic mape.
    public void checkPortals(Player player, MapHandler mapHandler) {
        if (portalCooldown > 0f) {
            return;
        }
        MapObject portal = mapHandler.getPortalAt(player.getBounds());
        if (portal == null) {
            return;
        }

        String nextMap = portal.getProperties().get("cel", String.class);

        QuestState questState = gameScreen.getQuestState();

        // Blokada przejscia do wioski dopoki gracz nie ma broni.
        if ("maps/villageLocation.tmx".equals(nextMap) && !questState.isSwordFound()) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Nie mozesz isc dalej bez broni!",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (GameConfig.isOrcCampMap(nextMap) && !tryEnterOrcCamp(player, portal, mapHandler, questState)) {
            return;
        }

        if (isLeavingOrcCamp(mapHandler, nextMap) && !canLeaveOrcCamp(questState)) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Nie mozesz uciec! Pokonaj wszystkich wodzow w obozie.",
                new DialogOption("Walcze dalej!", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (nextMap != null) {
            Float sx = portal.getProperties().get("spawnX", Float.class);
            Float sy = portal.getProperties().get("spawnY", Float.class);

            if (GameConfig.isOrcCampMap(nextMap)) {
                gameScreen.changeMapAtDestinationPortal(
                    nextMap,
                    GameConfig.PORTAL_CAMP_EXIT,
                    PortalSpawn.Mode.ORC_CAMP_ENTRY
                );
            } else if (isLeavingOrcCamp(mapHandler, nextMap)) {
                gameScreen.changeMapAtDestinationPortal(
                    nextMap,
                    GameConfig.PORTAL_CAMP_ENTER,
                    PortalSpawn.Mode.VILLAGE_FROM_ORC_CAMP
                );
            } else {
                gameScreen.changeMap(nextMap, sx, sy);
            }
        }
    }

    private boolean isLeavingOrcCamp(MapHandler mapHandler, String nextMap) {
        return GameConfig.isOrcCampMap(mapHandler.getCurrentMapPath())
            && nextMap != null
            && !GameConfig.isOrcCampMap(nextMap);
    }

    // Z obozu mozna wyjsc dopiero po zabiciu wszystkich wodzow.
    private boolean canLeaveOrcCamp(QuestState questState) {
        if (questState.isOrcCampCleared()) {
            return true;
        }

        OrcManager orcManager = gameScreen.getOrcManager();
        return orcManager != null && orcManager.isCampExitUnlocked();
    }

    // Warunki wejscia do obozu: las odblokowany, wymagany level i zgoda straznika.
    private boolean tryEnterOrcCamp(Player player, MapObject portal, MapHandler mapHandler, QuestState questState) {
        if (!questState.isForestUnlocked()) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Najpierw musisz otworzyc brame do Zakazanego Lasu.",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return false;
        }

        if (player.getLevel() < GameConfig.ORC_CAMP_REQUIRED_LEVEL) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Oboz wodzow jest zbyt niebezpieczny. Potrzebujesz co najmniej poziomu "
                    + GameConfig.ORC_CAMP_REQUIRED_LEVEL + ". Farmuj orki w lesie!",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return false;
        }

        if (!questState.isOrcCampUnlocked()) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Straznik przy bramie musi cie wpuscic. Porozmawiaj z nim, gdy bedziesz gotow.",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return false;
        }

        return true;
    }

    // Odsuwa gracza od zablokowanego portalu, zeby komunikat nie odpalal sie co klatke.
    private void pushPlayerAwayFromPortal(Player player, MapObject portal, MapHandler mapHandler) {
        if (!(portal instanceof RectangleMapObject)) {
            return;
        }

        Rectangle portalBounds = ((RectangleMapObject) portal).getRectangle();
        float portalCenterX = portalBounds.x + portalBounds.width / 2f;
        float portalCenterY = portalBounds.y + portalBounds.height / 2f;

        float dx = player.getCenterX() - portalCenterX;
        float dy = player.getCenterY() - portalCenterY;

        if (Math.abs(dx) > Math.abs(dy)) {
            player.move(Math.signum(dx) * BLOCKED_PORTAL_PUSHBACK, 0f, mapHandler);
        } else {
            float direction = dy == 0f ? 1f : Math.signum(dy);
            player.move(0f, direction * BLOCKED_PORTAL_PUSHBACK, mapHandler);
        }
    }
}
