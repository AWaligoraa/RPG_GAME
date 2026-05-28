package rpg.game.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.items.Inventory;
import rpg.game.items.Item;
import rpg.game.items.ItemType;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public class Player {

    public enum State { IDLE, WALKING, ATTACKING }

    // Rozmiary klatek animacji gracza.
    private static final int FRAME_W = 96;
    private static final int FRAME_H = 80;

    // Logiczny rozmiar postaci na mapie.
    private static final int LOGICAL_SIZE = 32;

    // Hitbox kolizji gracza.
    private static final float HITBOX_W        = 20f;
    private static final float HITBOX_H        = 16f;
    private static final float HITBOX_OFFSET_X = (LOGICAL_SIZE - HITBOX_W) / 2f;
    private static final float HITBOX_OFFSET_Y = 2f;

    // Grafika i animacje gracza.
    private Texture[] textures = new Texture[12];
    private Animation<TextureRegion>[][] animations;
    private float stateTime = 0f;

    // Aktualny stan gracza i jego pozycja.
    private float x = 1080;
    private float y = 250;
    private float speed = 360;

    public State currentState = State.IDLE;
    private Direction currentDirection = Direction.DOWN;

    private final Rectangle bounds = new Rectangle();
    private final Inventory inventory = new Inventory();
    private final PlayerStats stats = new PlayerStats();
    private final PlayerCombat combat = new PlayerCombat();

    public Player() {
        updateBounds();

        animations = new Animation[3][4];
        float frameDuration = 0.1f;

        // Sciezki do spritesheetow gracza.
        String[] idlePaths = {
            "graphics/characters/idle_down.png", "graphics/characters/idle_up.png", "graphics/characters/idle_left.png", "graphics/characters/idle_right.png"
        };
        String[] walkPaths = {
            "graphics/characters/run_down.png", "graphics/characters/run_up.png", "graphics/characters/run_left.png", "graphics/characters/run_right.png"
        };
        String[] attackPaths = {
            "graphics/characters/attack1_down.png", "graphics/characters/attack1_up.png", "graphics/characters/attack1_left.png", "graphics/characters/attack1_right.png"
        };

        int texIndex = 0;
        for (int dir = 0; dir < 4; dir++) {
            animations[0][dir] = loadAnimation(idlePaths[dir], 8, frameDuration, texIndex++);
            animations[1][dir] = loadAnimation(walkPaths[dir], 8, frameDuration, texIndex++);
            animations[2][dir] = loadAnimation(attackPaths[dir], 8, frameDuration, texIndex++);
        }
    }

    private Animation<TextureRegion> loadAnimation(String filePath, int frameCount, float duration, int texIndex) {
        Texture texture = new Texture(Gdx.files.internal(filePath));
        textures[texIndex] = texture;

        TextureRegion[][] tmp = TextureRegion.split(texture, FRAME_W, FRAME_H);
        TextureRegion[] frames = new TextureRegion[frameCount];

        for (int i = 0; i < frameCount; i++) {
            frames[i] = tmp[0][i];
        }
        return new Animation<>(duration, frames);
    }

    private int getDirIndex(Direction dir) {
        return switch (dir) {
            case DOWN -> 0;
            case UP -> 1;
            case LEFT -> 2;
            case RIGHT -> 3;
        };
    }

    public void move(float dx, float dy, MapHandler mapHandler) {
        if (currentState == State.ATTACKING) return;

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

        // Blokada wyjscia poza krawedzie mapy.
        x = Math.max(0, Math.min(x, mapHandler.getMapWidth()  - LOGICAL_SIZE));
        y = Math.max(0, Math.min(y, mapHandler.getMapHeight() - LOGICAL_SIZE));
        updateBounds();
    }

    private void updateBounds() {
        bounds.set(x + HITBOX_OFFSET_X, y + HITBOX_OFFSET_Y, HITBOX_W, HITBOX_H);
    }

    public void draw(SpriteBatch batch) {
        int actionIndex = 0;
        if (currentState == State.WALKING) actionIndex = 1;
        else if (currentState == State.ATTACKING) actionIndex = 2;

        int dirIndex = getDirIndex(currentDirection);

        boolean looping = (currentState != State.ATTACKING);
        TextureRegion currentFrame = animations[actionIndex][dirIndex].getKeyFrame(stateTime, looping);

        float drawX = x - 32f;
        float drawY = y - 23f;

        batch.draw(currentFrame, Math.round(drawX), Math.round(drawY), FRAME_W, FRAME_H);
    }

    public void updateAnimationTime(float delta) {
        stateTime += delta;

        if (currentState == State.ATTACKING) {
            int dirIndex = getDirIndex(currentDirection);
            if (animations[2][dirIndex].isAnimationFinished(stateTime)) {
                currentState = State.IDLE;
            }
        }
    }

    public void setMoving(boolean moving) {
        if (currentState == State.ATTACKING) return;
        this.currentState = moving ? State.WALKING : State.IDLE;
    }

    public void attack() {
        if (currentState != State.ATTACKING) {
            currentState = State.ATTACKING;
            stateTime = 0f;
        }
    }

    public void teleport(float newX, float newY) {
        this.x = newX;
        this.y = newY;
        updateBounds();
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void applySaveState(float savedX, float savedY, int savedGold, int savedHp, int savedMaxHp,
                               int savedExp, int savedLevel) {
        this.x = savedX;
        this.y = savedY;
        stats.applySaveState(savedGold, savedHp, savedMaxHp, savedExp, savedLevel);
        this.currentState = State.IDLE;
        updateBounds();
    }

    // Srodek logicznego kafelka gracza.
    public float getCenterX() { return x + LOGICAL_SIZE / 2f; }
    public float getCenterY() { return y + LOGICAL_SIZE / 2f; }
    public Rectangle getBounds() { return bounds; }
    public float getSpeed() { return speed; }

    public void setDirection(Direction dir) { this.currentDirection = dir; }
    public Inventory getInventory() { return inventory; }


    public boolean isDead() {
        return stats.isDead();
    }

    public int getHp() { return stats.getHp(); }
    public int getMaxHp() { return stats.getMaxHp(); }
    public int getExp() { return stats.getExp(); }
    public int getRequiredExp() { return stats.getRequiredExp(); }
    public int getLevel() { return stats.getLevel(); }
    public int getGold() { return stats.getGold(); }
    public void addGold(int amount) { stats.addGold(amount); }
    public void removeGold(int amount) { stats.removeGold(amount); }

    public PlayerStats getStats() { return stats; }

    public void dispose() {
        for (Texture tex : textures) {
            if (tex != null) tex.dispose();
        }
    }

    public int getDamage() {
        refreshCombatStats();
        return stats.getDamage();
    }

    public int getTotalDefense() {
        refreshCombatStats();
        return stats.getArmor();
    }

    public int getDamageReduction() {
        refreshCombatStats();
        return stats.getDamageReduction();
    }

    public Direction getCurrentDirection() { return currentDirection; }

    public void takeDamage(int rawDamage) {
        refreshCombatStats();
        combat.receiveDamage(stats, rawDamage);
    }

    public void heal(int amount) {
        stats.heal(amount);
    }

    public void addExp(int amount) {
        if (amount <= 0) {
            return;
        }

        int levelBefore = getLevel();
        stats.addExp(amount);

        if (getLevel() > levelBefore) {
            return;
        }
    }

    public void useItem(int inventorySlotIndex) {
        if (isDead()) return;

        Item item = this.getInventory().getItem(inventorySlotIndex);
        if (item == null) return;

        if (item.getType() == ItemType.HP_POTION) {
            this.heal(item.getValue());
            this.getInventory().removeItem(inventorySlotIndex);
            return;
        }

        if (item.getType() == ItemType.EXP_POTION) {
            this.addExp(item.getValue());
            this.getInventory().removeItem(inventorySlotIndex);
            return;
        }

    }

    public boolean consumeLevelUpNotification() {
        return stats.consumeLevelUpNotification();
    }

    private void refreshCombatStats() {
        combat.refreshCombatStats(stats, inventory);
    }
}
