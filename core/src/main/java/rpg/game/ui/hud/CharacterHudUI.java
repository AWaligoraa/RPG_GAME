package rpg.game.ui.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import rpg.game.entities.Player;
import rpg.game.ui.FontFactory;

public class CharacterHudUI {
    private static final float SCALE = 4f;

    private static final float HP_BAR_X = 28f;
    private static final float HP_BAR_Y = 20f;
    private static final float HP_BAR_W = 52f;
    private static final float HP_BAR_H = 2f;

    private static final float EXP_BAR_X = 30f;
    private static final float EXP_BAR_Y = 15f;
    private static final float EXP_BAR_W = 42f;
    private static final float EXP_BAR_H = 2f;

    private static final float GOLD_TEXT_X = 40f;
    private static final float GOLD_TEXT_Y = 11f;

    private static final float LEVEL_TEXT_X = 68f;
    private static final float LEVEL_TEXT_Y = 11f;

    private final Group root;
    private final Texture characterTexture;
    private final Texture hpBarTexture;
    private final Texture expBarTexture;
    private final TextureRegion hpBarRegion;
    private final TextureRegion expBarRegion;
    private final Image hpBarImage;
    private final Image expBarImage;
    private final BitmapFont goldFont;
    private final BitmapFont levelFont;
    private final Label goldLabel;
    private final Label levelLabel;

    public CharacterHudUI() {
        root = new Group();

        characterTexture = new Texture("ui/hud/CharacterHUD.png");
        characterTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        hpBarTexture = new Texture("ui/hud/HpBar.png");
        hpBarTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        hpBarRegion = new TextureRegion(hpBarTexture);

        expBarTexture = new Texture("ui/hud/expBar.png");
        expBarTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        expBarRegion = new TextureRegion(expBarTexture);

        Image characterImage = new Image(new TextureRegionDrawable(new TextureRegion(characterTexture)));
        characterImage.setSize(characterTexture.getWidth() * SCALE, characterTexture.getHeight() * SCALE);
        characterImage.setPosition(0f, 0f);

        hpBarImage = new Image(new TextureRegionDrawable(hpBarRegion));
        hpBarImage.setPosition(HP_BAR_X * SCALE, HP_BAR_Y * SCALE);
        hpBarImage.setSize(HP_BAR_W * SCALE, HP_BAR_H * SCALE);

        expBarImage = new Image(new TextureRegionDrawable(expBarRegion));
        expBarImage.setPosition(EXP_BAR_X * SCALE, EXP_BAR_Y * SCALE);
        expBarImage.setSize(EXP_BAR_W * SCALE, EXP_BAR_H * SCALE);

        goldFont = FontFactory.createFont(25, Color.WHITE);
        Label.LabelStyle goldStyle = new Label.LabelStyle(goldFont, Color.WHITE);
        goldLabel = new Label("", goldStyle);
        goldLabel.setPosition(GOLD_TEXT_X * SCALE, GOLD_TEXT_Y * SCALE);

        levelFont = FontFactory.createFont(25, Color.WHITE);
        Label.LabelStyle levelStyle = new Label.LabelStyle(levelFont, Color.WHITE);
        levelLabel = new Label("", levelStyle);
        levelLabel.setPosition(LEVEL_TEXT_X * SCALE, LEVEL_TEXT_Y * SCALE);

        root.setSize(characterImage.getWidth(), characterImage.getHeight());
        root.addActor(characterImage);
        root.addActor(hpBarImage);
        root.addActor(expBarImage);
        root.addActor(goldLabel);
        root.addActor(levelLabel);
    }

    public void update(Player player) {
        updateHpBar(player);
        updateExpBar(player);
        goldLabel.setText(String.valueOf(player.getGold()));
        levelLabel.setText(String.valueOf(player.getLevel()));
    }

    private void updateHpBar(Player player) {
        float hpPct = MathUtils.clamp((float) player.getHp() / player.getMaxHp(), 0f, 1f);
        int sourceW = Math.max(1, Math.round(hpBarTexture.getWidth() * hpPct));
        hpBarRegion.setRegion(0, 0, sourceW, hpBarTexture.getHeight());

        hpBarImage.setDrawable(new TextureRegionDrawable(hpBarRegion));
        hpBarImage.setWidth(HP_BAR_W * hpPct * SCALE);
    }

    private void updateExpBar(Player player) {
        float expPct = MathUtils.clamp((float) player.getExp() / player.getRequiredExp(), 0f, 1f);
        int sourceW = Math.max(1, Math.round(expBarTexture.getWidth() * expPct));
        expBarRegion.setRegion(0, 0, sourceW, expBarTexture.getHeight());

        expBarImage.setDrawable(new TextureRegionDrawable(expBarRegion));
        expBarImage.setWidth(EXP_BAR_W * expPct * SCALE);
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
        characterTexture.dispose();
        hpBarTexture.dispose();
        expBarTexture.dispose();
        goldFont.dispose();
        levelFont.dispose();
    }
}
