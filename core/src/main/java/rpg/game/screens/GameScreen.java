package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.entities.Item;
import rpg.game.ui.ShopUI;
import rpg.game.world.MapHandler;
import rpg.game.MyGDXGame;
import rpg.game.entities.Player;
import rpg.game.utils.GameConfig;
import com.badlogic.gdx.maps.MapObject;
import rpg.game.ui.Hud;

public class GameScreen implements Screen {
    private Hud hud;
    private final MyGDXGame game;
    private MapHandler mapHandler;
    private Player player;
    private String currentMessage = null;
    private boolean showMessage = false;
    private NinePatchDrawable dialogBoxDrawer;
    private NinePatchDrawable npcBoxDrawer;
    private BitmapFont font;
    private BitmapFont npcFont;
    private boolean isNPCMessage = false;
    private Texture rawDialogTexture;
    private com.badlogic.gdx.graphics.g2d.GlyphLayout layout;
    private boolean questStarted = false; // Czy gracz rozmawiał z dziadkiem?
    private boolean hasSword = false;    // Czy gracz podniósł miecz?
    private rpg.game.entities.NPC activeNPC = null;
    private Texture iconsTexture;
    private ShopUI shopUI;


    public GameScreen(MyGDXGame game) {
        this.game = game;

        rawDialogTexture = new Texture("graphics/ui/textboxwood.png");
        NinePatch ninePatch = new NinePatch(rawDialogTexture, 20, 20, 20, 20);
        dialogBoxDrawer = new NinePatchDrawable(ninePatch);
        font = new BitmapFont();
        font.getData().setScale(1.8f);

        Texture npcTex = new Texture("graphics/ui/—Pngtree—pixel speech bubble_8533530.png");
        npcBoxDrawer = new NinePatchDrawable(new NinePatch(npcTex, 15, 15, 15, 15));
        npcFont = new BitmapFont();
        npcFont.getData().setScale(1.1f);
        npcFont.setColor(com.badlogic.gdx.graphics.Color.BLACK);

        layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);

        iconsTexture = new Texture("ui/#2 - Transparent Icons & Drop Shadow.png");

        Texture shopSheet = new Texture("ui/shop.png");
        shopUI = new ShopUI(shopSheet, iconsTexture);

        // Wczytujemy mapę i tworzymy postać gracza
        mapHandler = new MapHandler(GameConfig.MAP_MAIN); // Wczytuje mainLocation.tmx
        player = new Player();

