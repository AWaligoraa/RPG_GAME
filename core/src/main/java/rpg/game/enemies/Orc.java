package rpg.game.enemies;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.player.Player;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public class Orc extends Enemy {
    // Rozmiary sprite'a i hitboxa orka.
    private static final int FRAME_SIZE = 64;
    private static final float HITBOX_W = 32f;
    private static final float HITBOX_H = 32f;
    private static final float SCALE = 1.2f;
    private static final float DRAW_SIZE = FRAME_SIZE * SCALE;
    private static final float DRAW_OFFSET_X = (DRAW_SIZE - HITBOX_W) / 2f;
    private static final float DRAW_OFFSET_Y = 6f;
    private static final float AXE_REACH = 36f;

    // Animacje orka: stanie, chodzenie, atak i smierc.
    private final Animation<TextureRegion>[] idleAnimations = new Animation[4];
    private final Animation<TextureRegion>[] walkAnimations = new Animation[4];
    private final Animation<TextureRegion>[] attackAnimations = new Animation[4];
    private final Animation<TextureRegion>[] deathAnimations = new Animation[4];

    // AI orka: cooldown ataku, zasiegi i losowe chodzenie.
    private float attackCooldown = 0f;
    private float chaseRadius = 200f;
    private float attackRadius = 40f;
    private float roamTimer = 0f;
    private float roamDirX = 0f;
    private float roamDirY = 0f;
    private boolean hasDealtDamageThisAttack = false;
    private float stateTime = 0f;

    public Orc(float startX, float startY, Texture idleTex, Texture walkTex, Texture attackTex, Texture deathTex) {
        this(startX, startY, idleTex, walkTex, attackTex, deathTex, 75, 60, 14, 60f);
    }

    public Orc(
        float startX,
        float startY,
        Texture idleTex,
        Texture walkTex,
        Texture attackTex,
        Texture deathTex,
        int hp,
        int expReward,
        int attackDamage,
        float speed
    ) {
        super(startX, startY, hp, expReward, attackDamage, speed, HITBOX_W, HITBOX_H);

        loadAnimations(idleTex, idleAnimations, FRAME_SIZE, 0.15f);
        loadAnimations(walkTex, walkAnimations, FRAME_SIZE, 0.1f);
        loadAnimations(attackTex, attackAnimations, FRAME_SIZE, 0.12f);
        loadAnimations(deathTex, deathAnimations, FRAME_SIZE, 0.15f);
    }

    // Dzieli spritesheet na animacje dla czterech kierunkow.
    private void loadAnimations(Texture texture, Animation<TextureRegion>[] animations, int frameSize, float frameDuration) {
        int cols = texture.getWidth() / frameSize;
        int rows = texture.getHeight() / frameSize;
        TextureRegion[][] framesGrid = TextureRegion.split(texture, frameSize, frameSize);

        for (int direction = 0; direction < 4; direction++) {
            if (direction >= rows) {
                break;
            }

            TextureRegion[] frames = new TextureRegion[cols];
            for (int i = 0; i < cols; i++) {
                frames[i] = framesGrid[direction][i];
            }
            animations[direction] = new Animation<>(frameDuration, frames);
        }
    }

    @Override
    protected void onDamaged() {
        roamTimer = 0f;
    }

    @Override
    protected void onDeathStarted() {
        stateTime = 0f;
    }

    @Override
    public void update(float delta, Player player, MapHandler mapHandler) {
        // Glowne zachowanie: smierc, atak, gonienie gracza albo losowe chodzenie.
        stateTime += delta;

        if (attackCooldown > 0f) {
            attackCooldown -= delta;
        }

        if (currentState == State.DYING || currentState == State.DEAD) {
            int directionIndex = getDirectionIndex();
            if (currentState == State.DYING && deathAnimations[directionIndex].isAnimationFinished(stateTime)) {
                currentState = State.DEAD;
            }
            return;
        }

        if (currentState == State.ATTACKING) {
            if (continueAttack(player)) {
                return;
            }
        }

        float playerCenterX = player.getCenterX();
        float playerCenterY = player.getCenterY();
        float orcCenterX = x + HITBOX_W / 2f;
        float orcCenterY = y + HITBOX_H / 2f;
        float distance = getDistance(playerCenterX, playerCenterY, orcCenterX, orcCenterY);

        float dx = 0f;
        float dy = 0f;

        if (distance < attackRadius && attackCooldown <= 0f) {
            startAttack(playerCenterX, playerCenterY, orcCenterX, orcCenterY);
            return;
        }

        if (distance < chaseRadius) {
            currentState = State.WALKING;
            float threshold = 10f;
            float diffX = playerCenterX - orcCenterX;
            float diffY = playerCenterY - orcCenterY;

            if (Math.abs(diffX) > threshold) {
                dx = diffX < 0f ? -1f : 1f;
            }

            if (Math.abs(diffY) > threshold) {
                dy = diffY < 0f ? -1f : 1f;
            }
        } else {
            roamTimer -= delta;
            if (roamTimer <= 0f) {
                roamTimer = 1f + (float) Math.random() * 2f;
                roamDirX = Math.round(Math.random() * 2f - 1f);
                roamDirY = Math.round(Math.random() * 2f - 1f);
            }
            dx = roamDirX;
            dy = roamDirY;
            currentState = dx == 0f && dy == 0f ? State.IDLE : State.WALKING;
        }

        move(dx, dy, delta, mapHandler);
    }

    // Kontynuacja animacji ataku i zadanie obrazen w odpowiedniej klatce.
    private boolean continueAttack(Player player) {
        int directionIndex = getDirectionIndex();
        int currentFrameIndex = attackAnimations[directionIndex].getKeyFrameIndex(stateTime);

        if (currentFrameIndex == 4 && !hasDealtDamageThisAttack) {
            Rectangle axeBox = createAxeHitbox();

            if (axeBox.overlaps(player.getBounds())) {
                player.takeDamage(attackDamage);
            }

            hasDealtDamageThisAttack = true;
        }

        if (attackAnimations[directionIndex].isAnimationFinished(stateTime)) {
            currentState = State.IDLE;
            attackCooldown = 1.5f;
            return false;
        }

        return true;
    }

    // Hitbox ataku toporem zalezy od kierunku patrzenia orka.
    private Rectangle createAxeHitbox() {
        Rectangle axeBox = new Rectangle(bounds);

        switch (currentDirection) {
            case UP:
                axeBox.height += AXE_REACH;
                break;
            case DOWN:
                axeBox.y -= AXE_REACH;
                axeBox.height += AXE_REACH;
                break;
            case LEFT:
                axeBox.x -= AXE_REACH;
                axeBox.width += AXE_REACH;
                break;
            case RIGHT:
                axeBox.width += AXE_REACH;
                break;
        }

        return axeBox;
    }

    // Rozpoczyna atak i ustawia kierunek w strone gracza.
    private void startAttack(float playerCenterX, float playerCenterY, float orcCenterX, float orcCenterY) {
        currentState = State.ATTACKING;
        stateTime = 0f;
        hasDealtDamageThisAttack = false;

        if (Math.abs(playerCenterX - orcCenterX) > Math.abs(playerCenterY - orcCenterY)) {
            currentDirection = playerCenterX < orcCenterX ? Direction.LEFT : Direction.RIGHT;
        } else {
            currentDirection = playerCenterY < orcCenterY ? Direction.DOWN : Direction.UP;
        }
    }

    private float getDistance(float ax, float ay, float bx, float by) {
        float dx = ax - bx;
        float dy = ay - by;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    // Ruch orka z wykrywaniem kolizji mapy.
    private void move(float dx, float dy, float delta, MapHandler mapHandler) {
        if (dx == 0f && dy == 0f) {
            return;
        }

        if (Math.abs(dx) >= Math.abs(dy)) {
            currentDirection = dx < 0f ? Direction.LEFT : Direction.RIGHT;
        } else {
            currentDirection = dy < 0f ? Direction.DOWN : Direction.UP;
        }

        float length = (float) Math.sqrt(dx * dx + dy * dy);
        dx = (dx / length) * speed * delta;
        dy = (dy / length) * speed * delta;

        if (dx != 0f) {
            x += dx;
            bounds.set(x, y, HITBOX_W, HITBOX_H);
            if (mapHandler.isColliding(bounds)) {
                x -= dx;
                roamTimer = 0f;
            }
        }

        if (dy != 0f) {
            y += dy;
            bounds.set(x, y, HITBOX_W, HITBOX_H);
            if (mapHandler.isColliding(bounds)) {
                y -= dy;
                roamTimer = 0f;
            }
        }

        bounds.set(x, y, HITBOX_W, HITBOX_H);
    }

    @Override
    public float getHealthBarX() {
        return x + HITBOX_W / 2f - getHealthBarWidth() / 2f;
    }

    @Override
    public float getHealthBarY() {
        return y - DRAW_OFFSET_Y + DRAW_SIZE - 8f;
    }

    @Override
    public float getHealthBarWidth() {
        return 36f;
    }

    @Override
    public void draw(SpriteBatch batch) {
        // Wybor aktualnej klatki animacji na podstawie stanu.
        TextureRegion currentFrame;
        int directionIndex = getDirectionIndex();

        if (currentState == State.DYING) {
            currentFrame = deathAnimations[directionIndex].getKeyFrame(stateTime, false);
        } else if (currentState == State.ATTACKING) {
            currentFrame = attackAnimations[directionIndex].getKeyFrame(stateTime, false);
        } else if (currentState == State.WALKING) {
            currentFrame = walkAnimations[directionIndex].getKeyFrame(stateTime, true);
        } else {
            currentFrame = idleAnimations[directionIndex].getKeyFrame(stateTime, true);
        }

        batch.draw(currentFrame, x - DRAW_OFFSET_X, y - DRAW_OFFSET_Y, DRAW_SIZE, DRAW_SIZE);
    }
}
