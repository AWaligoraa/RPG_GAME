package rpg.game.world;

import com.badlogic.gdx.math.Rectangle;
import rpg.game.utils.GameConfig;

// Liczy pozycje gracza po przejsciu przez specjalne portale obozu orkow.
public final class PortalSpawn {
    private static final float PLAYER_CENTER_OFFSET = 16f;

    public enum Mode {
        ORC_CAMP_ENTRY,
        VILLAGE_FROM_ORC_CAMP
    }

    private PortalSpawn() {
    }

    // Zwraca punkt spawnu gracza w zaleznosci od typu przejscia.
    public static float[] compute(Rectangle portal, Mode mode) {
        if (portal == null) {
            return new float[] {0f, 0f};
        }

        return switch (mode) {
            case ORC_CAMP_ENTRY -> orcCampEntry(portal);
            case VILLAGE_FROM_ORC_CAMP -> villageFromOrcCamp(portal);
        };
    }

    // Wejscie do obozu ustawia gracza lekko nad portalem wyjscia.
    private static float[] orcCampEntry(Rectangle portal) {
        float x = portal.x + portal.width / 2f - PLAYER_CENTER_OFFSET;
        float y = portal.y + portal.height + GameConfig.ORC_CAMP_ENTRY_GAP_ABOVE_PORTAL;
        return new float[] {x, y};
    }

    // Powrot z obozu ustawia gracza obok portalu w lesie.
    private static float[] villageFromOrcCamp(Rectangle portal) {
        float x = portal.x + GameConfig.ORC_CAMP_VILLAGE_RETURN_OFFSET_X;
        float y = portal.y + portal.height / 2f - PLAYER_CENTER_OFFSET;
        return new float[] {x, y};
    }
}
