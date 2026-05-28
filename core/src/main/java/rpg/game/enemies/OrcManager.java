package rpg.game.enemies;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.player.Player;
import rpg.game.loot.GoldDropManager;
import rpg.game.world.MapHandler;

import java.util.ArrayList;
import java.util.List;

public class OrcManager {
    private static final float SPAWN_INTERVAL = 8f;
    private static final int MAX_ORCS = 12;
    private static final String ORC_SPAWN_TYPE = "orc";
    private static final float SPAWN_AREA_RADIUS = 500f;
    private static final float MIN_PLAYER_DISTANCE = 100f;
    private static final float ORC_SPAWN_SIZE = 32f;
    private static final int MAX_SPAWN_ATTEMPTS = 20;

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
            spawnOrcNearPlayer(player, mapHandler);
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

    private void spawnOrcNearPlayer(Player player, MapHandler mapHandler) {
        List<Rectangle> nearbyAreas = getNearbySpawnAreas(player, mapHandler);
        if (nearbyAreas.isEmpty()) {
            spawnTimer = 0f;
            return;
        }

        for (int i = 0; i < MAX_SPAWN_ATTEMPTS; i++) {
            Rectangle area = nearbyAreas.get(MathUtils.random(nearbyAreas.size() - 1));
            float randomX = randomInside(area.x, area.width);
            float randomY = randomInside(area.y, area.height);
            Rectangle testBounds = new Rectangle(randomX, randomY, ORC_SPAWN_SIZE, ORC_SPAWN_SIZE);

            if (isFarEnoughFromPlayer(player, testBounds) && !mapHandler.isColliding(testBounds)) {
                orcs.add(new Orc(randomX, randomY, idleTexture, walkTexture, attackTexture, deathTexture));
                spawnTimer = 0f;
                return;
            }
        }

        spawnTimer = 0f;
    }

    private List<Rectangle> getNearbySpawnAreas(Player player, MapHandler mapHandler) {
        List<Rectangle> nearbyAreas = new ArrayList<>();
        List<Rectangle> allAreas = mapHandler.getEnemySpawnAreas(ORC_SPAWN_TYPE);

        for (Rectangle area : allAreas) {
            if (distanceFromPlayerToArea(player, area) <= SPAWN_AREA_RADIUS) {
                nearbyAreas.add(area);
            }
        }

        return nearbyAreas;
    }

    private float randomInside(float start, float size) {
        float maxOffset = Math.max(0f, size - ORC_SPAWN_SIZE);
        return start + MathUtils.random(maxOffset);
    }

    private boolean isFarEnoughFromPlayer(Player player, Rectangle spawnBounds) {
        float spawnCenterX = spawnBounds.x + spawnBounds.width / 2f;
        float spawnCenterY = spawnBounds.y + spawnBounds.height / 2f;
        float dx = spawnCenterX - player.getCenterX();
        float dy = spawnCenterY - player.getCenterY();

        return dx * dx + dy * dy >= MIN_PLAYER_DISTANCE * MIN_PLAYER_DISTANCE;
    }

    private float distanceFromPlayerToArea(Player player, Rectangle area) {
        float playerX = player.getCenterX();
        float playerY = player.getCenterY();
        float dx = Math.max(Math.max(area.x - playerX, 0f), playerX - (area.x + area.width));
        float dy = Math.max(Math.max(area.y - playerY, 0f), playerY - (area.y + area.height));

        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
