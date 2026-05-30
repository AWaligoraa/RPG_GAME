package rpg.game.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;
import java.util.List;
import rpg.game.enemies.EnemySpawnArea;
import rpg.game.utils.GameConfig;

public class MapObjectRepository {
    public MapObject getPortal(TiledMap map, Rectangle bounds) {
        MapLayer layer = map.getLayers().get(GameConfig.LAYER_PORTAL);
        if (layer == null) return null;
        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject && bounds.overlaps(((RectangleMapObject) obj).getRectangle())) return obj;
        }
        return null;
    }

    public Rectangle getPortalBoundsByName(TiledMap map, String portalName) {
        if (portalName == null) {
            return null;
        }

        MapLayer layer = map.getLayers().get(GameConfig.LAYER_PORTAL);
        if (layer == null) {
            return null;
        }

        for (MapObject obj : layer.getObjects()) {
            if (portalName.equals(obj.getName()) && obj instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) obj).getRectangle();
                return new Rectangle(rect);
            }
        }

        return null;
    }

    public String getSignText(TiledMap map, Rectangle area) {
        MapLayer layer = map.getLayers().get(GameConfig.LAYER_SIGNS);
        if (layer == null) return null;
        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject && area.overlaps(((RectangleMapObject) obj).getRectangle())) {
                return obj.getProperties().get("tekst", String.class);
            }
        }
        return null;
    }

    public String getPickupItemNameInArea(TiledMap map, Rectangle area) {
        MapLayer layer = map.getLayers().get(GameConfig.LAYER_PICKUP_ITEMS);
        if (layer == null) {
            return null;
        }

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                if (area.overlaps(r)) {
                    return obj.getName();
                }
            }
        }
        return null;
    }

    public boolean pickUpItem(TiledMap map, Rectangle area, String itemName) {
        MapLayer layer = map.getLayers().get(GameConfig.LAYER_PICKUP_ITEMS);
        if (layer == null) return false;

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject && itemName.equals(obj.getName())) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                if (area.overlaps(r)) {
                    layer.getObjects().remove(obj);
                    return true;
                }
            }
        }
        return false;
    }

    public List<Rectangle> getEnemySpawnAreas(TiledMap map, String enemyType) {
        List<Rectangle> areas = new ArrayList<>();
        for (EnemySpawnArea spawnArea : getEnemySpawnAreas(map)) {
            if (enemyType == null || enemyType.equalsIgnoreCase(spawnArea.enemyType())) {
                areas.add(new Rectangle(spawnArea.bounds()));
            }
        }
        return areas;
    }

    public List<EnemySpawnArea> getEnemySpawnAreas(TiledMap map) {
        List<EnemySpawnArea> areas = new ArrayList<>();
        MapLayer layer = map.getLayers().get(GameConfig.LAYER_ENEMY_SPAWNS);
        if (layer == null) {
            return areas;
        }

        for (MapObject obj : layer.getObjects()) {
            if (!(obj instanceof RectangleMapObject)) {
                continue;
            }

            String type = obj.getProperties().get(GameConfig.PROPERTY_ENEMY_TYPE, String.class);
            if (type == null || type.isBlank()) {
                type = GameConfig.ENEMY_TYPE_ORC;
            }

            Rectangle rect = ((RectangleMapObject) obj).getRectangle();
            areas.add(new EnemySpawnArea(
                new Rectangle(rect.x, rect.y, rect.width, rect.height),
                type
            ));
        }

        return areas;
    }
}
