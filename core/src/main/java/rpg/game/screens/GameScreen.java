package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.world.MapHandler;
import rpg.game.MyGDXGame;
import rpg.game.entities.Player;
import rpg.game.utils.GameConfig;
import com.badlogic.gdx.maps.MapObject;

public class GameScreen implements Screen {

    private final MyGDXGame game;
    private MapHandler mapHandler;
    private Player player;
    private String currentMessage = null;
    private boolean showMessage = false;
    private NinePatchDrawable dialogBoxDrawer; // To dodajemy
    private BitmapFont font;
    private Texture rawDialogTexture;
    private com.badlogic.gdx.graphics.g2d.GlyphLayout layout;

    public GameScreen(MyGDXGame game) {
        this.game = game;

        rawDialogTexture = new Texture("graphics/ui/textboxwood.png");
        NinePatch ninePatch = new NinePatch(rawDialogTexture, 20, 20, 20, 20);
        dialogBoxDrawer = new NinePatchDrawable(ninePatch);
        font = new BitmapFont();
        font.getData().setScale(1.8f);
        layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);

        // Wczytujemy mapę i tworzymy postać gracza
        mapHandler = new MapHandler(GameConfig.MAP_MAIN); // Wczytuje mainLocation.tmx
        player = new Player();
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
            } else {
                Rectangle pb = player.getBounds();
                float zapas = 30f;
                Rectangle interactionArea = new Rectangle(
                    pb.x - zapas,
                    pb.y - zapas,
                    pb.width + (zapas * 2),
                    pb.height + (zapas * 2)
                );
                currentMessage = mapHandler.getSignText(interactionArea);
                System.out.println("TEKST: " + currentMessage);

                if (currentMessage != null) {
                    showMessage = true;
                }
            }
        }

        if (portal != null) {
            // 2. Pobieramy dane z obiektu w Tiled
            String nextMap = portal.getProperties().get("cel", String.class);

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
            }
        }

        // Aktualizacja kamery
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        // Rysowanie świata
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Rysujemy warstwy tła (pod graczem)
        mapHandler.renderBackground();

        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);
        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();
        mapHandler.renderForeground();

        if (showMessage && currentMessage != null) {
            game.batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            game.batch.begin();

            float screenWidth = Gdx.graphics.getWidth();
            float screenHeight = Gdx.graphics.getHeight();

            float boxWidth = 500;
            float boxHeight = 350;

            float x = screenWidth / 2f - boxWidth / 2f;
            float y = screenHeight / 2f - boxHeight / 2f;

            dialogBoxDrawer.draw(game.batch, x, y, boxWidth, boxHeight);
            font.setColor(com.badlogic.gdx.graphics.Color.WHITE);
            layout.setText(font, currentMessage, com.badlogic.gdx.graphics.Color.WHITE, boxWidth, com.badlogic.gdx.utils.Align.center, true);
            float textX = x;
            float textY = y + (boxHeight / 2f) + (layout.height / 2f);

            font.draw(game.batch, layout, textX, textY);

            game.batch.end();
        }
    }

    @Override
    public void resize(int width, int height) {
        // Dostosowanie kamery do rozmiaru okna
        mapHandler.resize(width, height);
    }

    @Override
    public void dispose() {
        mapHandler.dispose();
        player.dispose();
        font.dispose();
        if (rawDialogTexture != null) rawDialogTexture.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
