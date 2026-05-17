package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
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
import rpg.game.controllers.InteractionController;
import rpg.game.renderers.GameRenderer;
import rpg.game.controllers.ShopController;
import rpg.game.utils.QuestState;

public class GameScreen implements Screen {

    private PortalController portalController;
    private PlayerController playerController;
    private DialogUI dialogUI;
    private InteractionController interactionController;
    private GameRenderer renderer;
    private ShopController shopController;
    private QuestState questState;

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

    private java.util.List<Orc> orcList;
    private Texture orcIdleTex, orcWalkTex, orcAttackTex, orcDeathTex;
    private float spawnTimer = 0f;
    private final float SPAWN_INTERVAL = 15f; // Co ile sekund
    private final int MAX_ORCS = 10;

    public GameScreen(MyGDXGame game) {
        this.game = game;
        portalController = new rpg.game.world.PortalController(this);

        iconsTexture = new Texture("ui/#2 - Transparent Icons & Drop Shadow.png");

        shopSheet = new Texture("ui/Shop.png");
        shopUI = new ShopUI(shopSheet, iconsTexture);

        // Wczytujemy mapę i tworzymy postać gracza
        mapHandler = new MapHandler(GameConfig.MAP_MAIN); // Wczytuje mainLocation.tmx
        player = new Player();

        orcIdleTex = new Texture("graphics/characters/orc1_idle_full.png");
        orcWalkTex = new Texture("graphics/characters/orc1_walk_full.png");
        orcAttackTex = new Texture("graphics/characters/orc1_attack_full.png");
        orcDeathTex = new Texture("graphics/characters/orc1_death_full.png");
        orcList = new java.util.ArrayList<>();

        hud = new Hud();
        inventoryUI = new InventoryUI();
        playerController = new PlayerController();
        dialogUI = new DialogUI();
        dialogUI.setCloseAction(this::hideMessage);
        interactionController = new InteractionController(this);
        renderer = new GameRenderer(game.batch);
        shopController = new ShopController(shopUI, hud);
        this.questState = new QuestState();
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
        if (mapHandler.getCurrentMapPath() != null && mapHandler.getCurrentMapPath().contains("villageLocation.tmx")) {
            renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, orcList);
        } else {
            renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, new java.util.ArrayList<Orc>());
        }
        renderer.render(delta, mapHandler, player, hud, inventoryUI, shopUI, dialogUI, orcList);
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

                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_1)) { player.useItem(0); inventoryUI.refresh(player); return true; }
                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_2)) { player.useItem(1); inventoryUI.refresh(player); return true; }
                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_3)) { player.useItem(2); inventoryUI.refresh(player); return true; }
                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_4)) { player.useItem(3); inventoryUI.refresh(player); return true; }
                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_5)) { player.useItem(4); inventoryUI.refresh(player); return true; }
                if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.NUM_6)) { player.useItem(5); inventoryUI.refresh(player); return true; }

            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.I) && (mode == GameMode.PLAYING || mode == GameMode.INVENTORY)) {
            toggleInventory();
            return true;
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
        playerController.update(player, delta, mapHandler, orcList);

        if (mapHandler.getCurrentMapPath() != null && mapHandler.getCurrentMapPath().contains("villageLocation.tmx")) {

            spawnTimer += delta;

            if (spawnTimer >= SPAWN_INTERVAL && orcList.size() < MAX_ORCS) {
                float minX = 9;
                float maxX = 400f;
                float minY = 777f;
                float maxY = 1560f;

                for (int i = 0; i < 10; i++) {
                    float randomX = minX + (float)Math.random() * (maxX - minX);
                    float randomY = minY + (float)Math.random() * (maxY - minY);

                    Rectangle testBounds = new Rectangle(randomX, randomY, 32, 32);

                    if (!mapHandler.isColliding(testBounds)) {
                        orcList.add(new Orc(randomX, randomY, orcIdleTex, orcWalkTex, orcAttackTex, orcDeathTex));
                        spawnTimer = 0f;
                        break;
                    }
                }
            }

            orcList.removeIf(orc -> orc.currentState == Orc.State.DEAD);
            for (Orc orc : orcList) {
                orc.update(delta, player, mapHandler);
            }

        } else {
            if (!orcList.isEmpty()) {
                orcList.clear();
            }
            spawnTimer = SPAWN_INTERVAL;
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
        inventoryUI.dispose();
        dialogUI.dispose();
        if (orcIdleTex != null) orcIdleTex.dispose();
        if (orcWalkTex != null) orcWalkTex.dispose();
        if (orcAttackTex != null) orcAttackTex.dispose();
        if (orcDeathTex != null) orcDeathTex.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
