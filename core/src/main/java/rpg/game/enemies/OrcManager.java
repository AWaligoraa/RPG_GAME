package rpg.game.enemies;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.loot.GoldDropManager;
import rpg.game.player.Player;
import rpg.game.utils.GameConfig;
import rpg.game.world.MapHandler;

import java.util.ArrayList;
import java.util.List;

// Zarzadza orkami na mapach: spawn, update, drop zlota i stan obozu orkow.
public class OrcManager {
    private static final float FOREST_SPAWN_INTERVAL = 4f;
    private static final float CLEARED_CAMP_RESPAWN_INTERVAL = 8f;
    private static final int FOREST_MAX_ORCS = 7;
    private static final float SPAWN_AREA_RADIUS = 500f;
    private static final float MIN_PLAYER_DISTANCE = 100f;
    private static final float ORC_SPAWN_SIZE = 32f;
    private static final int MAX_SPAWN_ATTEMPTS = 20;

    private final List<Orc> orcs = new ArrayList<>();
    private final GoldDropManager goldDropManager;

    private final OrcTextures orc1Textures;
    private final OrcTextures orc2Textures;

    private float spawnTimer = 0f;
    private String activeMapPath;
    private boolean campExitUnlocked;
    private boolean campClearedEventPending;
    private boolean campRaidInProgress;
    private int campInitialOrcCount;

    public OrcManager(GoldDropManager goldDropManager) {
        this.goldDropManager = goldDropManager;
        orc1Textures = OrcTextures.loadOrc1();
        orc2Textures = OrcTextures.loadOrc2();
    }

    // Glowny update orkow na aktywnej mapie.
    public void update(float delta, Player player, MapHandler mapHandler) {
        String mapPath = mapHandler.getCurrentMapPath();
        SpawnProfile profile = getSpawnProfile(mapPath);
        if (profile == null) {
            return;
        }

        if (!mapPath.equals(activeMapPath)) {
            handleMapTransition(activeMapPath, mapPath, mapHandler, player, profile);
            activeMapPath = mapPath;
        }

        spawnTimer += delta;

        if (profile.periodicSpawn && spawnTimer >= profile.spawnInterval && orcs.size() < profile.maxOrcs) {
            spawnOrcNearPlayer(player, mapHandler);
        }

        if (GameConfig.isOrcCampMap(mapPath) && mapHandler.isOrcCampCleared()) {
            respawnInClearedCamp(player, mapHandler);
        }

        for (Orc orc : orcs) {
            orc.update(delta, player, mapHandler);
        }

        orcs.removeIf(orc -> {
            if (orc.currentState == Orc.State.DEAD) {
                int gold = orc instanceof OrcBrute
                    ? GoldDropManager.ORC_BRUTE_GOLD_AMOUNT
                    : GoldDropManager.ORC_GOLD_AMOUNT;
                goldDropManager.spawn(orc.getDropCenterX(), orc.getDropCenterY(), gold);
                return true;
            }
            return false;
        });

        tryUnlockCampExit(mapPath);
    }

    public boolean isCampExitUnlocked() {
        return campExitUnlocked;
    }

    // Zwraca jednorazowe zdarzenie ukonczenia obozu.
    public boolean consumeCampClearedEvent() {
        if (!campClearedEventPending) {
            return false;
        }
        campClearedEventPending = false;
        return true;
    }

    public List<Orc> getOrcs() {
        return orcs;
    }

    public void clear() {
        orcs.clear();
        spawnTimer = 0f;
        activeMapPath = null;
        resetCampRaidState();
    }

    public void dispose() {
        orc1Textures.dispose();
        if (!orc1Textures.sharesTexturesWith(orc2Textures)) {
            orc2Textures.dispose();
        }
    }

    private void handleMapTransition(String previousMapPath, String newMapPath, MapHandler mapHandler, Player player, SpawnProfile profile) {
        if (GameConfig.isOrcCampMap(previousMapPath) && !GameConfig.isOrcCampMap(newMapPath)) {
            resetCampRaidState();
        }

        onMapEntered(newMapPath, mapHandler, player, profile);
    }

    // Po wejsciu na mape przygotowuje odpowiedni tryb spawnu.
    private void onMapEntered(String mapPath, MapHandler mapHandler, Player player, SpawnProfile profile) {
        orcs.clear();
        spawnTimer = 0f;
        campExitUnlocked = false;
        campClearedEventPending = false;

        if (GameConfig.isOrcCampMap(mapPath)) {
            startCampRaidIfNeeded(mapHandler, player);

            // Po ukonczeniu questa oboz nadal respawnuje moby,
            // ale wyjscie jest od razu otwarte i nagroda nie odpala sie drugi raz.
            if (mapHandler.isOrcCampCleared()) {
                campExitUnlocked = true;
                campClearedEventPending = false;
            }
            return;
        }

        resetCampRaidState();
    }

    private void startCampRaidIfNeeded(MapHandler mapHandler, Player player) {
        if (campRaidInProgress) {
            return;
        }

        campRaidInProgress = true;
        populateAllSpawnAreas(mapHandler, player);
        campInitialOrcCount = orcs.size();
    }

    private void resetCampRaidState() {
        campRaidInProgress = false;
        campInitialOrcCount = 0;
        campExitUnlocked = false;
        campClearedEventPending = false;
    }

