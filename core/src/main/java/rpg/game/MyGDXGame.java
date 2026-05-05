package rpg.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class MyGDXGame extends ApplicationAdapter {

    private SpriteBatch batch;
    private MapHandler  mapHandler;
    private Player      player;

    @Override
    public void create() {
        mapHandler = new MapHandler("maps/mainMap/mainLocation.tmx");
        player     = new Player();
        batch      = new SpriteBatch();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // 1. Ruch gracza + kolizje
        player.update(delta, mapHandler);

        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());
        String mapaDocelowa = mapHandler.checkPortals(player.getBounds());
        if (mapaDocelowa != null) {
            mapHandler.dispose();
            mapHandler = new MapHandler(mapaDocelowa);

            // Sprawdzamy, którą mapę wczytaliśmy, żeby ustawić inny spawn
            if (mapaDocelowa.contains("mainLocation")) {
                // Wracasz na zewnątrz - ustaw współrzędne PRZED domem
                player.x = 180;
                player.y = 1350; // Przykładowo niżej, żeby nie stać na portalu
            } else if (mapaDocelowa.contains("interior")) {
                // Wchodzisz do środka - ustaw współrzędne w pokoju
                player.x = 190;
                player.y = 50;
            }
        }
        // 3. Wyczyść ekran
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // 4. Renderuj mapę (mapRenderer.setView już wywołany w updateCamera)
        mapHandler.renderBackground();
        // 5. Rysuj gracza – SpriteBatch musi używać tej samej kamery co mapa
        batch.setProjectionMatrix(mapHandler.getCamera().combined);
        batch.begin();
        player.draw(batch);
        batch.end();

        mapHandler.renderForeground();
    }

    @Override
    public void resize(int width, int height) {
        mapHandler.resize(width, height);
    }

    @Override
    public void dispose() {
        batch.dispose();
        mapHandler.dispose();
        player.dispose();
    }

}
