package rpg.game.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.utils.GameConfig;

public class CollisionMap {
    private final Array<Rectangle> collisionRects = new Array<>();
    private final Array<Polygon> collisionPolygons = new Array<>();
    private final float[] polyVerts = new float[8];
    private final Polygon playerPolygonBuf = new Polygon();

    public void load(TiledMap tiledMap) {
        collisionRects.clear();
        collisionPolygons.clear();
        MapLayer layer = tiledMap.getLayers().get(GameConfig.LAYER_COLLISION);
        if (layer == null) return;

        for (MapObject obj : layer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                collisionRects.add(new Rectangle(((RectangleMapObject) obj).getRectangle()));
            } else if (obj instanceof PolygonMapObject) {
                collisionPolygons.add(new Polygon(((PolygonMapObject) obj).getPolygon().getTransformedVertices()));
            }
        }
    }

    public boolean isColliding(Rectangle bounds) {
        for (Rectangle wall : collisionRects) {
            if (bounds.overlaps(wall)) return true;
        }

        if (collisionPolygons.size > 0) {
            polyVerts[0] = 0; polyVerts[1] = 0;
            polyVerts[2] = bounds.width; polyVerts[3] = 0;
            polyVerts[4] = bounds.width; polyVerts[5] = bounds.height;
            polyVerts[6] = 0; polyVerts[7] = bounds.height;

            playerPolygonBuf.setVertices(polyVerts);
            playerPolygonBuf.setPosition(bounds.x, bounds.y);

            for (Polygon poly : collisionPolygons) {
                if (Intersector.overlapConvexPolygons(playerPolygonBuf, poly)) return true;
            }
        }
        return false;
    }
}
