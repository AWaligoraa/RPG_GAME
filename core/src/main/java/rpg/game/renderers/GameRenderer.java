package rpg.game.renderers;

import com.badlogic.gdx.Gdx; // NOWY IMPORT
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3; // NOWY IMPORT
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.entities.Player;
import rpg.game.ui.DialogUI;
import rpg.game.ui.Hud;
import rpg.game.ui.InventoryUI;
import rpg.game.ui.InteractionPromptUI;
import rpg.game.ui.QuestTrackerUI;
import rpg.game.ui.ShopUI;
import rpg.game.utils.QuestState;
import rpg.game.world.GoldDropManager;
import rpg.game.world.MapHandler;

public class GameRenderer {
    private final SpriteBatch batch;

    public GameRenderer(SpriteBatch batch) {
        this.batch = batch;
    }

    public void render(float delta,
                       MapHandler map,
                       Player player,
                       Hud hud,
                       InventoryUI invUI,
                       ShopUI shopUI,
                       DialogUI dialogUI,
                       java.util.List<rpg.game.entities.Orc> orcList,
                       QuestTrackerUI questTrackerUI,
                       QuestState questState,
                       InteractionPromptUI interactionPromptUI,
                       String interactionHint,
                       GoldDropManager goldDropManager) {

        // 1. Przygotowanie kamery i czyszczenie ekranu
        map.updateCamera(player.getCenterX(), player.getCenterY());
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // 2. RYSOWANIE ŚWIATA (Kamera mapy)
        map.renderBackground();

        batch.setProjectionMatrix(map.getCamera().combined);
        batch.begin();
        map.drawNPCs(batch);
        player.draw(batch);
        for (rpg.game.entities.Orc orc : orcList) {
            orc.draw(batch);
        }
        goldDropManager.draw(batch);
        batch.end();

        map.renderForeground();

        // 3. RYSOWANIE INTERFEJSU (Kamera HUD / Viewport)
        // HUD rysuje się sam (ma własne batch.begin/end i viewport)
        hud.draw(player);
        questTrackerUI.draw(batch, hud.getViewport(), questState);
        interactionPromptUI.draw(batch, hud.getViewport(), interactionHint);

        // UI (Scene2D) korzystają z własnych Stage
        invUI.render(delta);

        // Sklep i Dialogi (używamy współrzędnych ekranowych HUD-a)
        batch.setProjectionMatrix(hud.getViewport().getCamera().combined);
        batch.begin();

        if (shopUI.isOpen()) {
            float shopX = (hud.getViewport().getWorldWidth() - 400) / 2f;
            float shopY = (hud.getViewport().getWorldHeight() - 520) / 2f;

            // NOWE: Pobieramy pozycję kursorą myszy i dopasowujemy ją do Viewportu HUDa
            Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            hud.getViewport().unproject(mousePos);

            // NOWE: Przekazujemy mousePos do metody draw w sklepie
            shopUI.draw(batch, shopX, shopY, mousePos);
        }

        batch.end();

        // DialogUI na samym wierzchu
        dialogUI.render(delta);
    }
}
