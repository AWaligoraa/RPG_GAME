package rpg.game.world;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.entities.Player;
import rpg.game.screens.GameScreen;
import rpg.game.ui.DialogOption;

public class PortalController {
    private static final float BLOCKED_PORTAL_PUSHBACK = 42f;

    private GameScreen gameScreen;

    public PortalController(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public void checkPortals(Player player, MapHandler mapHandler) {
        MapObject portal = mapHandler.getPortalAt(player.getBounds());
        if (portal == null) {
            return;
        }

        String nextMap = portal.getProperties().get("cel", String.class);

        // Logika questa (chwilowo korzysta z metody w GameScreen)
        if ("maps/villageLocation.tmx".equals(nextMap) && !gameScreen.getQuestState().isSwordFound()) {
            pushPlayerAwayFromPortal(player, portal, mapHandler);
            gameScreen.showConversation(
                "Nie mozesz isc dalej bez broni!",
                new DialogOption("OK", () -> gameScreen.hideMessage())
            );
            return;
        }

        if (nextMap != null) {
            Float sx = portal.getProperties().get("spawnX", Float.class);
            Float sy = portal.getProperties().get("spawnY", Float.class);

            // Zlecamy GameScreenowi zmianę mapy
            gameScreen.changeMap(nextMap, sx, sy);
        }
    }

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
