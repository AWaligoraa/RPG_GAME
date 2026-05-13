package rpg.game.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.utils.GameConfig;

public class MapHandler {

    // Mapa: 50 kafli * 32px = 1600px
    public static final int   TILE_PX       = 32;
    public static final int   MAP_TILES_W   = 50;
    public static final int   MAP_TILES_H   = 50;
    public static final float MAP_WIDTH_PX  = MAP_TILES_W * TILE_PX; // 1600
    public static final float MAP_HEIGHT_PX = MAP_TILES_H * TILE_PX; // 1600

    private float currentMapWidth;
    private float currentMapHeight;

    private int[] backgroundLayers;
    private int[] foregroundLayers;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private OrthographicCamera camera;

    // Listy na różne typy kolizji
    private final Array<Rectangle> collisionRects = new Array<>();
    private final Array<Polygon> collisionPolygons = new Array<>();

    private Texture npcSheet;
    private final com.badlogic.gdx.utils.Array<rpg.game.entities.NPC> npcs = new com.badlogic.gdx.utils.Array<>();

    // Buforowany polygon gracza i tablica jego wierzchołków
    private final float[] polyVerts = new float[8];
    private final Polygon playerPolygonBuf = new Polygon();

    public MapHandler(String mapPath) {
        tiledMap = new TmxMapLoader().load(mapPath);
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, 1f);

        // Pobierz rozmiar bezpośrednio z wczytanego pliku .tmx:
        int tileW = tiledMap.getProperties().get("tilewidth", Integer.class);
        int mapW  = tiledMap.getProperties().get("width", Integer.class);
        int mapH  = tiledMap.getProperties().get("height", Integer.class);

        currentMapWidth = mapW * tileW;
        currentMapHeight = mapH * tileW;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.zoom = 0.65f;
        camera.update();

        Array<Integer> bgList = new Array<>();
        Array<Integer> fgList = new Array<>();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String name = tiledMap.getLayers().get(i).getName();

