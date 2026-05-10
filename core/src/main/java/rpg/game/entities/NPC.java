package rpg.game.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public class NPC {
    private TextureRegion frame;
    private float x, y;
    private String message;
    private Rectangle bounds;
    private String type;

    public NPC(TextureRegion frame, float x, float y, String message, String type) {
        this.frame = frame;
        this.x = x;
        this.y = y;
        this.message = message;
        this.type = type;
        this.bounds = new Rectangle(x, y, 32, 32);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(frame, Math.round(x), Math.round(y), 32, 48);
    }

    public String getMessage() { return message; }
    public Rectangle getBounds() { return bounds; }
    public String getType() { return type; }
}
