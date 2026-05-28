package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// Bazowa klasa dla wszystkich NPC. Konkretne NPC trzymaja wlasna logike rozmowy.
public abstract class NPC {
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

    public String getMessage() { return message == null ? "" : message; }
    public Rectangle getBounds() { return bounds; }

    public abstract void interact(GameScreen gameScreen, Player player, MapHandler mapHandler);
}
