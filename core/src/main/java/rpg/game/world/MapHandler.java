package rpg.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.utils.QuestState;

public class MapHandler {
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;

    private float mapWidth, mapHeight;
    private int[] bgLayers, fgLayers;

    private String currentMapPath;

    private QuestState questState;

    // Pod-moduły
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

        // Inicjalizacja warstw i modułów
        setupLayers();
        collisionMap.load(tiledMap);
        npcManager.load(tiledMap);
    }

    private void setupLayers() {
        Array<Integer> bg = new Array<>(), fg = new Array<>();
        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String name = tiledMap.getLayers().get(i).getName();
            if (name.startsWith("FG_")) fg.add(i); else if (name.startsWith("BG_")) bg.add(i);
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

        com.badlogic.gdx.maps.MapLayer portalLayer = tiledMap.getLayers().get("Portal");
        if (portalLayer != null) {
            for (MapObject object : portalLayer.getObjects()) {
                if ("Brama".equals(object.getName()) && object instanceof RectangleMapObject) {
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
    }

    private boolean isGateOpen() {
        return questState != null && questState.isForestUnlocked();
    }

    // Delegacja zadań
    public void drawNPCs(SpriteBatch batch) { npcManager.draw(batch); }
    public rpg.game.entities.NPC getNPCAt(Rectangle area) { return npcManager.getAt(area); }
    public MapObject getPortalAt(Rectangle bounds) { return repository.getPortal(tiledMap, bounds); }
    public String getSignText(Rectangle area) { return repository.getSignText(tiledMap, area); }
    public String getPickupItemNameInArea(Rectangle area) { return repository.getPickupItemNameInArea(tiledMap, area); }
    public boolean pickUpItem(Rectangle area, String name) { return repository.pickUpItem(tiledMap, area, name); }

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
    public String getCurrentMapPath() { return currentMapPath; }


}
