package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.player.Player;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// Bazowa klasa dla wszystkich NPC. Konkretne NPC trzymaja wlasna logike rozmowy.
public abstract class NPC {
    private static final float QUEST_MARKER_SIZE = 24f;
    private static final float QUEST_MARKER_Y_OFFSET = 52f;

    private final TextureRegion frame;
    private final float x;
    private final float y;
    private final String message;
    private final Rectangle bounds;

    protected NPC(TextureRegion frame, float x, float y, String message) {
        this.frame = frame;
        this.x = x;
        this.y = y;
        this.message = message;
        this.bounds = new Rectangle(x, y, 32, 32);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(frame, Math.round(x), Math.round(y), 32, 48);
    }

    // Rysuje znak questa nad glowa NPC.
    public void drawQuestMarker(SpriteBatch batch, TextureRegion marker) {
        float markerX = x + 16f - QUEST_MARKER_SIZE / 2f;
        float markerY = y + QUEST_MARKER_Y_OFFSET;
        batch.draw(marker, Math.round(markerX), Math.round(markerY), QUEST_MARKER_SIZE, QUEST_MARKER_SIZE);
    }

    // Domyslnie NPC nie ma markera questa.
    public boolean shouldShowQuestMarker(QuestState questState, Player player) {
        return false;
    }

    public String getMessage() { return message == null ? "" : message; }
    public Rectangle getBounds() { return bounds; }

    public abstract void interact(GameScreen gameScreen, Player player, MapHandler mapHandler);
}
