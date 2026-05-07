package rpg.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.world.MapHandler;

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

    public float x;
    public float y;
    public float speed = 120f;

    private enum Direction { UP, DOWN, LEFT, RIGHT }
    private Direction currentDirection = Direction.DOWN;
    private boolean   isMoving = false;

    private final Rectangle bounds = new Rectangle();

    public Player() {
        x = 1110;
        y = 250;
        updateBounds();

        walkSheet = new Texture(Gdx.files.internal("player.png"));
        TextureRegion[][] tmp = TextureRegion.split(walkSheet, SPRITE_SIZE, SPRITE_SIZE);

        walkUp    = createAnimation(tmp[8],  9);
        walkLeft  = createAnimation(tmp[9],  9);
        walkDown  = createAnimation(tmp[10], 9);
        walkRight = createAnimation(tmp[11], 9);

        idleUp    = tmp[8][0];
        idleLeft  = tmp[9][0];
        idleDown  = tmp[10][0];
        idleRight = tmp[11][0];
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

        // FIX MRUGANIA: Rysujemy gracza na zaokrąglonych, całkowitych pozycjach pikseli
        batch.draw(frame, Math.round(x), Math.round(y), DRAW_SIZE, DRAW_SIZE);
    }

    public float getCenterX() { return x + DRAW_SIZE / 2f; }
    public float getCenterY() { return y + DRAW_SIZE / 2f; }

    public float getX()      { return x; }
    public float getY()      { return y; }
    public float getWidth()  { return DRAW_SIZE; }
    public float getHeight() { return DRAW_SIZE; }

    public void dispose() {
        walkSheet.dispose();
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void teleport(float newX, float newY) {
        this.x = newX;
        this.y = newY;
        updateBounds();
    }
}
