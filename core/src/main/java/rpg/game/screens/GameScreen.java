package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.world.MapHandler;
import rpg.game.MyGDXGame;
import rpg.game.entities.Player;
import rpg.game.utils.GameConfig;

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
        // Wyjście do menu przy esc
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }

        // Aktualizacja logiki gracza
        player.update(delta, mapHandler);

        // Obsługa portali (wejście do domku / zmiana mapy)
        String nextMapPath = mapHandler.checkPortals(player.getBounds());
        if (nextMapPath != null) {
            mapHandler.dispose();
            mapHandler = new MapHandler(nextMapPath); // np. "maps/interior.tmx"

            // Tu też nie zaszkodzi użyć stałych
            if (nextMapPath.equals(GameConfig.MAP_INTERIOR)) {
                player.teleport(190, 50);
            } else if (nextMapPath.equals(GameConfig.MAP_MAIN)) {
                player.teleport(180, 1350);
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
