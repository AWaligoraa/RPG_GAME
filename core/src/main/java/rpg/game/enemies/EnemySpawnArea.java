package rpg.game.enemies;

import com.badlogic.gdx.math.Rectangle;

// Strefa spawnu z Tiled: prostokat + typ wroga (enemyType).
public record EnemySpawnArea(Rectangle bounds, String enemyType) {
}
