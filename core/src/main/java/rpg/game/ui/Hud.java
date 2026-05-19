package rpg.game.ui;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.entities.Player;
import rpg.game.ui.hud.CharacterHudUI;
import rpg.game.ui.hud.HotbarUI;

public class Hud {
    private static final float MARGIN = 12f;
    private static final float HOTBAR_BOTTOM_MARGIN = 0f;

    private final Stage stage;
    private final CharacterHudUI characterHud;
    private final HotbarUI hotbar;

    public Hud() {
        stage = new Stage(new ScreenViewport());
        characterHud = new CharacterHudUI();
        hotbar = new HotbarUI();

        stage.addActor(characterHud.getRoot());
        stage.addActor(hotbar.getRoot());
    }

    public void draw(Player player) {
        updatePosition();
        characterHud.update(player);
        hotbar.update(player);
        stage.act();
        stage.draw();
    }

    private void updatePosition() {
        float rootY = stage.getViewport().getWorldHeight() - characterHud.getHeight() - MARGIN;
        characterHud.setPosition(MARGIN, rootY);

        float hotbarX = (stage.getViewport().getWorldWidth() - hotbar.getWidth()) / 2f;
        hotbar.setPosition(hotbarX, HOTBAR_BOTTOM_MARGIN);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        characterHud.dispose();
        hotbar.dispose();
    }

    public Viewport getViewport() {
        return stage.getViewport();
    }

    public Rectangle[] getSlotHitboxes() {
        return hotbar.getSlotHitboxes();
    }
}
