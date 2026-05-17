package rpg.game.world;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.entities.NPC;

public class NpcManager {
    private final Array<NPC> npcs = new Array<>();
    private Texture npcSheet;

    public void load(TiledMap tiledMap) {
        dispose();
        npcSheet = new Texture("graphics/characters/Male3.png");
        TextureRegion[][] regions = TextureRegion.split(npcSheet, 32, 48);

        MapLayer npcLayer = tiledMap.getLayers().get("NPC");
        if (npcLayer == null) return;

        for (MapObject obj : npcLayer.getObjects()) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();

                String msg = obj.getProperties().get("wiadomosc", String.class);

                String typ = obj.getProperties().get("npc_typ", String.class);
                if (typ == null) {
                    typ = obj.getProperties().get("npc_type", String.class);
                }

                if (typ == null) {
                    typ = "nieznany";
                }

                // WYBIERANIE WYGLĄDU (Możesz tu łatwo podmienić numery rzędów!)
                TextureRegion look;
                if (typ.equalsIgnoreCase("dziadek")) {
                    look = regions[10][0];
                }
                else if (typ.equalsIgnoreCase("sprzedawca")) {
                    look = regions[1][0];
                }
                else if (typ.equalsIgnoreCase("tajemniczaosoba")) {
                    look = regions[4][0];
                }
                else {
                    look = regions[0][0];
                }

                npcs.add(new NPC(look, r.x, r.y, msg, typ));
            }
        }
    }

    public void draw(SpriteBatch batch) {
        for (NPC npc : npcs) npc.draw(batch);
    }

    public NPC getAt(Rectangle area) {
        for (NPC npc : npcs) {
            if (area.overlaps(npc.getBounds())) return npc;
        }
        return null;
    }

    public void dispose() {
        if (npcSheet != null) npcSheet.dispose();
        npcs.clear();
    }
}
