package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import rpg.game.enemies.Orc;
import rpg.game.ui.shop.ShopUI;
import rpg.game.utils.GameMode;
import rpg.game.world.MapHandler;
import rpg.game.world.PortalSpawn;
import rpg.game.MyGDXGame;
import rpg.game.player.Player;
import rpg.game.utils.GameConfig;
import rpg.game.ui.Hud;
import rpg.game.ui.inventory.InventoryUI;
import rpg.game.world.PortalController;
import rpg.game.player.PlayerController;
import rpg.game.ui.dialog.DialogUI;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.ui.gameover.GameOverUI;
import rpg.game.ui.interaction.InteractionPromptUI;
import rpg.game.ui.notification.GameNotificationUI;
import rpg.game.ui.quest.QuestTrackerUI;
import rpg.game.interaction.InteractionController;
import rpg.game.renderers.GameRenderer;
import rpg.game.shop.ShopController;
import rpg.game.quest.QuestReward;
import rpg.game.quest.QuestState;
import rpg.game.save.GameSaveData;
import rpg.game.save.SaveManager;
import rpg.game.loot.GoldDropManager;
import rpg.game.enemies.OrcManager;

import java.util.Collections;
import java.util.List;

public class GameScreen implements Screen {

    private DialogUI dialogUI;
    private InteractionController interactionController;
    private GameRenderer renderer;
    private QuestState questState;
    private QuestTrackerUI questTrackerUI;
    private InteractionPromptUI interactionPromptUI;
    private GameNotificationUI notificationUI;
    private GameOverUI gameOverUI;
    private GameInputController inputController;
    private GameWorldController worldController;

    private Hud hud;
    private InventoryUI inventoryUI;
    private final MyGDXGame game;
    private MapHandler mapHandler;
    private Player player;
    private Texture shopSheet;
    private Texture iconsTexture;
    private ShopUI shopUI;
    private GameMode mode = GameMode.PLAYING;

    private OrcManager orcManager;
    private GoldDropManager goldDropManager;
    private PortalController portalController;

    private float campEntryX;
    private float campEntryY;
    private float campReturnX = 820f;
    private float campReturnY = 720f;

    public GameScreen(MyGDXGame game) {
        this(game, null);
    }

    public GameScreen(MyGDXGame game, GameSaveData saveData) {
        this.game = game;
        portalController = new PortalController(this);

        iconsTexture = new Texture("ui/#2 - Transparent Icons & Drop Shadow.png");

        shopSheet = new Texture("ui/Shop.png");
        shopUI = new ShopUI(shopSheet, iconsTexture);

        questState = new QuestState();
        player = new Player();

        goldDropManager = new GoldDropManager(iconsTexture);
        orcManager = new OrcManager(goldDropManager);

        if (saveData != null && saveData.mapPath != null) {
            SaveManager.applyTo(player, questState, saveData, iconsTexture);
            mapHandler = new MapHandler(saveData.mapPath);
        } else {
            mapHandler = new MapHandler(GameConfig.MAP_MAIN);
        }
        mapHandler.setQuestState(questState);
        questState.bindGameScreen(this);

        if (saveData != null
            && saveData.mapPath != null
            && GameConfig.isOrcCampMap(saveData.mapPath)
            && questState.isOrcCampCleared()) {
            setupClearedOrcCamp(saveData.playerX, saveData.playerY);
        }

        hud = new Hud();
        inventoryUI = new InventoryUI();
        PlayerController playerController = new PlayerController();
        dialogUI = new DialogUI();
        dialogUI.setCloseAction(this::hideMessage);
        interactionController = new InteractionController(this);
        renderer = new GameRenderer(game.batch);
        ShopController shopController = new ShopController(shopUI, hud);
        inputController = new GameInputController(this, player, hud, inventoryUI, dialogUI, shopUI, shopController);
        worldController = new GameWorldController(this, player, playerController, orcManager, goldDropManager,
            interactionController, portalController);
        questTrackerUI = new QuestTrackerUI();
        interactionPromptUI = new InteractionPromptUI();
        notificationUI = new GameNotificationUI();
        gameOverUI = new GameOverUI();
    }

