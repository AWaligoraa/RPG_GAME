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
        // Pozwalamy graczowi wrócić do Menu Głównego wciskając klawisz ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
            return;
        }


        // Ruch gracza
        player.update(delta, mapHandler);
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        ScreenUtils.clear(0f, 0f, 0f, 1f);

        mapHandler.render();
        game.batch.setProjectionMatrix(mapHandler.getCamera().combined);

        game.batch.begin();
        player.draw(game.batch);
        game.batch.end();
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
