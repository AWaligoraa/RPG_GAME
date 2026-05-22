package rpg.game.world;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.entities.Orc;
import rpg.game.entities.Player;

import java.util.ArrayList;
import java.util.List;

public class OrcManager {
    private static final float SPAWN_INTERVAL = 15f;
    private static final int MAX_ORCS = 10;
    private static final float SPAWN_MIN_X = 9f;
    private static final float SPAWN_MAX_X = 400f;
    private static final float SPAWN_MIN_Y = 777f;
    private static final float SPAWN_MAX_Y = 1560f;
    private static final int MAX_SPAWN_ATTEMPTS = 10;

    private final List<Orc> orcs = new ArrayList<>();
    private final GoldDropManager goldDropManager;
    private final Texture idleTexture;
    private final Texture walkTexture;
    private final Texture attackTexture;
    private final Texture deathTexture;

    private float spawnTimer = 0f;

    public OrcManager(GoldDropManager goldDropManager) {
        this.goldDropManager = goldDropManager;
        idleTexture = new Texture("graphics/characters/orc1_idle_full.png");
        walkTexture = new Texture("graphics/characters/orc1_walk_full.png");
        attackTexture = new Texture("graphics/characters/orc1_attack_full.png");
        deathTexture = new Texture("graphics/characters/orc1_death_full.png");
    }

    public void update(float delta, Player player, MapHandler mapHandler) {
        spawnTimer += delta;

        if (spawnTimer >= SPAWN_INTERVAL && orcs.size() < MAX_ORCS) {
            spawnOrc(mapHandler);
        }

        for (Orc orc : orcs) {
            orc.update(delta, player, mapHandler);
        }

        orcs.removeIf(orc -> {
            if (orc.currentState == Orc.State.DEAD) {
                goldDropManager.spawn(orc.getDropCenterX(), orc.getDropCenterY(), GoldDropManager.ORC_GOLD_AMOUNT);
                return true;
            }
            return false;
        });
    }

    public List<Orc> getOrcs() {
        return orcs;
    }

    public void clear() {
        if (!orcs.isEmpty()) {
            orcs.clear();
        }

        spawnTimer = SPAWN_INTERVAL;
    }

    public void dispose() {
        idleTexture.dispose();
        walkTexture.dispose();
        attackTexture.dispose();
        deathTexture.dispose();
    }

    private void spawnOrc(MapHandler mapHandler) {
        for (int i = 0; i < MAX_SPAWN_ATTEMPTS; i++) {
            float randomX = SPAWN_MIN_X + (float) Math.random() * (SPAWN_MAX_X - SPAWN_MIN_X);
            float randomY = SPAWN_MIN_Y + (float) Math.random() * (SPAWN_MAX_Y - SPAWN_MIN_Y);
            Rectangle testBounds = new Rectangle(randomX, randomY, 32, 32);

            if (!mapHandler.isColliding(testBounds)) {
                orcs.add(new Orc(randomX, randomY, idleTexture, walkTexture, attackTexture, deathTexture));
                spawnTimer = 0f;
                return;
            }
        }
    }
}