            if (name.startsWith("FG_")) {
                fgList.add(i);
            } else if (name.startsWith("BG_")) {
                bgList.add(i);
            }
        }

        backgroundLayers = toIntArray(bgList);
        foregroundLayers = toIntArray(fgList);

        loadCollisions();

        npcSheet = new Texture("graphics/characters/Male3.png");
        TextureRegion[][] regions = TextureRegion.split(npcSheet, 32, 48);

        MapLayer npcLayer = tiledMap.getLayers().get("NPC");
        if (npcLayer != null) {
            for (MapObject obj : npcLayer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle r = ((RectangleMapObject) obj).getRectangle();
                    String msg = obj.getProperties().get("wiadomosc", String.class);
                    String typ = obj.getProperties().get("npc_typ", String.class);

                    TextureRegion look;
                    if ("dziadek".equals(typ)) {
                        look = regions[10][0];
                    }
                    else if ("sprzedawca".equals(typ)) {
                        look = regions[1][0];
                    }
                    else if ("rybak".equals(typ)) {
                        look = regions[1][7];
                    }
                    else {
                        look = regions[0][0]; // Domyślny pierwszy NPC
                    }

                    npcs.add(new rpg.game.entities.NPC(look, r.x, r.y, msg, typ));
                }
            }
        }
    }

    private int[] toIntArray(Array<Integer> list) {
        int[] res = new int[list.size];
        for(int i=0; i<list.size; i++) res[i] = list.get(i);
        return res;
    }

    public void renderBackground() {
        mapRenderer.render(backgroundLayers);
    }

    public void renderForeground() {
        mapRenderer.render(foregroundLayers);
    }

    private void loadCollisions() {
        MapLayer layer = tiledMap.getLayers().get(GameConfig.LAYER_COLLISION);
        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                collisionRects.add(new Rectangle(r.x, r.y, r.width, r.height));
            } else if (obj instanceof PolygonMapObject) {
                Polygon p = ((PolygonMapObject) obj).getPolygon();
                collisionPolygons.add(p);
            }
        }
        Gdx.app.log("MapHandler", "Wczytano prostokątów: " + collisionRects.size + ", wielokątów: " + collisionPolygons.size);
    }

    public boolean isColliding(Rectangle playerBounds) {
        // 1. Sprawdzanie prostokątów
        for (Rectangle wall : collisionRects) {
            if (playerBounds.overlaps(wall)) return true;
        }

        // 2. Sprawdzanie wielokątów
        if (collisionPolygons.size > 0) {
            // Ustawiamy wierzchołki relatywnie do 0,0, aby móc bezpiecznie przesuwać Polygon
            polyVerts[0] = 0;
            polyVerts[1] = 0;
            polyVerts[2] = playerBounds.width;
            polyVerts[3] = 0;
            polyVerts[4] = playerBounds.width;
            polyVerts[5] = playerBounds.height;
            polyVerts[6] = 0;
            polyVerts[7] = playerBounds.height;

            // Zmuszamy LibGDX do odświeżenia geometrii obiektu Polygon
            playerPolygonBuf.setVertices(polyVerts);
            playerPolygonBuf.setPosition(playerBounds.x, playerBounds.y);

            for (Polygon poly : collisionPolygons) {
                // Szybki test Bounding Box żeby oszczędzić procesor
                if (!playerPolygonBuf.getBoundingRectangle().overlaps(poly.getBoundingRectangle())) continue;

                // Dokładny test na przenikanie
                if (Intersector.overlapConvexPolygons(playerPolygonBuf, poly)) {
                    return true;
                }
            }
        }

        return false;
    }

    public void updateCamera(float playerCenterX, float playerCenterY) {
        // Obliczamy faktyczny rozmiar widoku kamery (uwzględniając zoom)
        float viewportW = camera.viewportWidth * camera.zoom;
        float viewportH = camera.viewportHeight * camera.zoom;

        float halfW = viewportW / 2f;
        float halfH = viewportH / 2f;

        float cx;
        float cy;

        // OŚ X: Czy mapa jest węższa niż ekran?
        if (currentMapWidth < viewportW) {
            // Tak -> Ustaw kamerę sztywno na środku mapy
            cx = currentMapWidth / 2f;
        } else {
            // Nie -> Śledź gracza, ale nie wychodź poza krawędzie
            cx = Math.max(halfW, Math.min(playerCenterX, currentMapWidth - halfW));
        }

        // OŚ Y: Czy mapa jest niższa niż ekran?
        if (currentMapHeight < viewportH) {
            // Tak -> Ustaw kamerę sztywno na środku mapy
            cy = currentMapHeight / 2f;
        } else {
            // Nie -> Śledź gracza, ale nie wychodź poza krawędzie
            cy = Math.max(halfH, Math.min(playerCenterY, currentMapHeight - halfH));
        }

        // FIX MRUGANIA: Zaokrąglamy pozycję kamery do pełnych pikseli!
        camera.position.set(Math.round(cx), Math.round(cy), 0);
        camera.update();
        mapRenderer.setView(camera);
    }

    public void render() {
        mapRenderer.render();
    }

    public void resize(int w, int h) {
        camera.viewportWidth  = w;
        camera.viewportHeight = h;
        camera.update();
    }

    public OrthographicCamera getCamera() { return camera; }

    public void dispose() {
        tiledMap.dispose();
        mapRenderer.dispose();
        if (npcSheet != null) npcSheet.dispose();
    }

    public MapObject getPortalAt(Rectangle playerBounds) {
        MapLayer layer = tiledMap.getLayers().get("Portal");
        if (layer != null) {
            for (MapObject obj : layer.getObjects()) {
                if (obj instanceof RectangleMapObject) {
                    Rectangle r = ((RectangleMapObject) obj).getRectangle();
                    if (playerBounds.overlaps(r)) {
                        // Zwracamy cały obiekt, a nie tylko tekst!
                        return obj;
                    }
                }
            }
        }
        return null;
    }

    public String getSignText(Rectangle interactionArea) {
        MapLayer layer = tiledMap.getLayers().get("Znaki");
        if (layer == null) {
            return null;
        }

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                String txt = obj.getProperties().get("tekst", String.class);
                if (interactionArea.overlaps(r)) {
                    return txt;
                }
            }
        }
        return null;
    }

    public float getMapWidth() { return currentMapWidth; }
    public float getMapHeight() { return currentMapHeight; }

    public void drawNPCs(com.badlogic.gdx.graphics.g2d.SpriteBatch batch) {
        for (rpg.game.entities.NPC npc : npcs) {
            npc.draw(batch);
        }
    }

    public String getNPCText(Rectangle interactionArea) {
        for (rpg.game.entities.NPC npc : npcs) {
            if (interactionArea.overlaps(npc.getBounds())) {
                return npc.getMessage();
            }
        }
        return null;
    }

    public boolean pickUpItem(Rectangle playerBounds, String itemName) {
        MapLayer layer = tiledMap.getLayers().get("Przedmioty");
        if (layer != null) {
            for (MapObject obj : layer.getObjects()) {
                if (obj.getName() != null && obj.getName().equals(itemName)) {
                    Rectangle r = ((RectangleMapObject) obj).getRectangle();
                    if (playerBounds.overlaps(r)) {
                        layer.getObjects().remove(obj); // Usuwamy miecz z mapy po podniesieniu
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public rpg.game.entities.NPC getNPCAt(Rectangle interactionArea) {
        for (rpg.game.entities.NPC npc : npcs) {
            if (interactionArea.overlaps(npc.getBounds())) {
                return npc;
            }
        }
        return null;
    }
}
