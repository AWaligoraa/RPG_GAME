package rpg.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import java.util.Iterator;
import java.util.List;
import rpg.game.enemies.EnemySpawnArea;
import rpg.game.npc.NPC;
import rpg.game.npc.NpcManager;
import rpg.game.quest.QuestState;
import rpg.game.utils.GameConfig;

public class MapHandler {
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;

    private float mapWidth, mapHeight;
    private int[] bgLayers, fgLayers;

    private String currentMapPath;

    private QuestState questState;

    // Moduly odpowiedzialne za obiekty mapy.
    private final CollisionMap collisionMap = new CollisionMap();
    private final NpcManager npcManager = new NpcManager();
    private final MapObjectRepository repository = new MapObjectRepository();

    public MapHandler(String mapPath) {
        tiledMap = new TmxMapLoader().load(mapPath);
        this.currentMapPath = mapPath;
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);

        int tileW = tiledMap.getProperties().get("tilewidth", Integer.class);
        int tileH = tiledMap.getProperties().get("tileheight", Integer.class);
        mapWidth = tiledMap.getProperties().get("width", Integer.class) * tileW;
        mapHeight = tiledMap.getProperties().get("height", Integer.class) * tileH;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.zoom = 0.65f;

        // Warstwy renderowania i dane mapy.
        setupLayers();
        collisionMap.load(tiledMap);
        npcManager.load(tiledMap);

