package rpg.game.ui.quest;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.ui.FontFactory;
import rpg.game.player.Player;
import rpg.game.quest.QuestTrackerEntry;
import rpg.game.quest.QuestState;

import java.util.List;

public class QuestTrackerUI {
    private static final float PANEL_WIDTH = 380f;
    private static final float PADDING = 16f;
    private static final float TOP_MARGIN = 22f;
    private static final float RIGHT_MARGIN = 22f;
    private static final float TITLE_HEIGHT = 28f;
    private static final float LINE_HEIGHT = 25f;

    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;

    public QuestTrackerUI() {
        font = FontFactory.createFont(25, Color.WHITE);
        shapeRenderer = new ShapeRenderer();
    }

    public void draw(SpriteBatch batch, Viewport viewport, QuestState questState, Player player) {
        List<QuestTrackerEntry> entries = questState.getTrackerEntries(player);
        if (entries.isEmpty()) {
            return;
        }

        float panelHeight = PADDING * 2f + entries.size() * (TITLE_HEIGHT + LINE_HEIGHT);
        float panelX = viewport.getWorldWidth() - PANEL_WIDTH - RIGHT_MARGIN;
        float panelY = viewport.getWorldHeight() - panelHeight - TOP_MARGIN;

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.58f);
        shapeRenderer.rect(panelX, panelY, PANEL_WIDTH, panelHeight);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.95f, 0.78f, 0.28f, 0.85f);
        shapeRenderer.rect(panelX, panelY, PANEL_WIDTH, panelHeight);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float textY = panelY + panelHeight - PADDING;
        for (QuestTrackerEntry entry : entries) {
            font.setColor(1f, 0.78f, 0.25f, 1f);
            font.draw(batch, entry.getTitle(), panelX + PADDING, textY);
            textY -= TITLE_HEIGHT;

            font.setColor(Color.WHITE);
            font.draw(batch, entry.getObjective(), panelX + PADDING, textY);
            textY -= LINE_HEIGHT;
        }

        batch.end();
    }

    public void dispose() {
        font.dispose();
        shapeRenderer.dispose();
    }
}