    public void saveGame() {
        SaveManager.save(SaveManager.createFrom(
            player,
            questState,
            mapHandler.getCurrentMapPath()
        ));
    }

    @Override
    public void render(float delta) {
        if (inputController.handleGlobalInput()) {
            if (game.getScreen() != this) {
                return;
            }
        } else {
            if (mode == GameMode.SHOP) {
                inputController.handleShopInput();
            } else if (mode == GameMode.PLAYING) {
                worldController.update(delta);
            } else if (mode == GameMode.MESSAGE) {
                inputController.handleMessageInput();
            } else if (mode == GameMode.GAME_OVER) {
                // GameOverUI obsluguje wejscie przez wlasny Stage.
            }
        }

        List<Orc> visibleOrcs;

        if (isOrcCombatMap()) {
            visibleOrcs = orcManager.getOrcs();
        } else {
            visibleOrcs = Collections.emptyList();
        }

        String interactionHint = mode == GameMode.PLAYING
            ? interactionController.getInteractionHint(player, mapHandler)
            : null;

        renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, visibleOrcs,
            questTrackerUI, questState, interactionPromptUI, notificationUI, interactionHint, goldDropManager);

        gameOverUI.render(delta);
    }

    void showGameOver() {
        if (mode == GameMode.GAME_OVER) {
            return;
        }

        if (inventoryUI.isVisible()) {
            inventoryUI.toggleVisibility();
        }
        if (shopUI.isOpen()) {
            closeShop();
        }
        hideMessage();

        mode = GameMode.GAME_OVER;
        gameOverUI.show(this::restartAfterDeath);
    }

    private void restartAfterDeath() {
        SaveManager.deleteSave();
        game.setScreen(new GameScreen(game));
        dispose();
    }

    public void openShop() {
        // Sklep i plecak nie powinny byc otwarte jednoczesnie.
        if (inventoryUI.isVisible()) {
            inventoryUI.toggleVisibility();
        }
        shopUI.setOpen(true);
        mode = GameMode.SHOP;
        Gdx.input.setInputProcessor(null);
    }

    public void closeShop() {
        shopUI.setOpen(false);
        hideMessage();
    }

    void toggleInventory() {
        if (mode == GameMode.SHOP) return;

        inventoryUI.toggleVisibility();
        if (inventoryUI.isVisible()) {
            mode = GameMode.INVENTORY;
            inventoryUI.refresh(player);
            Gdx.input.setInputProcessor(inventoryUI.getStage());
        } else {
            mode = GameMode.PLAYING;
            Gdx.input.setInputProcessor(null);
        }
    }

    void returnToMainMenu() {
        saveGame();
        game.setScreen(new MainMenuScreen(game));
        dispose();
    }

    public void showConversation(String text, DialogOption... options) {
        dialogUI.show(text, options);
        mode = GameMode.MESSAGE;
        Gdx.input.setInputProcessor(dialogUI.getStage());
    }

    public void showNotification(String text) {
        notificationUI.show(text);
    }

    public void claimQuestReward(QuestReward reward) {
        reward.applyTo(player);
        showNotification(reward.getNotificationText());
    }

    public void removePlayerItemByName(String itemName) {
        player.getInventory().removeItemByName(itemName);
    }

    public void hideMessage() {
        dialogUI.hide();
        mode = GameMode.PLAYING;
        Gdx.input.setInputProcessor(null);
    }

    public void changeMap(String mapPath, Float spawnX, Float spawnY) {
        mapHandler.dispose();
        mapHandler = new MapHandler(mapPath);
        mapHandler.setQuestState(questState);
        if (spawnX != null && spawnY != null) {
            player.teleport(spawnX, spawnY);
            if (GameConfig.isOrcCampMap(mapPath)) {
                campEntryX = spawnX;
                campEntryY = spawnY;
            }
        }
        portalController.onMapChanged();
        hideMessage();
        goldDropManager.clear();

        if (GameConfig.isOrcCampMap(mapPath) && questState.isOrcCampCleared()) {
            setupClearedOrcCamp(spawnX, spawnY);
        }
    }

    public void changeMapAtDestinationPortal(
        String mapPath,
        String destinationPortalName,
        PortalSpawn.Mode spawnMode,
        MapObject sourcePortal
    ) {
        mapHandler.dispose();
        mapHandler = new MapHandler(mapPath);
        mapHandler.setQuestState(questState);

        float[] spawn = PortalSpawn.compute(
            mapHandler.getPortalBoundsByName(destinationPortalName),
            spawnMode
        );
        player.teleport(spawn[0], spawn[1]);

        if (spawnMode == PortalSpawn.Mode.ORC_CAMP_ENTRY) {
            campEntryX = spawn[0];
            campEntryY = spawn[1];
            setCampEntryPoint(spawn[0], spawn[1], sourcePortal);
        }

        portalController.onMapChanged();
        hideMessage();
        goldDropManager.clear();

        if (GameConfig.isOrcCampMap(mapPath) && questState.isOrcCampCleared()) {
            setupClearedOrcCamp(spawn[0], spawn[1]);
        }
    }

    private void setupClearedOrcCamp(Float spawnX, Float spawnY) {
        orcManager.enterClearedCampState();
        mapHandler.activateCampExitPortals();
    }

    public GoldDropManager getGoldDropManager() {
        return goldDropManager;
    }

    public OrcManager getOrcManager() {
        return orcManager;
    }

    public void setCampEntryPoint(Float entryX, Float entryY, MapObject enterPortal) {
        if (entryX != null && entryY != null) {
            campEntryX = entryX;
            campEntryY = entryY;
        }

        if (enterPortal instanceof RectangleMapObject rectanglePortal) {
            Rectangle portalBounds = rectanglePortal.getRectangle();
            campReturnX = portalBounds.x + portalBounds.width / 2f;
            campReturnY = portalBounds.y + portalBounds.height / 2f;
        }
    }

    public void onOrcCampCleared() {
        mapHandler.activateCampExitPortals();
        showNotification("Wszyscy wodzowie pokonani! Droga powrotna otworzyla sie.");
        questState.getQuest(rpg.game.quest.OrcCampQuest.class).onCampRaidCompleted(this);
    }

    boolean isVillageMap() {
        String currentMapPath = mapHandler.getCurrentMapPath();
        return currentMapPath != null && currentMapPath.contains("villageLocation.tmx");
    }

    boolean isOrcCombatMap() {
        String currentMapPath = mapHandler.getCurrentMapPath();
        if (currentMapPath == null) {
            return false;
        }

        return GameConfig.isOrcCombatMap(currentMapPath);
    }

    public boolean isOnOrcCampMap() {
        return GameConfig.isOrcCampMap(mapHandler.getCurrentMapPath());
    }

    MapHandler getMapHandler() {
        return mapHandler;
    }

    public Texture getIconsTexture() { return iconsTexture; }

    public QuestState getQuestState() {
        return questState;
    }

    GameMode getMode() {
        return mode;
    }

    @Override
    public void resize(int width, int height) {

        mapHandler.resize(width, height);

        if (hud != null) {
            hud.resize(width, height);
        }

        inventoryUI.resize(width, height);
        dialogUI.resize(width, height);
        gameOverUI.resize(width, height);
    }

    @Override
    public void dispose() {
        mapHandler.dispose();
        player.dispose();
        hud.dispose();
        if (shopSheet != null) shopSheet.dispose();
        if (iconsTexture != null) iconsTexture.dispose();
        shopUI.dispose();
        inventoryUI.dispose();
        dialogUI.dispose();
        questTrackerUI.dispose();
        interactionPromptUI.dispose();
        notificationUI.dispose();
        gameOverUI.dispose();
        orcManager.dispose();
    }

    // Puste metody wymagane przez interfejs Screen.
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