    // Po zabiciu wszystkich orkow w obozie otwieramy droge powrotna.
    private void tryUnlockCampExit(String mapPath) {
        if (!GameConfig.isOrcCampMap(mapPath) || campExitUnlocked || !campRaidInProgress) {
            return;
        }

        if (campInitialOrcCount <= 0 || !orcs.isEmpty()) {
            return;
        }

        campExitUnlocked = true;
        campClearedEventPending = true;
        spawnTimer = 0f;
    }

    // Las spawnuje orki cyklicznie, oboz wypelnia wszystkie strefy raz.
    private SpawnProfile getSpawnProfile(String mapPath) {
        if (mapPath == null) {
            return null;
        }

        if (GameConfig.isForestOrcMap(mapPath)) {
            return new SpawnProfile(FOREST_MAX_ORCS, FOREST_SPAWN_INTERVAL, true);
        }

        if (GameConfig.isOrcCampMap(mapPath)) {
            return new SpawnProfile(0, 0f, false);
        }

        return null;
    }

    // W obozie tworzymy wroga w kazdej strefie spawnu z Tiled.
    private void populateAllSpawnAreas(MapHandler mapHandler, Player player) {
        for (EnemySpawnArea spawnArea : mapHandler.getEnemySpawnAreas()) {
            trySpawnInArea(spawnArea, mapHandler, player, false);
        }
    }

    // Po ukonczeniu questa oboz moze dospawnowywac moby bez ponownego dawania nagrody.
    private void respawnInClearedCamp(Player player, MapHandler mapHandler) {
        int maxCampOrcs = Math.max(1, campInitialOrcCount);

        if (orcs.size() >= maxCampOrcs || spawnTimer < CLEARED_CAMP_RESPAWN_INTERVAL) {
            return;
        }

        List<EnemySpawnArea> spawnAreas = mapHandler.getEnemySpawnAreas();
        if (spawnAreas.isEmpty()) {
            spawnTimer = 0f;
            return;
        }

        for (int i = 0; i < MAX_SPAWN_ATTEMPTS; i++) {
            EnemySpawnArea spawnArea = spawnAreas.get(MathUtils.random(spawnAreas.size() - 1));
            if (trySpawnInArea(spawnArea, mapHandler, player, true)) {
                spawnTimer = 0f;
                return;
            }
        }

        spawnTimer = 0f;
    }

    // W lesie wybieramy tylko strefy blisko gracza.
    private void spawnOrcNearPlayer(Player player, MapHandler mapHandler) {
        List<EnemySpawnArea> nearbyAreas = getNearbySpawnAreas(player, mapHandler);
        if (nearbyAreas.isEmpty()) {
            spawnTimer = 0f;
            return;
        }

        for (int i = 0; i < MAX_SPAWN_ATTEMPTS; i++) {
            EnemySpawnArea spawnArea = nearbyAreas.get(MathUtils.random(nearbyAreas.size() - 1));
            if (trySpawnInArea(spawnArea, mapHandler, player, true)) {
                spawnTimer = 0f;
                return;
            }
        }

        spawnTimer = 0f;
    }

    // Losuje punkt wewnatrz prostokata i sprawdza kolizje oraz dystans od gracza.
    private boolean trySpawnInArea(EnemySpawnArea spawnArea, MapHandler mapHandler, Player player, boolean keepAwayFromPlayer) {
        Rectangle area = spawnArea.bounds();

        for (int i = 0; i < MAX_SPAWN_ATTEMPTS; i++) {
            float randomX = randomInside(area.x, area.width);
            float randomY = randomInside(area.y, area.height);
            Rectangle testBounds = new Rectangle(randomX, randomY, ORC_SPAWN_SIZE, ORC_SPAWN_SIZE);

            boolean farEnough = !keepAwayFromPlayer || isFarEnoughFromPlayer(player, testBounds);
            if (farEnough && !mapHandler.isColliding(testBounds)) {
                orcs.add(createOrc(randomX, randomY, spawnArea.enemyType()));
                return true;
            }
        }

        return false;
    }

    // enemyType z Tiled decyduje, czy tworzymy zwyklego orka czy OrcBrute.
    private Orc createOrc(float x, float y, String enemyType) {
        if (GameConfig.usesOrc2Skin(enemyType)) {
            return new OrcBrute(
                x, y,
                orc2Textures.idle,
                orc2Textures.walk,
                orc2Textures.attack,
                orc2Textures.death
            );
        }

        return new Orc(
            x, y,
            orc1Textures.idle,
            orc1Textures.walk,
            orc1Textures.attack,
            orc1Textures.death
        );
    }

    // Zwraca strefy spawnu w zasiegu gracza.
    private List<EnemySpawnArea> getNearbySpawnAreas(Player player, MapHandler mapHandler) {
        List<EnemySpawnArea> nearbyAreas = new ArrayList<>();

        for (EnemySpawnArea area : mapHandler.getEnemySpawnAreas()) {
            if (distanceFromPlayerToArea(player, area.bounds()) <= SPAWN_AREA_RADIUS) {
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

    private record SpawnProfile(int maxOrcs, float spawnInterval, boolean periodicSpawn) {
    }
}
