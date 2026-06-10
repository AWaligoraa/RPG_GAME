package rpg.game.npc;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.player.Player;
import rpg.game.quest.QuestState;

public class NpcManager {
    private static final String QUEST_MARKER_PATH = "ui/questionMark.png";

    private final Array<NPC> npcs = new Array<>();
    private final NpcFactory npcFactory = new NpcFactory();
    private Texture npcSheet;
    private Texture questMarkerTexture;
    private TextureRegion questMarkerRegion;

    public void load(TiledMap tiledMap) {
        dispose();
        npcSheet = new Texture("graphics/characters/Male3.png");
        questMarkerTexture = new Texture(QUEST_MARKER_PATH);
        questMarkerRegion = new TextureRegion(questMarkerTexture);
        TextureRegion[][] sprites = TextureRegion.split(npcSheet, 32, 48);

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

                npcs.add(npcFactory.create(typ, r.x, r.y, msg, sprites));
            }
        }
    }

    // Rysuje NPC oraz opcjonalny znak questa nad glowa.
    public void draw(SpriteBatch batch, QuestState questState, Player player) {
        for (NPC npc : npcs) {
            npc.draw(batch);

            if (questMarkerRegion != null && npc.shouldShowQuestMarker(questState, player)) {
                npc.drawQuestMarker(batch, questMarkerRegion);
            }
        }
    }

    public NPC getAt(Rectangle area) {
        for (NPC npc : npcs) {
            if (area.overlaps(npc.getBounds())) return npc;
        }
        return null;
    }

    public void dispose() {
        if (npcSheet != null) npcSheet.dispose();
        if (questMarkerTexture != null) questMarkerTexture.dispose();
        npcSheet = null;
        questMarkerTexture = null;
        questMarkerRegion = null;
        npcs.clear();
    }
}
