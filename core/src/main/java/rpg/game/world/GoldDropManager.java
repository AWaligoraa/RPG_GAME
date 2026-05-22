package rpg.game.world;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.entities.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GoldDropManager {
    public static final int ORC_GOLD_AMOUNT = 40;
    private static final float DRAW_SIZE = 30f;
    private static final int ICON_SIZE = 32;
    private static final int COIN_ICON_X = 192;
    private static final int COIN_ICON_Y = 384;

    private final TextureRegion coinIcon;
    private final List<GoldDrop> drops = new ArrayList<>();

    public GoldDropManager(Texture iconsTexture) {
        coinIcon = new TextureRegion(iconsTexture, COIN_ICON_X, COIN_ICON_Y, ICON_SIZE, ICON_SIZE);
    }

    public void spawn(float centerX, float centerY, int amount) {
        drops.add(new GoldDrop(centerX, centerY, amount));
    }

    public GoldDrop findInArea(Rectangle area) {
        for (GoldDrop drop : drops) {
            if (drop.overlaps(area)) {
                return drop;
            }
        }
        return null;
    }

    public boolean tryPickup(Rectangle area, Player player) {
        Iterator<GoldDrop> iterator = drops.iterator();
        while (iterator.hasNext()) {
            GoldDrop drop = iterator.next();
            if (drop.overlaps(area)) {
                player.addGold(drop.getAmount());
                iterator.remove();
                System.out.println("Podniosles " + drop.getAmount() + " zlota!");
                return true;
            }
        }
        return false;
    }

    public void draw(SpriteBatch batch) {
        for (GoldDrop drop : drops) {
            batch.draw(coinIcon, drop.getDrawX(), drop.getDrawY(), DRAW_SIZE, DRAW_SIZE);
        }
    }

    public void clear() {
        drops.clear();
    }
}
