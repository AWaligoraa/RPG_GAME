package rpg.game.ui;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.player.Player;
import rpg.game.ui.hud.CharacterHudUI;
import rpg.game.ui.hud.HotbarUI;
import rpg.game.ui.hud.PlayerStatsPanelUI;

public class Hud {
    private static final float MARGIN = 12f;
    private static final float STATS_PANEL_X = 2f;
    private static final float HOTBAR_BOTTOM_MARGIN = 0f;

    private final Stage stage;
    private final CharacterHudUI characterHud;
    private final HotbarUI hotbar;
    private final PlayerStatsPanelUI statsPanel;

    public Hud() {
        stage = new Stage(new ScreenViewport());
        characterHud = new CharacterHudUI();
        hotbar = new HotbarUI();
        statsPanel = new PlayerStatsPanelUI();

        stage.addActor(characterHud.getRoot());
        stage.addActor(statsPanel.getRoot());
        stage.addActor(hotbar.getRoot());
    }

    public void draw(Player player) {
        updatePosition();
        characterHud.update(player);
        statsPanel.update(player);
        hotbar.update(player);
        stage.act();
        stage.draw();
    }

    private void updatePosition() {
        float rootY = stage.getViewport().getWorldHeight() - characterHud.getHeight() - MARGIN;
        characterHud.setPosition(MARGIN, rootY);

        float statsY = rootY - statsPanel.getHeight() - 4f;
        statsPanel.setPosition(STATS_PANEL_X, statsY);

        float hotbarX = (stage.getViewport().getWorldWidth() - hotbar.getWidth()) / 2f;
        hotbar.setPosition(hotbarX, HOTBAR_BOTTOM_MARGIN);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        characterHud.dispose();
        statsPanel.dispose();
        hotbar.dispose();
    }

    public void toggleStatsPanel() {
        statsPanel.toggleVisible();
    }

    public Viewport getViewport() {
        return stage.getViewport();
    }

    public Rectangle[] getSlotHitboxes() {
        return hotbar.getSlotHitboxes();
    }
}
