package rpg.game.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public class Player {

    public enum State { IDLE, WALKING, ATTACKING }

    // 1. WYMIARY RENDEROWANIA
    private static final int FRAME_W = 96;
    private static final int FRAME_H = 80;

    // 2. WYMIARY LOGICZNE
    private static final int LOGICAL_SIZE = 32;

    // 3. HITBOX
    private static final float HITBOX_W        = 20f;
    private static final float HITBOX_H        = 16f;
    private static final float HITBOX_OFFSET_X = (LOGICAL_SIZE - HITBOX_W) / 2f;
    private static final float HITBOX_OFFSET_Y = 2f;

    //lvl liczony wzorem lvl * 100
    private static final int EXP_PER_LEVEL = 100;
    /** Kazde 10 pkt obrony redukuje otrzymywane obrazenia o 1 (np. 40 obrony = -4 dmg). */
    private static final int ARMOR_PER_DAMAGE_REDUCTION = 10;

    // Grafika i animacje
    private Texture[] textures = new Texture[12];
    private Animation<TextureRegion>[][] animations;
    private float stateTime = 0f;

    // Stan gracza
    private float x = 1080;
    private float y = 250;
    private float speed = 360;
    private int gold = 2000;
    private int hp = 10;
    private int maxHp = 200;
    private int exp = 0;
    private int level = 1;
    private int requiredExp = calculateRequiredExp(level);

    public State currentState = State.IDLE;
    private Direction currentDirection = Direction.DOWN;

    private final Rectangle bounds = new Rectangle();
    private final Inventory inventory = new Inventory();

    public Player() {
        updateBounds();

        animations = new Animation[3][4];
        float frameDuration = 0.1f;

        // Twoje ścieżki do plików graficznych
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
        switch (dir) {
            case DOWN:  return 0;
            case UP:    return 1;
            case LEFT:  return 2;
            case RIGHT: return 3;
            default:    return 0;
        }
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

        // Blokada krawędzi mapy oparta na logicznym rozmiarze 32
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
        this.gold = savedGold;
        this.hp = Math.min(savedHp, savedMaxHp);
        this.maxHp = savedMaxHp;
        this.exp = savedExp;
        this.level = Math.max(1, savedLevel);
        this.requiredExp = calculateRequiredExp(this.level);
        this.currentState = State.IDLE;
        updateBounds();
    }

    public void setGold(int amount) {
        this.gold = Math.max(0, amount);
    }

    // Gettery centrum zwracają teraz perfekcyjny środek logicznego kafelka 32x32
    public float getCenterX() { return x + LOGICAL_SIZE / 2f; }
    public float getCenterY() { return y + LOGICAL_SIZE / 2f; }
    public Rectangle getBounds() { return bounds; }
    public float getSpeed() { return speed; }

    public void setDirection(Direction dir) { this.currentDirection = dir; }
    public Inventory getInventory() { return inventory; }

    public int getGold() { return gold; }
    public void addGold(int amount) { this.gold += amount; }
    public void removeGold(int amount) { this.gold -= amount; }

    public boolean isDead() {
        return hp <= 0;
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getExp() { return exp; }
    public int getRequiredExp() { return requiredExp; }
    public int getLevel() { return level; }

    private int calculateRequiredExp(int level) {
        return level * EXP_PER_LEVEL;
    }

    public void dispose() {
        for (Texture tex : textures) {
            if (tex != null) tex.dispose();
        }
    }

    public int getDamage() {
        Item weapon = inventory.getEquipment(Inventory.EQUIP_WEAPON);

        if (weapon != null) {
            return weapon.getValue();
        }
        return 1;
    }

    public int getTotalDefense() {
        int total = 0;
        for (int slot = 0; slot < 5; slot++) {
            if (slot == Inventory.EQUIP_WEAPON) {
                continue;
            }
            Item item = inventory.getEquipment(slot);
            if (item != null && isDefenseItem(item.getType())) {
                total += item.getValue();
            }
        }
        return total;
    }

    public int getDamageReduction() {
        return getTotalDefense() / ARMOR_PER_DAMAGE_REDUCTION;
    }

    private boolean isDefenseItem(ItemType type) {
        return type == ItemType.ARMOR
            || type == ItemType.HELMET
            || type == ItemType.BOOTS
            || type == ItemType.SHIELD;
    }

    public Direction getCurrentDirection() { return currentDirection; }

    public void takeDamage(int rawDamage) {
        if (this.hp <= 0 || rawDamage <= 0) {
            return;
        }

        int reduction = getDamageReduction();
        int actualDamage = Math.max(0, rawDamage - reduction);

        this.hp -= actualDamage;
        if (this.hp < 0) {
            this.hp = 0;
        }

        if (reduction > 0) {
            System.out.println("Otrzymales " + actualDamage + " DMG (-" + reduction + " od pancerza, obrona: "
                + getTotalDefense() + ")! HP: " + this.hp + "/" + this.maxHp);
        } else {
            System.out.println("Otrzymales " + actualDamage + " DMG! HP: " + this.hp + "/" + this.maxHp);
        }

        if (this.hp <= 0) {
            System.out.println("Zginąłeś! Gra skończona (Game Over).");
        }
    }

    public void heal(int amount) {
        if (this.hp <= 0) return;

        this.hp += amount;

        if (this.hp > this.maxHp) {
            this.hp = this.maxHp;
        }

        System.out.println("Wypito miksturę (+ " + amount + " HP)! Aktualne zdrowie: " + this.hp + "/" + this.maxHp);
    }

    public void addExp(int amount) {
        if (amount <= 0) {
            return;
        }

        this.exp += amount;

        while (this.exp >= this.requiredExp) {
            this.exp -= this.requiredExp;
            this.level++;
            this.requiredExp = calculateRequiredExp(this.level);
            System.out.println("Level up! Aktualny poziom: " + this.level);
        }

        System.out.println("Zdobyto +" + amount + " EXP! Aktualne doswiadczenie: " + this.exp + "/" + this.requiredExp);
    }

    public void useItem(int inventorySlotIndex) {
        if (this.hp <= 0) return; // Martwy nie pije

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

        System.out.println("Tego przedmiotu nie da się użyć z poziomu paska.");
    }
}
