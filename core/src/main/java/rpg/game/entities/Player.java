package rpg.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;
import rpg.game.utils.GameConfig;

public class Player {

    private static final int SPRITE_SIZE = 32;
    private static final int DRAW_SIZE   = 32;

    private static final float HITBOX_W        = 20f;
    private static final float HITBOX_H        = 16f;
    private static final float HITBOX_OFFSET_X = (DRAW_SIZE - HITBOX_W) / 2f;
    private static final float HITBOX_OFFSET_Y = 2f;

    // Grafika i animacje
    private Texture walkSheet;
    private Animation<TextureRegion> walkUp, walkDown, walkLeft, walkRight;
    private TextureRegion idleUp, idleDown, idleLeft, idleRight;
    private float stateTime = 0f;

    // Stan gracza
    private float x = 1080;
    private float y = 250;
    private float speed = 360f;
    private int gold = 2137;
    private int hp = 50;
    private int maxHp = 100;
    private int exp = 100;
    private int requiredExp = 100;

    private Direction currentDirection = Direction.DOWN;
    private boolean isMoving = false;

    private final Rectangle bounds = new Rectangle();
    private final Inventory inventory = new Inventory(); // Nowa klasa Inventory

    public Player() {
        updateBounds();

        walkSheet = new Texture(Gdx.files.internal(GameConfig.PLAYER_TEXTURE));
        TextureRegion[][] tmp = TextureRegion.split(walkSheet, SPRITE_SIZE, SPRITE_SIZE);

        walkDown  = createAnimation(tmp[0], 3);
        walkLeft  = createAnimation(tmp[1], 3);
        walkRight = createAnimation(tmp[2], 3);
        walkUp    = createAnimation(tmp[3], 3);

        idleDown  = tmp[0][0];
        idleLeft  = tmp[1][0];
        idleRight = tmp[2][0];
        idleUp    = tmp[3][0];
    }

    private Animation<TextureRegion> createAnimation(TextureRegion[] row, int frames) {
        TextureRegion[] f = new TextureRegion[frames];
        System.arraycopy(row, 0, f, 0, frames);
        return new Animation<>(0.1f, f);
    }

    // TYLKO LOGIKA FIZYKI (wywoływana przez PlayerController)
    public void move(float dx, float dy, MapHandler mapHandler) {
        if (dx != 0) {
            x += dx;
            updateBounds();
            if (mapHandler.isColliding(bounds)) {
                x -= dx;
                updateBounds();
            }
        }

        if (dy != 0) {
            y += dy;
            updateBounds();
            if (mapHandler.isColliding(bounds)) {
                y -= dy;
                updateBounds();
            }
        }

        // Blokada krawędzi mapy
        x = Math.max(0, Math.min(x, mapHandler.getMapWidth()  - DRAW_SIZE));
        y = Math.max(0, Math.min(y, mapHandler.getMapHeight() - DRAW_SIZE));
        updateBounds();
    }

    private void updateBounds() {
        bounds.set(x + HITBOX_OFFSET_X, y + HITBOX_OFFSET_Y, HITBOX_W, HITBOX_H);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion frame;
        switch (currentDirection) {
            case UP:    frame = isMoving ? walkUp.getKeyFrame(stateTime, true)    : idleUp;    break;
            case LEFT:  frame = isMoving ? walkLeft.getKeyFrame(stateTime, true)  : idleLeft;  break;
            case RIGHT: frame = isMoving ? walkRight.getKeyFrame(stateTime, true) : idleRight; break;
            default:    frame = isMoving ? walkDown.getKeyFrame(stateTime, true)  : idleDown;  break;
        }
        batch.draw(frame, Math.round(x), Math.round(y), DRAW_SIZE, DRAW_SIZE);
    }

    // Metody dla kontrolera
    public void updateAnimationTime(float delta) {
        stateTime = isMoving ? stateTime + delta : 0f;
    }

    public void teleport(float newX, float newY) {
        this.x = newX;
        this.y = newY;
        updateBounds();
    }

    // Gettery i Settery
    public float getCenterX() { return x + DRAW_SIZE / 2f; }
    public float getCenterY() { return y + DRAW_SIZE / 2f; }
    public Rectangle getBounds() { return bounds; }
    public float getSpeed() { return speed; }

    public void setMoving(boolean moving) { this.isMoving = moving; }
    public void setDirection(Direction dir) { this.currentDirection = dir; }

    public Inventory getInventory() { return inventory; }

    public int getGold() { return gold; }
    public void addGold(int amount) { this.gold += amount; }
    public void removeGold(int amount) { this.gold -= amount; }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getExp() { return exp; }
    public int getRequiredExp() { return requiredExp; }

    public void dispose() {
        if (walkSheet != null) walkSheet.dispose();
    }
}
