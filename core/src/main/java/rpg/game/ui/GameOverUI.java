package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Caly panel TRY AGAIN / RESTART (90x74 px). */
public class GameOverUI {
    private static final String PANEL_PATH = "ui/Win_loose.png";
    private static final float PANEL_SCALE = 4.5f;

    private final Stage stage;
    private final Texture panelTexture;
    private final Table rootTable;
    private Runnable restartAction;

    public GameOverUI() {
        stage = new Stage(new ScreenViewport());
        panelTexture = new Texture(Gdx.files.internal(PANEL_PATH));
        panelTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        float scaledW = panelTexture.getWidth() * PANEL_SCALE;
        float scaledH = panelTexture.getHeight() * PANEL_SCALE;

        Image panelImage = new Image(new TextureRegionDrawable(new TextureRegion(panelTexture)));
        panelImage.setSize(scaledW, scaledH);
        panelImage.setColor(1f, 1f, 1f, 1f);

        Table restartHitbox = new Table();
        restartHitbox.setTouchable(com.badlogic.gdx.scenes.scene2d.Touchable.enabled);
        restartHitbox.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (restartAction != null) {
                    restartAction.run();
                }
            }
        });

        float restartW = scaledW * 0.68f;
        float restartH = scaledH * 0.24f;
        restartHitbox.setSize(restartW, restartH);
        restartHitbox.setPosition(scaledW * 0.16f, scaledH * 0.07f);

        Stack panelStack = new Stack();
        panelStack.setSize(scaledW, scaledH);
        panelStack.addActor(panelImage);
        panelStack.addActor(restartHitbox);

        Table panelWrap = new Table();
        panelWrap.add(panelStack).size(scaledW, scaledH);

        Table dimBackground = new Table();
        dimBackground.setFillParent(true);
        dimBackground.setColor(0f, 0f, 0f, 0.55f);

        Table panelLayer = new Table();
        panelLayer.setFillParent(true);
        panelLayer.add(panelWrap).center();

        Stack overlay = new Stack();
        overlay.setFillParent(true);
        overlay.addActor(dimBackground);
        overlay.addActor(panelLayer);

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.add(overlay).expand().fill();
        rootTable.setVisible(false);

        stage.addActor(rootTable);
    }

    public void show(Runnable onRestart) {
        this.restartAction = onRestart;
        rootTable.setVisible(true);
        Gdx.input.setInputProcessor(stage);
    }

    public void hide() {
        rootTable.setVisible(false);
        Gdx.input.setInputProcessor(null);
    }

    public boolean isVisible() {
        return rootTable.isVisible();
    }

    public void render(float delta) {
        if (rootTable.isVisible()) {
            stage.act(delta);
            stage.draw();
        }
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        panelTexture.dispose();
    }
}
