package rpg.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.world.MapHandler;
import rpg.game.utils.GameConfig; // Importujemy nasz nowy plik

public class Player {

    private static final int SPRITE_SIZE = 32;
    private static final int DRAW_SIZE   = 32;

    private static final float HITBOX_W        = 20f;
    private static final float HITBOX_H        = 16f;
    private static final float HITBOX_OFFSET_X = (DRAW_SIZE - HITBOX_W) / 2f;
    private static final float HITBOX_OFFSET_Y = 2f;

    private Texture walkSheet;
    private Animation<TextureRegion> walkUp, walkDown, walkLeft, walkRight;
    private TextureRegion idleUp, idleDown, idleLeft, idleRight;

    private float stateTime = 0f;

    private float x;
    private float y;
    private float speed = 360f;
    private int gold = 2137;
    private int hp = 50;
    private int maxHp = 100;
    private int exp = 100;
    private int requiredExp = 100;

    private enum Direction { UP, DOWN, LEFT, RIGHT }
    private Direction currentDirection = Direction.DOWN;
    private boolean   isMoving = false;

    private final Rectangle bounds = new Rectangle();

    private Item[] inventory = new Item[6];

    public Player() {
        x = 1080;
        y = 250;
        updateBounds();

        walkSheet = new Texture(Gdx.files.internal(GameConfig.PLAYER_TEXTURE));
        TextureRegion[][] tmp = TextureRegion.split(walkSheet, SPRITE_SIZE, SPRITE_SIZE);

        walkDown  = createAnimation(tmp[0], 3); // Rząd 0 (pierwszy na samej górze)
        walkLeft  = createAnimation(tmp[1], 3); // Rząd 1
        walkRight = createAnimation(tmp[2], 3); // Rząd 2
        walkUp    = createAnimation(tmp[3], 3); // Rząd 3

        idleDown  = tmp[0][0]; // Pojedyncza stojąca klatka (zazwyczaj środkowa lub pierwsza)
        idleLeft  = tmp[1][0];
        idleRight = tmp[2][0];
        idleUp    = tmp[3][0];

        for (int i = 0; i < 6; i++) inventory[i] = null;
    }

    private Animation<TextureRegion> createAnimation(TextureRegion[] row, int frames) {
        TextureRegion[] f = new TextureRegion[frames];
        System.arraycopy(row, 0, f, 0, frames);
        return new Animation<>(0.1f, f);
    }

    public void update(float delta, MapHandler mapHandler) {
        isMoving = false;
        float dx = 0, dy = 0;

        if      (Gdx.input.isKeyPressed(Input.Keys.W)) { dy =  speed * delta; currentDirection = Direction.UP;    isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.S)) { dy = -speed * delta; currentDirection = Direction.DOWN;  isMoving = true; }

        if      (Gdx.input.isKeyPressed(Input.Keys.A)) { dx = -speed * delta; currentDirection = Direction.LEFT;  isMoving = true; }
        else if (Gdx.input.isKeyPressed(Input.Keys.D)) { dx =  speed * delta; currentDirection = Direction.RIGHT; isMoving = true; }

        if (dx != 0) {
            x += dx;
            updateBounds();
            if (mapHandler.isColliding(bounds)) { x -= dx; updateBounds(); }
        }

        if (dy != 0) {
            y += dy;
            updateBounds();
            if (mapHandler.isColliding(bounds)) { y -= dy; updateBounds(); }
        }

        x = Math.max(0, Math.min(x, mapHandler.getMapWidth()  - DRAW_SIZE));
        y = Math.max(0, Math.min(y, mapHandler.getMapHeight() - DRAW_SIZE));
        updateBounds();

        stateTime = isMoving ? stateTime + delta : 0f;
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

    public float getCenterX() { return x + DRAW_SIZE / 2f; }
    public float getCenterY() { return y + DRAW_SIZE / 2f; }
    public float getX()      { return x; }
    public float getY()      { return y; }
    public float getWidth()  { return DRAW_SIZE; }
    public float getHeight() { return DRAW_SIZE; }
    public void dispose() { walkSheet.dispose(); }
    public Rectangle getBounds() { return bounds; }

    public void teleport(float newX, float newY) {
        this.x = newX;
        this.y = newY;
        updateBounds();
    }

    public int getGold() {return gold;}
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getExp() { return exp; }
    public int getRequiredExp() { return requiredExp; }

    public Item[] getInventory() { return inventory;}
    public void setItemInSlot(int slot, Item item) {
        if (slot >= 0 && slot < 5) inventory[slot] = item;
    }
    public boolean addItem(Item item) {
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] == null) {
                inventory[i] = item;
                return true;
            }
        }
        return false;
    }
    public void removeGold(int amount) {
        this.gold -= amount;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public void removeItem(int slot) {
        if (slot >= 0 && slot < inventory.length) {
            inventory[slot] = null;
        }
    }
}
