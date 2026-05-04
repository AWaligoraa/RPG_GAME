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
        mapHandler = new MapHandler();
        player     = new Player();
        batch      = new SpriteBatch();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        // 1. Ruch gracza + kolizje
        player.update(delta, mapHandler);

        // 2. Kamera śledzi środek gracza, zaciśnięta do granic mapy
        mapHandler.updateCamera(player.getCenterX(), player.getCenterY());

        // 3. Wyczyść ekran
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // 4. Renderuj mapę (mapRenderer.setView już wywołany w updateCamera)
        mapHandler.render();

        // 5. Rysuj gracza – SpriteBatch musi używać tej samej kamery co mapa
        batch.setProjectionMatrix(mapHandler.getCamera().combined);
        batch.begin();
        player.draw(batch);
        batch.end();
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
