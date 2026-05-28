package rpg.game.ui.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import rpg.game.player.Player;
import rpg.game.ui.FontFactory;

public class PlayerStatsPanelUI {
    // Skala calego tla panelu statystyk.
    private static final float SCALE = 3.5f;

    // Pozycja pionowa tytulu "STATS" na tle panelu.
    private static final float TITLE_Y = 70f;

    // Pozycje lewej kolumny nazw i prawej kolumny wartosci.
    private static final float LABEL_X = 10f;
    private static final float VALUE_X = 46f;

    // Pozycja pierwszego wiersza statystyk i odstep miedzy wierszami.
    private static final float FIRST_ROW_Y = 50f;
    private static final float ROW_STEP = 10f;

    private final Group root;
    private final Texture backgroundTexture;
    private final BitmapFont titleFont;
    private final BitmapFont textFont;
    private final Label titleLabel;
    private final Label namesLabel;
    private final Label valuesLabel;

    public PlayerStatsPanelUI() {
        root = new Group();
        root.setVisible(false);

        backgroundTexture = new Texture("ui/stats/statsUI.png");
        backgroundTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        Image backgroundImage = new Image(new TextureRegionDrawable(new TextureRegion(backgroundTexture)));
        backgroundImage.setSize(backgroundTexture.getWidth() * SCALE, backgroundTexture.getHeight() * SCALE);
        backgroundImage.setPosition(0f, 0f);

        titleFont = FontFactory.createFont(46, new Color(1f, 0.78f, 0.25f, 1f));
        textFont = FontFactory.createFont(40, Color.WHITE);

        titleLabel = new Label("STATS", new Label.LabelStyle(titleFont, new Color(1f, 0.78f, 0.25f, 1f)));
        namesLabel = new Label("", new Label.LabelStyle(textFont, Color.WHITE));
        valuesLabel = new Label("", new Label.LabelStyle(textFont, Color.WHITE));

        titleLabel.setAlignment(Align.center);
        titleLabel.setWidth(backgroundImage.getWidth());
        titleLabel.setPosition(0f, TITLE_Y * SCALE);
        namesLabel.setPosition(LABEL_X * SCALE, FIRST_ROW_Y * SCALE);
        valuesLabel.setPosition(VALUE_X * SCALE, FIRST_ROW_Y * SCALE);

        root.setSize(backgroundImage.getWidth(), backgroundImage.getHeight());
        root.addActor(backgroundImage);
        root.addActor(titleLabel);
        root.addActor(namesLabel);
        root.addActor(valuesLabel);
    }

    public void update(Player player) {
        namesLabel.setText(
            "LEVEL\n" +
            "HP\n" +
            "EXP\n" +
            "DMG\n" +
            "ARMOR\n" +
            "RED"
        );

        valuesLabel.setText(
            player.getLevel() + "\n" +
            player.getHp() + " / " + player.getMaxHp() + "\n" +
            player.getExp() + " / " + player.getRequiredExp() + "\n" +
            player.getDamage() + "\n" +
            player.getTotalDefense() + "\n" +
            "-" + player.getDamageReduction() + " DMG"
        );

        namesLabel.setFontScale(1f);
        valuesLabel.setFontScale(1f);
        namesLabel.setPosition(LABEL_X * SCALE, FIRST_ROW_Y * SCALE - ROW_STEP * SCALE);
        valuesLabel.setPosition(VALUE_X * SCALE, FIRST_ROW_Y * SCALE - ROW_STEP * SCALE);
    }

    public void toggleVisible() {
        root.setVisible(!root.isVisible());
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    public Group getRoot() {
        return root;
    }

    public float getHeight() {
        return root.getHeight();
    }

    public void setPosition(float x, float y) {
        root.setPosition(x, y);
    }

    public void dispose() {
        backgroundTexture.dispose();
        titleFont.dispose();
        textFont.dispose();
    }
}
