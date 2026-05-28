package rpg.game.ui.notification;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.ArrayDeque;
import java.util.Queue;
import rpg.game.ui.FontFactory;

public class GameNotificationUI {
    private static final float DISPLAY_TIME = 1.8f;
    private static final float BOTTOM_MARGIN = 176f;
    private static final float PADDING_X = 24f;
    private static final float PADDING_Y = 12f;

    private final BitmapFont font;
    private final GlyphLayout layout;
    private final ShapeRenderer shapeRenderer;
    private final Queue<String> messageQueue = new ArrayDeque<>();

    private String currentMessage;
    private float timer;

    public GameNotificationUI() {
        font = FontFactory.createFont(28, Color.WHITE);
        layout = new GlyphLayout();
        shapeRenderer = new ShapeRenderer();
    }

    public void show(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        messageQueue.add(message);
    }

    public void draw(SpriteBatch batch, Viewport viewport, float delta) {
        update(delta);

        if (currentMessage == null) {
            return;
        }

        layout.setText(font, currentMessage);
        float panelWidth = layout.width + PADDING_X * 2f;
        float panelHeight = layout.height + PADDING_Y * 2f;
        float panelX = (viewport.getWorldWidth() - panelWidth) / 2f;
        float panelY = BOTTOM_MARGIN;

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.78f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(1f, 0.78f, 0.25f, 0.95f);
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, currentMessage, panelX + PADDING_X, panelY + PADDING_Y + layout.height);
        batch.end();
    }

    public void dispose() {
        font.dispose();
        shapeRenderer.dispose();
    }

    private void update(float delta) {
        if (currentMessage == null) {
            currentMessage = messageQueue.poll();
            timer = 0f;
            return;
        }

        timer += delta;
        if (timer >= DISPLAY_TIME) {
            currentMessage = messageQueue.poll();
            timer = 0f;
        }
    }
}
