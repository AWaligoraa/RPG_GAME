package rpg.game.world;

import com.badlogic.gdx.math.Rectangle;

public class GoldDrop {
    private static final float PICKUP_SIZE = 32f;

    private final float x;
    private final float y;
    private final int amount;
    private final Rectangle pickupBounds;

    public GoldDrop(float centerX, float centerY, int amount) {
        this.amount = amount;
        this.x = centerX - PICKUP_SIZE / 2f;
        this.y = centerY - PICKUP_SIZE / 2f;
        this.pickupBounds = new Rectangle(x, y, PICKUP_SIZE, PICKUP_SIZE);
    }

    public boolean overlaps(Rectangle area) {
        return pickupBounds.overlaps(area);
    }

    public float getDrawX() {
        return x;
    }

    public float getDrawY() {
        return y;
    }

    public int getAmount() {
        return amount;
    }
}
