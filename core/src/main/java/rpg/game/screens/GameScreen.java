package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector3;
import rpg.game.entities.Item;
import rpg.game.entities.Orc;
import rpg.game.ui.ShopUI;
import rpg.game.utils.GameMode;
import rpg.game.world.MapHandler;
import rpg.game.MyGDXGame;
import rpg.game.entities.Player;
import rpg.game.utils.GameConfig;
import rpg.game.ui.Hud;
import rpg.game.ui.InventoryUI;
import rpg.game.world.PortalController;
import rpg.game.controllers.PlayerController;
import rpg.game.ui.DialogUI;
import rpg.game.ui.DialogOption;
import rpg.game.ui.GameOverUI;
import rpg.game.ui.InteractionPromptUI;
import rpg.game.ui.QuestTrackerUI;
import rpg.game.controllers.InteractionController;
import rpg.game.renderers.GameRenderer;
import rpg.game.controllers.ShopController;
import rpg.game.utils.QuestState;
import rpg.game.save.GameSaveData;
import rpg.game.save.SaveManager;
import rpg.game.world.GoldDropManager;
import rpg.game.world.OrcManager;

import java.util.Collections;
import java.util.List;

public class GameScreen implements Screen {

    private PortalController portalController;
    private PlayerController playerController;
    private DialogUI dialogUI;
    private InteractionController interactionController;
    private GameRenderer renderer;
    private ShopController shopController;
    private QuestState questState;
    private QuestTrackerUI questTrackerUI;
    private InteractionPromptUI interactionPromptUI;
    private GameOverUI gameOverUI;

    private Hud hud;
    private InventoryUI inventoryUI;
    private final MyGDXGame game;
    private MapHandler mapHandler;
    private Player player;
    private Texture shopSheet;
    private rpg.game.entities.NPC activeNPC = null;
    private Texture iconsTexture;
    private ShopUI shopUI;
    private GameMode mode = GameMode.PLAYING;

    private OrcManager orcManager;
    private GoldDropManager goldDropManager;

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

        hud = new Hud();
        inventoryUI = new InventoryUI();
        playerController = new PlayerController();
        dialogUI = new DialogUI();
        dialogUI.setCloseAction(this::hideMessage);
        interactionController = new InteractionController(this);
        renderer = new GameRenderer(game.batch);
        shopController = new ShopController(shopUI, hud);
        questTrackerUI = new QuestTrackerUI();
        interactionPromptUI = new InteractionPromptUI();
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
        if (handleGlobalInput()) {
            if (game.getScreen() != this) {
                return;
            }
        } else {
            if (mode == GameMode.SHOP) {
                handleShopInput();
            } else if (mode == GameMode.PLAYING) {
                updateWorld(delta);
            } else if (mode == GameMode.MESSAGE) {
                handleMessageInput();
            } else if (mode == GameMode.GAME_OVER) {
                // Wejscie obslugiwane przez GameOverUI (Stage)
            }
        }

        List<Orc> visibleOrcs;

        if (isVillageMap()) {
            visibleOrcs = orcManager.getOrcs();
        } else {
            visibleOrcs = Collections.emptyList();
        }

        String interactionHint = mode == GameMode.PLAYING
            ? interactionController.getInteractionHint(player, mapHandler)
            : null;

        renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, visibleOrcs,
            questTrackerUI, questState, interactionPromptUI, interactionHint, goldDropManager);

        gameOverUI.render(delta);
    }

    private boolean handleGlobalInput() {
        if (mode == GameMode.GAME_OVER) {
            return false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {

            if (mode == GameMode.MESSAGE && dialogUI.isVisible()) {
                hideMessage();
                return true;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                if (mode == GameMode.SHOP) {
                    closeShop();
                    return true;
                } else if (mode == GameMode.INVENTORY) {
                    toggleInventory();
                    return true;
                } else if (mode == GameMode.PLAYING) {
                    saveGame();
                    game.setScreen(new MainMenuScreen(game));
                    dispose();
                    return true;
                }
            }
        }

        if (mode == GameMode.PLAYING) {
            if (useHotbarWithKeyAndMouseCombo()) {
                return true;
            }

            if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
                if (useHotbarSlotAtMouse()) {
                    return true;
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.I) && (mode == GameMode.PLAYING || mode == GameMode.INVENTORY)) {
            toggleInventory();
            return true;
        }

        return false;
    }

    private static final int[] HOTBAR_SLOT_KEYS = {
        Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3,
        Input.Keys.NUM_4, Input.Keys.NUM_5, Input.Keys.NUM_6
    };

    private void usePotionFromHotbar(int hotbarSlot) {
        player.useItem(hotbarSlot);
        inventoryUI.refresh(player);
    }

    private boolean useHotbarWithKeyAndMouseCombo() {
        boolean lmbJustPressed = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        boolean lmbHeld = Gdx.input.isButtonPressed(Input.Buttons.LEFT);

        for (int i = 0; i < HOTBAR_SLOT_KEYS.length; i++) {
            boolean keyJustPressed = Gdx.input.isKeyJustPressed(HOTBAR_SLOT_KEYS[i]);
            boolean keyHeld = Gdx.input.isKeyPressed(HOTBAR_SLOT_KEYS[i]);

            if ((lmbJustPressed && keyHeld) || (keyJustPressed && lmbHeld)) {
                usePotionFromHotbar(i);
                return true;
            }
        }
        return false;
    }

    private boolean useHotbarSlotAtMouse() {
        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        hud.getViewport().unproject(mousePos);

        for (int i = 0; i < hud.getSlotHitboxes().length; i++) {
            if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                usePotionFromHotbar(i);
                return true;
            }
        }

        return false;
    }

    private void handleShopInput() {
        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        hud.getViewport().unproject(mousePos);

        if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {

            if (shopUI.getCloseHitbox().contains(mousePos.x, mousePos.y)) {
                closeShop();
                return;
            }
            shopController.handleBuyAction(mousePos, player);
        }

        if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.RIGHT)) {
            shopController.handleSellAction(mousePos, player);
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
            closeShop();
        }
    }

    private void handleMessageInput() {
        if (dialogUI.handleKeyboardSelection()) {
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            hideMessage();
        }
    }

    private void updateWorld(float delta) {
        if (isVillageMap()) {
            playerController.update(player, delta, mapHandler, orcManager.getOrcs());
            orcManager.update(delta, player, mapHandler);
        } else {
            playerController.update(player, delta, mapHandler, Collections.emptyList());
            orcManager.clear();
            goldDropManager.clear();
        }
        // ==========================================

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            interactionController.handleInteraction(player, mapHandler);
        }

        portalController.checkPortals(player, mapHandler);

        if (player.isDead()) {
            showGameOver();
        }
    }

    private void showGameOver() {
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
        // Przed otwarciem sklepu upewniamy się, że plecak jest zamknięty
        if (inventoryUI.isVisible()) {
            inventoryUI.toggleVisibility();
        }
        shopUI.setOpen(true);
        mode = GameMode.SHOP;
        Gdx.input.setInputProcessor(null); // Sklep używa bezpośrednio Gdx.input
    }

    public void closeShop() {
        shopUI.setOpen(false);
        hideMessage();
    }

    private void toggleInventory() {
        // Jeśli sklep jest otwarty, blokujemy otwarcie plecaka
        if (mode == GameMode.SHOP) return;

        inventoryUI.toggleVisibility();
        if (inventoryUI.isVisible()) {
            mode = GameMode.INVENTORY;
            inventoryUI.refresh(player);
            // KLUCZOWE: Ustawiamy procesor, aby ClickListener w plecaku działał
            Gdx.input.setInputProcessor(inventoryUI.getStage());
        } else {
            mode = GameMode.PLAYING;
            Gdx.input.setInputProcessor(null);
        }
    }

    public void showConversation(String text, DialogOption... options) {
        dialogUI.show(text, options);
        mode = GameMode.MESSAGE;
        // KLUCZOWE: Stage musi stać się procesorem wejścia, by przyciski działały!
        Gdx.input.setInputProcessor(dialogUI.getStage());
    }

    public void hideMessage() {
        dialogUI.hide();
        mode = GameMode.PLAYING;
        // Oddajemy sterowanie do gry (null oznacza brak procesora UI, czyli wracają klawisze)
        Gdx.input.setInputProcessor(null);
    }

    public void changeMap(String mapPath, Float spawnX, Float spawnY) {
        mapHandler.dispose();
        mapHandler = new MapHandler(mapPath);
        mapHandler.setQuestState(questState);
        if (spawnX != null && spawnY != null) {
            player.teleport(spawnX, spawnY);
        }
        hideMessage();
        goldDropManager.clear();
    }

    public GoldDropManager getGoldDropManager() {
        return goldDropManager;
    }

    private boolean isVillageMap() {
        String currentMapPath = mapHandler.getCurrentMapPath();
        return currentMapPath != null && currentMapPath.contains("villageLocation.tmx");
    }

    public Texture getIconsTexture() { return iconsTexture; }
    public DialogUI getDialogUI() { return dialogUI; }
    public void setMode(GameMode mode) { this.mode = mode; }
    public QuestState getQuestState() {
        return questState;
    }

    @Override
    public void resize(int width, int height) {

        mapHandler.resize(width, height);

        // Kluczowe: Dostosowanie HUD-a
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
        gameOverUI.dispose();
        orcManager.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