        hud = new Hud();
    }

    @Override
    public void render(float delta) {
        // 1. Podstawowa logika systemowa (Portale i wyjście)
        MapObject portal = mapHandler.getPortalAt(player.getBounds());
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && !shopUI.isOpen()) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }

        // 2. LOGIKA INTERFEJSU SKLEPU (Gdy okno jest otwarte)
        if (shopUI.isOpen()) {
            // Obsługa kupowania myszką
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                com.badlogic.gdx.math.Vector3 mousePos = new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                hud.getViewport().unproject(mousePos); // Przeliczamy współrzędne myszy na UI
                shopUI.handlePurchase(mousePos, player); // Metoda sprawdzająca hitboxy i złoto
            }
            if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
                Vector3 mPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                hud.getViewport().unproject(mPos);

                Rectangle[] huds = hud.getSlotHitboxes();
                for (int i = 0; i < 6; i++) {
                    if (huds[i].contains(mPos.x, mPos.y)) {
                        Item itemToSell = player.getInventory()[i];
                        if (itemToSell != null) {
                            // Sprzedajemy za połowę ceny zakupu
                            int refund = itemToSell.price / 2;
                            player.addGold(refund);
                            player.removeItem(i);
                            System.out.println("Sprzedano: " + itemToSell.name + " za " + refund + " G");
                        }
                    }
                }
            }
            // Zamykanie sklepu klawiszem E lub ESC
            if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                shopUI.setOpen(false);
                showMessage = false; // Ukrywamy wiadomość powitalną sprzedawcy
            }
        }
        // 3. LOGIKA ŚWIATA GRY (Działa tylko, gdy sklep jest zamknięty)
        else {
            player.update(delta, mapHandler); // Ruch i kolizje

            if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                if (showMessage) {
                    showMessage = false;
                    activeNPC = null;
                } else {
                    Rectangle interactionArea = new Rectangle(player.getBounds().x - 30, player.getBounds().y - 30, 76, 76);

                    // Quest z mieczem
                    if (questStarted && !hasSword) {
                        if (mapHandler.pickUpItem(interactionArea, "miecz")) {
                            hasSword = true;
                            TextureRegion swordIcon = new TextureRegion(iconsTexture, 0, 162, 32, 32); // Ikona miecza
                            player.addItem(new Item("Stary Miecz", swordIcon, "WEAPON", 0));
                            currentMessage = "Znalazles Stary Miecz!";
                            showMessage = true;
                            return;
                        }
                    }

                    // Sprawdzanie znaków lub NPC
                    String signText = mapHandler.getSignText(interactionArea);
                    if (signText != null) {
                        currentMessage = signText;
                        isNPCMessage = false;
                        showMessage = true;
                    } else {
                        rpg.game.entities.NPC npc = mapHandler.getNPCAt(interactionArea);
                        if (npc != null) {
                            activeNPC = npc;
                            isNPCMessage = true;
                            showMessage = true;

                            if ("sprzedawca".equals(npc.getType())) {
                                currentMessage = "Witaj w moim sklepie! ";
                                shopUI.setOpen(true); // Otwieramy okno sklepu
                            } else if ("dziadek".equals(npc.getType())) {
                                // Logika dziadka
                                if (!questStarted) {
                                    currentMessage = "W lesie zgubilem Stary Miecz... \nznajdz go, a bedzie Twoj!";
                                    questStarted = true;
                                } else if (!hasSword) {
                                    currentMessage = "Nadal go nie znalazles? Szukaj na zachodzie!";
                                } else {
                                    currentMessage = "Widze, ze masz moj miecz. Uwazaj na siebie!";
                                }
                            } else {
                                currentMessage = npc.getMessage();
                            }
                        }
                    }
                }
            }
        }

        // 4. Logika Portali (Zmiana mapy)
        if (portal != null) {
            String nextMap = portal.getProperties().get("cel", String.class);
            if ("maps/villageLocation.tmx".equals(nextMap) && !hasSword) {
                currentMessage = "Nie mozesz isc dalej bez broni!";
                isNPCMessage = false;
                showMessage = true;
            } else if (nextMap != null) {
                Float sx = portal.getProperties().get("spawnX", Float.class);
                Float sy = portal.getProperties().get("spawnY", Float.class);
                mapHandler.dispose();
                mapHandler = new MapHandler(nextMap);
                if (sx != null && sy != null) player.teleport(sx, sy);
            }
        }

        // 5. RENDERING ŚWIATA (Mapa i Postacie)
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        mapHandler.renderBackground();

        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);
        game.batch.begin();
        mapHandler.drawNPCs(game.batch);
        player.draw(game.batch);
        game.batch.end();
        mapHandler.renderForeground();

        // 6. RENDERING INTERFEJSU (Zawsze na wierzchu)
        hud.draw(game.batch, player);

        // Rysowanie okna sklepu (Gdy otwarte)
        if (shopUI.isOpen()) {
            game.batch.setProjectionMatrix(hud.getViewport().getCamera().combined); // Używamy kamery UI
            game.batch.begin();
            // Centrowanie sklepu na ekranie
            float shopX = (hud.getViewport().getWorldWidth() - 400) / 2f;
            float shopY = (hud.getViewport().getWorldHeight() - 520) / 2f;
            shopUI.draw(game.batch, shopX, shopY);
            game.batch.end();
        }

        // Rysowanie dymków dialogowych
        if (showMessage && currentMessage != null) {
            game.batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.batch.begin();
            NinePatchDrawable currentDrawer = isNPCMessage ? npcBoxDrawer : dialogBoxDrawer;
            BitmapFont currentFont = isNPCMessage ? npcFont : font;

            float boxWidth = isNPCMessage ? 350 : 600;
            layout.setText(currentFont, currentMessage, currentFont.getColor(), boxWidth - 40, Align.center, true);
            float boxHeight = Math.max(layout.height + (isNPCMessage ? 170f : 250f), 130f);

            float x, y;
            if (isNPCMessage && activeNPC != null) {
                com.badlogic.gdx.math.Vector3 screenPos = new com.badlogic.gdx.math.Vector3(activeNPC.getBounds().x + 16, activeNPC.getBounds().y + 32, 0);
                mapHandler.getCamera().project(screenPos);
                x = screenPos.x - (boxWidth / 2f);
                y = screenPos.y + 10;
            } else {
                x = (Gdx.graphics.getWidth() - boxWidth) / 2f;
                y = 80;
            }

            currentDrawer.draw(game.batch, x, y, boxWidth, boxHeight);
            currentFont.draw(game.batch, layout, x + 20, y + (boxHeight / 2f) + (layout.height / 2f));
            game.batch.end();
        }
    }

    @Override
    public void resize(int width, int height) {
        // Dostosowanie kamery do rozmiaru okna
        // Dostosowanie kamery mapy
        mapHandler.resize(width, height);

        // Kluczowe: Dostosowanie HUD-a
        if (hud != null) {
            hud.resize(width, height);
        }
    }

    @Override
    public void dispose() {
        mapHandler.dispose();
        player.dispose();
        hud.dispose();
        font.dispose();
        if (rawDialogTexture != null) rawDialogTexture.dispose();
        if (iconsTexture != null) iconsTexture.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
