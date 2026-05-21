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

    // ROZMIARY I SKALOWANIE
    private static final int FRAME_SIZE = 64;   // Twoja klatka to idealny kwadrat 64x64
    private static final float HITBOX_W = 32f;  // Hitbox szerokość (żeby mieścił się między drzewami)
    private static final float HITBOX_H = 32f;  // Hitbox wysokość

    private static final float SCALE = 1.2f;
    private static final float DRAW_SIZE = FRAME_SIZE * SCALE;

    private static final float DRAW_OFFSET_X = (DRAW_SIZE - HITBOX_W) / 2f;
    private static final float DRAW_OFFSET_Y = 6f;
    private static final int EXP_REWARD = 25;
    private static final int ATTACK_DAMAGE = 12;

    private float x, y;
    private int hp = 50;

    private float attackCooldown = 0f;

    // Zmienne AI (Sztuczna Inteligencja)
    private float speed = 60f;
    private float chaseRadius = 200f;
    private float attackRadius = 40f;
    private float roamTimer = 0f;
    private float roamDirX = 0f, roamDirY = 0f;
    private boolean hasDealtDamageThisAttack = false;
    private static final float AXE_REACH = 36f;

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

        loadAnimations(idleTex, idleAnimations, FRAME_SIZE, 0.15f);
        loadAnimations(walkTex, walkAnimations, FRAME_SIZE, 0.1f);
        loadAnimations(attackTex, attackAnimations, FRAME_SIZE, 0.12f);
        loadAnimations(deathTex, deathAnimations, FRAME_SIZE, 0.15f);
    }

    private void loadAnimations(Texture tex, Animation<TextureRegion>[] animArray, int frameSize, float frameDuration) {
        int cols = tex.getWidth() / frameSize;
        int rows = tex.getHeight() / frameSize;
        TextureRegion[][] tmp = TextureRegion.split(tex, frameSize, frameSize);

        for (int dir = 0; dir < 4; dir++) {
            if (dir >= rows) break;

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
            player.addExp(EXP_REWARD);
        } else {
            roamTimer = 0;
        }
    }

    public void update(float delta, Player player, MapHandler mapHandler) {
        stateTime += delta;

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

            int currentFrameIndex = attackAnimations[dirIndex].getKeyFrameIndex(stateTime);

            if (currentFrameIndex == 4 && !hasDealtDamageThisAttack) {

                Rectangle orcAxeBox = new Rectangle(bounds);

                switch (currentDirection) {
                    case UP:
                        orcAxeBox.height += AXE_REACH;
                        break;
                    case DOWN:
                        orcAxeBox.y -= AXE_REACH;
                        orcAxeBox.height += AXE_REACH;
                        break;
                    case LEFT:
                        orcAxeBox.x -= AXE_REACH;
                        orcAxeBox.width += AXE_REACH;
                        break;
                    case RIGHT:
                        orcAxeBox.width += AXE_REACH;
                        break;
                }

                if (orcAxeBox.overlaps(player.getBounds())) {
                    player.takeDamage(ATTACK_DAMAGE);
                    System.out.println("Ork trafil Cie toporem! (Brak uniku)");
                } else {
                    // Komunikat o udanym uniku:
                    System.out.println("Ork chybił! (Zrobiłeś unik)");
                }

                hasDealtDamageThisAttack = true;
            }

            // 3. Koniec animacji
            if (attackAnimations[dirIndex].isAnimationFinished(stateTime)) {
                currentState = State.IDLE;
                attackCooldown = 1.5f;
            } else {
                return;
            }
        }

        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();
        float orcCenterX = x + HITBOX_W / 2f;
        float orcCenterY = y + HITBOX_H / 2f;

        float distance = (float) Math.sqrt(Math.pow(playerCenterX - orcCenterX, 2) + Math.pow(playerCenterY - orcCenterY, 2));

        float dx = 0, dy = 0;

        if (distance < attackRadius && attackCooldown <= 0) {
            currentState = State.ATTACKING;
            stateTime = 0f;
            hasDealtDamageThisAttack = false;

            // Ustawienie kierunku ataku na podstawie pozycji gracza
            if (Math.abs(playerCenterX - orcCenterX) > Math.abs(playerCenterY - orcCenterY)) {
                currentDirection = (playerCenterX < orcCenterX) ? Direction.LEFT : Direction.RIGHT;
            } else {
                currentDirection = (playerCenterY < orcCenterY) ? Direction.DOWN : Direction.UP;
            }
            return;

        } else if (distance < chaseRadius) {
            currentState = State.WALKING;

            float threshold = 10f;

            // Obliczamy różnicę pozycji
            float diffX = playerCenterX - orcCenterX;
            float diffY = playerCenterY - orcCenterY;

            // Decydujemy o ruchu X
            if (Math.abs(diffX) > threshold) {
                dx = (diffX < 0) ? -1 : 1;
            }

            // Decydujemy o ruchu Y
            if (Math.abs(diffY) > threshold) {
                dy = (diffY < 0) ? -1 : 1;
            }

        } else {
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

        if (dx != 0 || dy != 0) {


            if (Math.abs(dx) >= Math.abs(dy)) {
                currentDirection = (dx < 0) ? Direction.LEFT : Direction.RIGHT;
            } else {
                currentDirection = (dy < 0) ? Direction.DOWN : Direction.UP;
            }

            float length = (float) Math.sqrt(dx * dx + dy * dy);
            dx = (dx / length) * speed * delta;
            dy = (dy / length) * speed * delta;
        }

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

    public float getDropCenterX() {
        return x + HITBOX_W / 2f;
    }

    public float getDropCenterY() {
        return y + HITBOX_H / 2f;
    }
}