        if (GameConfig.isOrcCampMap(mapPath)) {
            prepareCampExitPortalsForRaid();
        }
    }

    private void setupLayers() {
        Array<Integer> bg = new Array<>(), fg = new Array<>();
        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String name = tiledMap.getLayers().get(i).getName();
            if (name.startsWith(GameConfig.LAYER_FOREGROUND_PREFIX)) {
                fg.add(i);
            } else if (name.startsWith(GameConfig.LAYER_BACKGROUND_PREFIX)) {
                bg.add(i);
            }
        }
        bgLayers = toIntArray(bg); fgLayers = toIntArray(fg);
    }

    private int[] toIntArray(Array<Integer> list) {
        int[] res = new int[list.size];
        for(int i=0; i<list.size; i++) res[i] = list.get(i);
        return res;
    }

    public boolean isColliding(Rectangle bounds) {
        if (collisionMap.isColliding(bounds)) {
            return true;
        }

        com.badlogic.gdx.maps.MapLayer portalLayer = tiledMap.getLayers().get(GameConfig.LAYER_PORTAL);
        if (portalLayer != null) {
            for (MapObject object : portalLayer.getObjects()) {
                if (GameConfig.OBJECT_GATE.equals(object.getName()) && object instanceof RectangleMapObject) {
                    Rectangle bramaRect = ((RectangleMapObject) object).getRectangle();

                    if (bounds.overlaps(bramaRect) && !isGateOpen()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
    public void setQuestState(QuestState questState) {
        this.questState = questState;

        if (GameConfig.isOrcCampMap(currentMapPath) && isOrcCampCleared()) {
            activateCampExitPortals();
        }
    }

    private boolean isGateOpen() {
        return questState != null && questState.isForestUnlocked();
    }

    public boolean isOrcCampCleared() {
        return questState != null && questState.isOrcCampCleared();
    }

    // Dostep do obiektow mapy.
    public void drawNPCs(SpriteBatch batch) { npcManager.draw(batch); }
    public NPC getNPCAt(Rectangle area) { return npcManager.getAt(area); }
    public MapObject getPortalAt(Rectangle bounds) {
        MapObject portal = repository.getPortal(tiledMap, bounds);
        if (portal == null || isPortalHidden(portal)) {
            return null;
        }
        return portal;
    }

    public Rectangle getPortalBoundsByName(String portalName) {
        return repository.getPortalBoundsByName(tiledMap, portalName);
    }

    /** Odslania portal wyjscia ustawiony w Tiled (warstwa Portal, np. nazwa do_lasu). */
    public void activateCampExitPortals() {
        if (!GameConfig.isOrcCampMap(currentMapPath)) {
            return;
        }

        MapLayer portalLayer = tiledMap.getLayers().get(GameConfig.LAYER_PORTAL);
        if (portalLayer == null) {
            return;
        }

        removeLegacyDynamicCampExitPortals(portalLayer);

        for (MapObject object : portalLayer.getObjects()) {
            if (isCampExitPortalObject(object)) {
                object.getProperties().remove(GameConfig.PROPERTY_PORTAL_HIDDEN);
            }
        }
    }

    private void prepareCampExitPortalsForRaid() {
        MapLayer portalLayer = tiledMap.getLayers().get(GameConfig.LAYER_PORTAL);
        if (portalLayer == null) {
            return;
        }

        removeLegacyDynamicCampExitPortals(portalLayer);

        for (MapObject object : portalLayer.getObjects()) {
            if (isCampExitPortalObject(object)) {
                object.getProperties().put(GameConfig.PROPERTY_PORTAL_HIDDEN, true);
            }
        }
    }

    private boolean isCampExitPortalObject(MapObject object) {
        if (GameConfig.PORTAL_CAMP_EXIT.equals(object.getName())) {
            return true;
        }

        String cel = object.getProperties().get("cel", String.class);
        return cel != null && cel.contains("villageLocation");
    }

    /** Stare portale tworzone w kodzie — usuwamy, zeby nie zaslanialy Tiled. */
    private void removeLegacyDynamicCampExitPortals(MapLayer portalLayer) {
        Iterator<MapObject> iterator = portalLayer.getObjects().iterator();
        while (iterator.hasNext()) {
            MapObject object = iterator.next();
            Boolean dynamic = object.getProperties().get("dynamic", Boolean.class);
            if (Boolean.TRUE.equals(dynamic) || "camp_exit".equals(object.getName())) {
                iterator.remove();
            }
        }
    }

    private boolean isPortalHidden(MapObject portal) {
        Boolean hidden = portal.getProperties().get(GameConfig.PROPERTY_PORTAL_HIDDEN, Boolean.class);
        return Boolean.TRUE.equals(hidden);
    }
    public String getSignText(Rectangle area) { return repository.getSignText(tiledMap, area); }
    public String getPickupItemNameInArea(Rectangle area) { return repository.getPickupItemNameInArea(tiledMap, area); }
    public boolean pickUpItem(Rectangle area, String name) { return repository.pickUpItem(tiledMap, area, name); }
    public List<Rectangle> getEnemySpawnAreas(String enemyType) { return repository.getEnemySpawnAreas(tiledMap, enemyType); }

    public List<EnemySpawnArea> getEnemySpawnAreas() { return repository.getEnemySpawnAreas(tiledMap); }

    public String getCurrentMapPath() {
        return currentMapPath;
    }

    public void renderBackground() { mapRenderer.render(bgLayers); }
    public void renderForeground() { mapRenderer.render(fgLayers); }

    public void updateCamera(float px, float py) {
        float viewportW = camera.viewportWidth * camera.zoom;
        float viewportH = camera.viewportHeight * camera.zoom;
        float cx = (mapWidth < viewportW) ? mapWidth / 2f : Math.max(viewportW/2, Math.min(px, mapWidth - viewportW/2));
        float cy = (mapHeight < viewportH) ? mapHeight / 2f : Math.max(viewportH/2, Math.min(py, mapHeight - viewportH/2));

        camera.position.set(Math.round(cx), Math.round(cy), 0);
        camera.update();
        mapRenderer.setView(camera);
    }

    public void resize(int w, int h) { camera.viewportWidth = w; camera.viewportHeight = h; camera.update(); }
    public void dispose() { tiledMap.dispose(); mapRenderer.dispose(); npcManager.dispose(); }

    public OrthographicCamera getCamera() { return camera; }
    public float getMapWidth() { return mapWidth; }
    public float getMapHeight() { return mapHeight; }
}
