package rpg.game.utils;

public class GameConfig {
    // Sciezki do map.
    public static final String MAP_MAIN = "maps/mainLocation.tmx";
    public static final String MAP_ORC_CAMP = "maps/orcCamp.tmx";

    public static boolean isOrcCampMap(String mapPath) {
        if (mapPath == null) {
            return false;
        }
        return mapPath.endsWith("orcCamp.tmx") || mapPath.endsWith("orc.tmx");
    }

    public static boolean isOrcCombatMap(String mapPath) {
        return isForestOrcMap(mapPath) || isOrcCampMap(mapPath);
    }

    public static boolean isForestOrcMap(String mapPath) {
        return mapPath != null && mapPath.contains("villageLocation.tmx");
    }

    // Oboz orkow: minimalny poziom i typ wroga w Tiled.
    public static final int ORC_CAMP_REQUIRED_LEVEL = 2;
    public static final String ENEMY_TYPE_ORC = "orc";
    public static final String ENEMY_TYPE_ORC2 = "orc2";
    public static final String ENEMY_TYPE_ORC_BRUTE = "orc_brute";

    public static boolean usesOrc2Skin(String enemyType) {
        if (enemyType == null) {
            return false;
        }
        String type = enemyType.toLowerCase();
        return ENEMY_TYPE_ORC2.equals(type) || ENEMY_TYPE_ORC_BRUTE.equals(type);
    }

    public static String orcTexturePath(int variant, String animation) {
        return "graphics/characters/orc" + variant + "_" + animation + "_full.png";
    }

    // Nazwy warstw w Tiled.
    public static final String LAYER_BACKGROUND_PREFIX = "BG_";
    public static final String LAYER_FOREGROUND_PREFIX = "FG_";
    public static final String LAYER_COLLISION = "Kolizje";
    public static final String LAYER_PORTAL = "Portal";
    public static final String LAYER_SIGNS = "Znaki";
    public static final String LAYER_PICKUP_ITEMS = "Przedmioty";
    public static final String LAYER_ENEMY_SPAWNS = "Enemies";

    // Nazwy obiektow i wlasciwosci w Tiled.
    public static final String OBJECT_GATE = "Brama";
    public static final String PROPERTY_ENEMY_TYPE = "enemyType";

    public static final String PORTAL_CAMP_ENTER = "do_obozu";
    /** Nazwa portalu wyjscia z obozu w Tiled (warstwa Portal). */
    public static final String PORTAL_CAMP_EXIT = "do_lasu";
    public static final String PROPERTY_PORTAL_HIDDEN = "hidden";

    /** Odleglosc spawnu na lesie od lewej krawedzi portalu do_obozu (libGDX). */
    public static final float ORC_CAMP_VILLAGE_RETURN_OFFSET_X = -100f;
    /** Odleglosc spawnu w obozie nad portalem do_lasu — zeby nie odpalic wyjscia od razu. */
    public static final float ORC_CAMP_ENTRY_GAP_ABOVE_PORTAL = 12f;
}
