package rpg.game.ui.interaction;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.ui.FontFactory;

public class InteractionPromptUI {
    private static final float BOTTOM_MARGIN = 118f;
    private static final float PADDING_X = 18f;
    private static final float PADDING_Y = 10f;

    private final BitmapFont font;
    private final GlyphLayout layout;
    private final ShapeRenderer shapeRenderer;

    public InteractionPromptUI() {
        font = FontFactory.createFont(22, Color.WHITE);
        layout = new GlyphLayout();
        shapeRenderer = new ShapeRenderer();
    }

    public void draw(SpriteBatch batch, Viewport viewport, String hintText) {
        if (hintText == null || hintText.isEmpty()) {
            return;
        }

        layout.setText(font, hintText);
        float panelWidth = layout.width + PADDING_X * 2f;
        float panelHeight = layout.height + PADDING_Y * 2f;
        float panelX = (viewport.getWorldWidth() - panelWidth) / 2f;
        float panelY = BOTTOM_MARGIN;

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.72f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.85f, 0.85f, 0.85f, 0.9f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, hintText, panelX + PADDING_X, panelY + PADDING_Y + layout.height);
        batch.end();
    }

    public void dispose() {
        font.dispose();
        shapeRenderer.dispose();
    }
}
