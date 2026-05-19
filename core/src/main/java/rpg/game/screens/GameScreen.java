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
import rpg.game.ui.QuestTrackerUI;
import rpg.game.controllers.InteractionController;
import rpg.game.renderers.GameRenderer;
import rpg.game.controllers.ShopController;
import rpg.game.utils.QuestState;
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

    public GameScreen(MyGDXGame game) {
        this.game = game;
        portalController = new rpg.game.world.PortalController(this);

        iconsTexture = new Texture("ui/#2 - Transparent Icons & Drop Shadow.png");

        shopSheet = new Texture("ui/Shop.png");
        shopUI = new ShopUI(shopSheet, iconsTexture);

        // Wczytujemy mapę i tworzymy postać gracza
        mapHandler = new MapHandler(GameConfig.MAP_MAIN); // Wczytuje mainLocation.tmx
        player = new Player();

        orcManager = new OrcManager();

        hud = new Hud();
        inventoryUI = new InventoryUI();
        playerController = new PlayerController();
        dialogUI = new DialogUI();
        dialogUI.setCloseAction(this::hideMessage);
        interactionController = new InteractionController(this);
        renderer = new GameRenderer(game.batch);
        shopController = new ShopController(shopUI, hud);
        this.questState = new QuestState();
        questTrackerUI = new QuestTrackerUI();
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
            }
        }

        List<Orc> visibleOrcs;

        if (isVillageMap()) {
            visibleOrcs = orcManager.getOrcs();
        } else {
            visibleOrcs = Collections.emptyList();
        }

        renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, visibleOrcs, questTrackerUI, questState);
    }

    private boolean handleGlobalInput() {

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
                    game.setScreen(new MainMenuScreen(game));
                    dispose();
                    return true;
                }
            }
        }

        if (mode == GameMode.PLAYING) {

            if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
                if (useHotbarSlotAtMouse()) {
                    return true;
                }
            }

            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_1)) { usePotionFromHotbar(0); return true; }
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_2)) { usePotionFromHotbar(1); return true; }
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_3)) { usePotionFromHotbar(2); return true; }
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_4)) { usePotionFromHotbar(3); return true; }
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_5)) { usePotionFromHotbar(4); return true; }
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_6)) { usePotionFromHotbar(5); return true; }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.I) && (mode == GameMode.PLAYING || mode == GameMode.INVENTORY)) {
            toggleInventory();
            return true;
        }

        return false;
    }

    private void usePotionFromHotbar(int hotbarSlot) {
        player.useItem(hotbarSlot);
        inventoryUI.refresh(player);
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
            shopController.handleSellAction(mousePos, player, inventoryUI);
        }

        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.E)) {
            closeShop();
        }
    }

    private void handleMessageInput() {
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
        }
        // ==========================================

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            interactionController.handleInteraction(player, mapHandler);
        }

        portalController.checkPortals(player, mapHandler);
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
        if (spawnX != null && spawnY != null) {
            player.teleport(spawnX, spawnY);
        }
        hideMessage();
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
        orcManager.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
