package rpg.game.enemies;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.player.Player;
import rpg.game.utils.Direction;
import rpg.game.world.MapHandler;

public abstract class Enemy {
    // Wspolne stany kazdego przeciwnika.
    public enum State { IDLE, WALKING, ATTACKING, DYING, DEAD }

    public State currentState = State.IDLE;

    // Wspolne dane przeciwnika: pozycja, statystyki i hitbox.
    protected Direction currentDirection = Direction.DOWN;
    protected float x;
    protected float y;
    protected int hp;
    protected int expReward;
    protected int attackDamage;
    protected float speed;
    protected Rectangle bounds;

    protected Enemy(
        float x,
        float y,
        int hp,
        int expReward,
        int attackDamage,
        float speed,
        float hitboxWidth,
        float hitboxHeight
    ) {
        this.x = x;
        this.y = y;
        this.hp = hp;
        this.expReward = expReward;
        this.attackDamage = attackDamage;
        this.speed = speed;
        this.bounds = new Rectangle(x, y, hitboxWidth, hitboxHeight);
    }

    // Wspolna logika otrzymywania obrazen i przejscia w stan smierci.
    public void takeDamage(int damage, Player player) {
        if (currentState == State.DYING || currentState == State.DEAD) {
            return;
        }

        hp -= damage;

        if (hp <= 0) {
            currentState = State.DYING;
            player.addExp(expReward);
            onDeathStarted();
            return;
        }

        onDamaged();
    }

    // Hook dla konkretnego przeciwnika, np. ork resetuje losowy ruch po trafieniu.
    protected void onDamaged() {
    }

    // Hook dla konkretnego przeciwnika, np. reset czasu animacji smierci.
    protected void onDeathStarted() {
    }

    // Zamiana kierunku na indeks animacji.
    protected int getDirectionIndex() {
        return switch (currentDirection) {
            case DOWN -> 0;
            case UP -> 1;
            case LEFT -> 2;
            case RIGHT -> 3;
        };
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public float getDropCenterX() {
        return x + bounds.width / 2f;
    }

    public float getDropCenterY() {
        return y + bounds.height / 2f;
    }

    // Konkretne typy przeciwnikow musza same okreslic AI i rysowanie.
    public abstract void update(float delta, Player player, MapHandler mapHandler);

    public abstract void draw(SpriteBatch batch);
}
