package rpg.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Player {
    // Ustawienia animacji
    private static final int FRAME_COLS = 13; // LPC ma zazwyczaj 13 kolumn (używamy pierwszych 9 do chodu)
    private static final int FRAME_ROWS = 21; // Cały arkusz ma 21 wierszy
    private static final int TILE_SIZE = 64;  // Każda klatka to 64x64

    private Texture walkSheet;
    private Animation<TextureRegion> walkUp, walkDown, walkLeft, walkRight;
    private TextureRegion idleUp, idleDown, idleLeft, idleRight;

    private float stateTime;
    public float x = 100, y = 100;
    public float speed = 150f;

    private enum Direction { UP, DOWN, LEFT, RIGHT }
    private Direction currentDirection = Direction.DOWN;
    private boolean isMoving = false;

    public Player() {
        walkSheet = new Texture(Gdx.files.internal("player.png"));

        TextureRegion[][] tmp = TextureRegion.split(walkSheet, TILE_SIZE, TILE_SIZE);

        walkUp = createAnimation(tmp[8], 9); //wiersz 9 w moim player.png to chodzenie do gory czyli tmp[8]
        walkLeft = createAnimation(tmp[9], 9);
        walkDown = createAnimation(tmp[10], 9);
        walkRight = createAnimation(tmp[11], 9);

        idleUp = tmp[8][0];
        idleLeft = tmp[9][0];
        idleDown = tmp[10][0];
        idleRight = tmp[11][0];

        stateTime = 0f;
    }

    private Animation<TextureRegion> createAnimation(TextureRegion[] row, int frames) {
        TextureRegion[] animationFrames = new TextureRegion[frames];
        System.arraycopy(row, 0, animationFrames, 0, frames);
        return new Animation<>(0.1f, animationFrames); // 0.1f to szybkość klatek
    }

    public void update(float delta) {
        isMoving = false;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) {
            y += speed * delta;
            currentDirection = Direction.UP;
            isMoving = true;
        } else if (Gdx.input.isKeyPressed(Input.Keys.S)) {
            y -= speed * delta;
            currentDirection = Direction.DOWN;
            isMoving = true;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)) {
            x -= speed * delta;
            currentDirection = Direction.LEFT;
            isMoving = true;
        } else if (Gdx.input.isKeyPressed(Input.Keys.D)) {
            x += speed * delta;
            currentDirection = Direction.RIGHT;
            isMoving = true;
        }

        if (isMoving) {
            stateTime += delta;
        } else {
            stateTime = 0; // Reset czasu animacji, gdy stoi
        }
    }

    public void draw(SpriteBatch batch) {
        TextureRegion frame;

        switch (currentDirection) {
            case UP:    frame = isMoving ? walkUp.getKeyFrame(stateTime, true) : idleUp; break;
            case LEFT:  frame = isMoving ? walkLeft.getKeyFrame(stateTime, true) : idleLeft; break;
            case RIGHT: frame = isMoving ? walkRight.getKeyFrame(stateTime, true) : idleRight; break;
            default:    frame = isMoving ? walkDown.getKeyFrame(stateTime, true) : idleDown; break;
        }

        batch.draw(frame, x, y);
    }

    public void dispose() {
        walkSheet.dispose();
    }
}
