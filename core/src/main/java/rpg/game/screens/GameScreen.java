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
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.entities.Item;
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

        // Wczytujemy mapę i tworzymy postać gracza
        mapHandler = new MapHandler(GameConfig.MAP_MAIN); // Wczytuje mainLocation.tmx
        player = new Player();

        hud = new Hud();
    }

    @Override
    public void render(float delta) {
        MapObject portal = mapHandler.getPortalAt(player.getBounds());

        // Wyjście do menu przy esc
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }

        // Aktualizacja logiki gracza
        player.update(delta, mapHandler);

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (showMessage) {
                showMessage = false;
                activeNPC = null;
            } else {
                Rectangle interactionArea = new Rectangle(player.getBounds().x - 30, player.getBounds().y - 30, 76, 76);

                // 1. NAJPIERW: Próba podniesienia miecza (jeśli quest trwa i nie mamy go jeszcze)
                if (questStarted && !hasSword) {
                    if (mapHandler.pickUpItem(interactionArea, "miecz")) {
                        hasSword = true;

                        // NOWE: Tworzymy ikonę i przedmiot
                        TextureRegion swordIcon = new TextureRegion(iconsTexture, 0, 162, 32, 32);
                        Item questSword = new Item("Stary Miecz", swordIcon, "WEAPON");

                        player.addItem(questSword); // Miecz trafia do tablicy u gracza

                        currentMessage = "Znalazles Stary Miecz!";
                        showMessage = true;
                        return;
                    }
                }

                // 2. POTEM: Sprawdzamy znaki/tabliczki
                String signText = mapHandler.getSignText(interactionArea);
                if (signText != null) {
                    currentMessage = signText;
                    isNPCMessage = false;
                    showMessage = true;
                } else {
                    // 3. NA KOŃCU: Sprawdzamy NPC (pobieramy cały obiekt)
                    rpg.game.entities.NPC npc = mapHandler.getNPCAt(interactionArea);

                    if (npc != null) {
                        activeNPC = npc;
                        isNPCMessage = true;
                        showMessage = true;

                        // Rozróżniamy zachowanie na podstawie typu zapisanego w Tiled
                        if ("dziadek".equals(npc.getType())) {
                            if (!questStarted) {
                                currentMessage = "W lesie zgubilem Stary Miecz... \nznajdz go, a bedzie Twoj! \nJa juz jestem za stary na walke...";
                                questStarted = true;
                            } else if (!hasSword) {
                                currentMessage = "Nadal go nie znalazles? \nSzukaj w lesie na zachodzie!";
                            } else {
                                currentMessage = "Widze, ze masz moj miecz.\n Uwazaj na siebie!";
                            }
                        }
                        else if ("sprzedawca".equals(npc.getType())) {
                            currentMessage = "Witaj w moim sklepie!\n Na razie nic nie mam,\n ale wroc pozniej.";
                        }
                        else if ("rybak".equals(npc.getType())) {
                            currentMessage = "Co? Pokazac ci skarby?";
                        }
                        else {
                            // Pozostali NPC po prostu mówią to, co mają wpisane w Tiled
                            currentMessage = npc.getMessage();
                        }
                    }
                }
            }
        }
        if (portal != null) {
            // 2. Pobieramy dane z obiektu w Tiled
            String nextMap = portal.getProperties().get("cel", String.class);
            if ("maps/villageLocation.tmx".equals(nextMap) && !hasSword) {
                currentMessage = "Nie mozesz isc dalej bez broni! W lesie grasuja potwory.";
                isNPCMessage = false;
                showMessage = true;}
            else{
            // Pobieramy współrzędne (używamy Float, bo Tiled tak przechowuje liczby)
            Float sx = portal.getProperties().get("spawnX", Float.class);
            Float sy = portal.getProperties().get("spawnY", Float.class);

            if (nextMap != null) {
                // 3. Zmieniamy mapę
                mapHandler.dispose();
                mapHandler = new MapHandler(nextMap);

                // 4. Jeśli w Tiled podaliśmy współrzędne, teleportujemy gracza
                if (sx != null && sy != null) {
                    player.teleport(sx, sy);
                }
            }}
        }

        // Aktualizacja kamery
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        // Rysowanie świata
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Rysujemy warstwy tła (pod graczem)
        mapHandler.renderBackground();

        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);
        game.batch.begin();
        mapHandler.drawNPCs(game.batch);
        player.draw(game.batch);
        game.batch.end();
        mapHandler.renderForeground();

        hud.draw(game.batch, player); //hud


        if (showMessage && currentMessage != null) {
            game.batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.batch.begin();

            NinePatchDrawable currentDrawer = isNPCMessage ? npcBoxDrawer : dialogBoxDrawer;
            BitmapFont currentFont = isNPCMessage ? npcFont : font;

            float boxWidth = isNPCMessage ? 350 : 600;
            float paddingY = isNPCMessage ? 170f : 250f;

            layout.setText(currentFont, currentMessage, currentFont.getColor(), boxWidth - 40, Align.center, true);
            float boxHeight = layout.height + paddingY;

            if (isNPCMessage && boxHeight < 130f) boxHeight = 130f;
            float x,y;
            if (isNPCMessage && activeNPC != null) {
                // 1. Pobieramy pozycję ze świata gry (góra głowy NPC)
                com.badlogic.gdx.math.Vector3 screenPos = new com.badlogic.gdx.math.Vector3(
                    activeNPC.getBounds().x + (activeNPC.getBounds().width / 2), // Środek X
                    activeNPC.getBounds().y + activeNPC.getBounds().height,      // Góra Y
                    0
                );

                // 2. Projektujemy współrzędne świata na piksele ekranu
                mapHandler.getCamera().project(screenPos);

                // 3. Ustawiamy dymek (x centrujemy, y dajemy nieco wyżej)
                x = screenPos.x - (boxWidth / 2f);
                y = screenPos.y + 10; // 10 pikseli nad głową
            } else {
                // Dla tabliczek zostawiamy stałą pozycję na dole ekranu
                x = (Gdx.graphics.getWidth() - boxWidth) / 2f;
                y = 80;
            }

            // Rysujemy wybrane tło
            currentDrawer.draw(game.batch, x, y, boxWidth, boxHeight);

            // Ustawiamy tekst z wybranym fontem
            layout.setText(currentFont, currentMessage, currentFont.getColor(), boxWidth - 40, Align.center, true);
            currentFont.draw(game.batch, layout, x + 20, y + (boxHeight/2f) + (layout.height/2f));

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
