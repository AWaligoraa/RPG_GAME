package rpg.game.renderers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import rpg.game.enemies.Orc;
import rpg.game.loot.GoldDropManager;
import rpg.game.player.Player;
import rpg.game.quest.QuestState;
import rpg.game.ui.Hud;
import rpg.game.ui.dialog.DialogUI;
import rpg.game.ui.interaction.InteractionPromptUI;
import rpg.game.ui.inventory.InventoryUI;
import rpg.game.ui.notification.GameNotificationUI;
import rpg.game.ui.quest.QuestTrackerUI;
import rpg.game.ui.shop.ShopUI;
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
                       java.util.List<Orc> orcList,
                       QuestTrackerUI questTrackerUI,
                       QuestState questState,
                       InteractionPromptUI interactionPromptUI,
                       GameNotificationUI notificationUI,
                       String interactionHint,
                       GoldDropManager goldDropManager) {

        // Kamera mapy i czyszczenie ekranu.
        map.updateCamera(player.getCenterX(), player.getCenterY());
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Swiat gry: mapa, NPC, gracz, przeciwnicy i loot.
        map.renderBackground();

        batch.setProjectionMatrix(map.getCamera().combined);
        batch.begin();
        map.drawNPCs(batch);
        player.draw(batch);
        for (Orc orc : orcList) {
            orc.draw(batch);
        }
        goldDropManager.draw(batch);
        batch.end();

        map.renderForeground();

        // Interfejs oparty o viewport HUD-a.
        hud.draw(player);
        questTrackerUI.draw(batch, hud.getViewport(), questState, player);
        interactionPromptUI.draw(batch, hud.getViewport(), interactionHint);
        notificationUI.draw(batch, hud.getViewport(), delta);

        // Scene2D renderuje osobne panele UI.
        invUI.render(delta);

        // Sklep uzywa wspolrzednych myszy przeliczonych na viewport HUD-a.
        batch.setProjectionMatrix(hud.getViewport().getCamera().combined);
        batch.begin();

        if (shopUI.isOpen()) {
            float shopX = (hud.getViewport().getWorldWidth() - 400) / 2f;
            float shopY = (hud.getViewport().getWorldHeight() - 520) / 2f;

            Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            hud.getViewport().unproject(mousePos);

            shopUI.draw(batch, shopX, shopY, mousePos);
        }

        batch.end();

        // Dialogi sa zawsze na wierzchu.
        dialogUI.render(delta);
    }
}
