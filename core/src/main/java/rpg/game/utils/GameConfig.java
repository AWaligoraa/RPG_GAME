package rpg.game.utils;

public class GameConfig {
    // Sciezki do map.
    public static final String MAP_MAIN = "maps/mainLocation.tmx";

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
}
