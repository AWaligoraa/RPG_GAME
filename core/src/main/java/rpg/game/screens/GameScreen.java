package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.world.MapHandler;
import rpg.game.MyGDXGame;
import rpg.game.entities.Player;

public class GameScreen implements Screen {

    private final MyGDXGame game;
    private MapHandler mapHandler;
    private Player player;

    public GameScreen(MyGDXGame game) {
        this.game = game;

        // 1. INICJALIZACJA
        // Wczytujemy mapę i tworzymy postać gracza dokładnie tak, jak to miałeś wcześniej
        mapHandler = new MapHandler("maps/mainMap/mainLocation.tmx"); // Wczytuje mainLocation.tmx i warstwę 'Kolizje'[cite: 1]
        player = new Player();         // Ustawia pozycję na 1050, 250 i ładuje animacje[cite: 3]
    }

    @Override
    public void render(float delta) {
        // 1. Wyjście do menu
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }

        // 2. Aktualizacja logiki gracza
        player.update(delta, mapHandler);

        // 3. Obsługa portali (wejście do domku / zmiana mapy)
        String nextMapPath = mapHandler.checkPortals(player.getBounds());
        if (nextMapPath != null) {
            Gdx.app.log("Game", "Przechodzę do: " + nextMapPath);
            mapHandler.dispose();
            mapHandler = new MapHandler(nextMapPath);

            // Używamy teleport() zamiast ręcznego ustawiania x i y
            if (nextMapPath.contains("interior.tmx")) {
                player.teleport(190, 50); // Pozycja w domku
            } else if (nextMapPath.contains("mainLocation.tmx")) {
                player.teleport(180, 1350); // Powrót na zewnątrz
            }
        }

        // 4. Aktualizacja kamery
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        // 5. Rysowanie świata
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Rysujemy warstwy tła (pod graczem)
        mapHandler.renderBackground();

        // Rysujemy gracza
        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);
        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();

        // Rysujemy warstwy przedniego planu (nad graczem - mosty, dachy)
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
