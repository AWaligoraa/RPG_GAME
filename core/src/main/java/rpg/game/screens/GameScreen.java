package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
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

    public GameScreen(MyGDXGame game) {
        this.game = game;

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
                } else {
                    // Opcjonalnie: domyślna pozycja, jeśli zapomnisz wpisać spawnX/Y w Tiled
                    player.teleport(100, 100);
                }
            }
        }

        // Aktualizacja kamery
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        // Rysowanie świata
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Rysujemy warstwy tła (pod graczem)
        mapHandler.renderBackground();

        // Rysujemy gracza
        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);
        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();

        // Rysujemy warstwy przedniego planu (nad graczem - dachy, przejscia)
        mapHandler.renderForeground();
    }

    @Override
    public void resize(int width, int height) {
        // Dostosowanie kamery do rozmiaru okna
        mapHandler.resize(width, height);
    }

    @Override
    public void dispose() {
        // Sprzątanie pamięci
        mapHandler.dispose();
        player.dispose();
    }

    // Pozostałe metody wymagane przez interfejs Screen
    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
