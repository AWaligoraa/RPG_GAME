package rpg.game.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public class Orc {
    // Stany Orka
    public enum State { IDLE, WALKING, ATTACKING, DYING, DEAD }
    public State currentState = State.IDLE;
    private Direction currentDirection = Direction.DOWN; // Domyślny kierunek patrzenia

    // ==========================================
    // ROZMIARY I SKALOWANIE
    // ==========================================
    private static final int FRAME_SIZE = 64;   // Twoja klatka to idealny kwadrat 64x64
    private static final float HITBOX_W = 32f;  // Hitbox szerokość (żeby mieścił się między drzewami)
    private static final float HITBOX_H = 32f;  // Hitbox wysokość

    private static final float SCALE = 1.2f;
    private static final float DRAW_SIZE = FRAME_SIZE * SCALE;

    private static final float DRAW_OFFSET_X = (DRAW_SIZE - HITBOX_W) / 2f;
    private static final float DRAW_OFFSET_Y = 6f;

    private float x, y;
    private int hp = 50;

    private float attackCooldown = 0f;

    // Zmienne AI (Sztuczna Inteligencja)
    private float speed = 60f;
    private float chaseRadius = 250f;
    private float attackRadius = 45f;
    private float roamTimer = 0f;
    private float roamDirX = 0f, roamDirY = 0f;

    // Tablice animacji (po 4 kierunki dla każdej akcji)
    private Animation<TextureRegion>[] idleAnimations = new Animation[4];
    private Animation<TextureRegion>[] walkAnimations = new Animation[4];
    private Animation<TextureRegion>[] attackAnimations = new Animation[4];
    private Animation<TextureRegion>[] deathAnimations = new Animation[4];

    private float stateTime = 0f;
    private Rectangle bounds;

    public Orc(float startX, float startY, Texture idleTex, Texture walkTex, Texture attackTex, Texture deathTex) {
        this.x = startX;
        this.y = startY;
        this.bounds = new Rectangle(x, y, HITBOX_W, HITBOX_H);

        // Ładujemy animacje - kod sam obliczy ile klatek ma arkusz na podstawie FRAME_SIZE
        loadAnimations(idleTex, idleAnimations, FRAME_SIZE, 0.15f);
        loadAnimations(walkTex, walkAnimations, FRAME_SIZE, 0.1f);
        loadAnimations(attackTex, attackAnimations, FRAME_SIZE, 0.12f);
        loadAnimations(deathTex, deathAnimations, FRAME_SIZE, 0.15f);
    }

    private void loadAnimations(Texture tex, Animation<TextureRegion>[] animArray, int frameSize, float frameDuration) {
        int cols = tex.getWidth() / frameSize;
        int rows = tex.getHeight() / frameSize;
        TextureRegion[][] tmp = TextureRegion.split(tex, frameSize, frameSize);

        // Rzędy: 0-Dół, 1-Góra, 2-Lewo, 3-Prawo
        for (int dir = 0; dir < 4; dir++) {
            if (dir >= rows) break; // Zabezpieczenie przed błędem, gdyby arkusz był za mały

            TextureRegion[] frames = new TextureRegion[cols];
            for (int i = 0; i < cols; i++) {
                frames[i] = tmp[dir][i];
            }
            animArray[dir] = new Animation<>(frameDuration, frames);
        }
    }

    private int getDirIndex(Direction dir) {
        switch (dir) {
            case DOWN:  return 0;
            case UP:    return 1;
            case LEFT:  return 2;
            case RIGHT: return 3;
            default:    return 0;
        }
    }

    public void takeDamage(int dmg, Player player) {
        if (currentState == State.DYING || currentState == State.DEAD) return;

        hp -= dmg;
        System.out.println("Trafiłeś Orka! Pozostało mu: " + hp + " HP.");

        if (hp <= 0) {
            currentState = State.DYING;
            stateTime = 0f;
            player.addGold(15);
        } else {
            // Gdy dostanie cios z pleców, od razu zwraca na Ciebie uwagę
            roamTimer = 0;
        }
    }

    public void update(float delta, Player player, MapHandler mapHandler) {
        stateTime += delta;

        // Zmniejszamy czas oczekiwania na kolejny atak
        if (attackCooldown > 0) {
            attackCooldown -= delta;
        }

        if (currentState == State.DYING || currentState == State.DEAD) {
            int dirIndex = getDirIndex(currentDirection);
            if (currentState == State.DYING && deathAnimations[dirIndex].isAnimationFinished(stateTime)) {
                currentState = State.DEAD;
            }
            return;
        }

        if (currentState == State.ATTACKING) {
            int dirIndex = getDirIndex(currentDirection);
            if (attackAnimations[dirIndex].isAnimationFinished(stateTime)) {
                currentState = State.IDLE;
                attackCooldown = 1.5f;
            } else {
                return;
            }
        }

        // --- SZTUCZNA INTELIGENCJA (AI) ---
        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();
        float orcCenterX = x + HITBOX_W / 2f;
        float orcCenterY = y + HITBOX_H / 2f;

        float distance = (float) Math.sqrt(Math.pow(playerCenterX - orcCenterX, 2) + Math.pow(playerCenterY - orcCenterY, 2));

        float dx = 0, dy = 0;

        if (distance < attackRadius && attackCooldown <= 0) {
            currentState = State.ATTACKING;
            stateTime = 0f;

            if (Math.abs(playerCenterX - orcCenterX) > Math.abs(playerCenterY - orcCenterY)) {
                currentDirection = (playerCenterX < orcCenterX) ? Direction.LEFT : Direction.RIGHT;
            } else {
                currentDirection = (playerCenterY < orcCenterY) ? Direction.DOWN : Direction.UP;
            }
            return;

        } else if (distance < chaseRadius) {
            // GRACZ BLISKO -> GONIMY GO!
            currentState = State.WALKING;
            if (playerCenterX < orcCenterX) dx = -1;
            else if (playerCenterX > orcCenterX) dx = 1;

            if (playerCenterY < orcCenterY) dy = -1;
            else if (playerCenterY > orcCenterY) dy = 1;

        } else {
            // GRACZ DALEKO -> LOSOWY SPACER
            roamTimer -= delta;
            if (roamTimer <= 0) {
                roamTimer = 1f + (float)Math.random() * 2f;
                roamDirX = Math.round(Math.random() * 2 - 1);
                roamDirY = Math.round(Math.random() * 2 - 1);
            }
            dx = roamDirX;
            dy = roamDirY;
            currentState = (dx == 0 && dy == 0) ? State.IDLE : State.WALKING;
        }

        // Normalizacja ruchu i obrót postaci podczas chodzenia
        if (dx != 0 || dy != 0) {
            if (Math.abs(dx) > Math.abs(dy)) {
                currentDirection = (dx < 0) ? Direction.LEFT : Direction.RIGHT;
            } else {
                currentDirection = (dy < 0) ? Direction.DOWN : Direction.UP;
            }

            float length = (float) Math.sqrt(dx * dx + dy * dy);
            dx = (dx / length) * speed * delta;
            dy = (dy / length) * speed * delta;
        }

        // --- KOLIZJE Z MAPĄ ---
        if (dx != 0) {
            x += dx;
            bounds.set(x, y, HITBOX_W, HITBOX_H);
            if (mapHandler.isColliding(bounds)) { x -= dx; roamTimer = 0; }
        }

        if (dy != 0) {
            y += dy;
            bounds.set(x, y, HITBOX_W, HITBOX_H);
            if (mapHandler.isColliding(bounds)) { y -= dy; roamTimer = 0; }
        }

        bounds.set(x, y, HITBOX_W, HITBOX_H);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion currentFrame;
        int dirIndex = getDirIndex(currentDirection);

        if (currentState == State.DYING) {
            currentFrame = deathAnimations[dirIndex].getKeyFrame(stateTime, false);
        } else if (currentState == State.ATTACKING) {
            currentFrame = attackAnimations[dirIndex].getKeyFrame(stateTime, false);
        } else if (currentState == State.WALKING) {
            currentFrame = walkAnimations[dirIndex].getKeyFrame(stateTime, true);
        } else {
            currentFrame = idleAnimations[dirIndex].getKeyFrame(stateTime, true);
        }

        batch.draw(currentFrame, x - DRAW_OFFSET_X, y - DRAW_OFFSET_Y, DRAW_SIZE, DRAW_SIZE);
    }

    public Rectangle getBounds() { return bounds; }
}
