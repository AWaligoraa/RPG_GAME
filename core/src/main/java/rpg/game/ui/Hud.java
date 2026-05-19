package rpg.game.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class Hud {
    private static final float SCALE = 4f;
    private static final float MARGIN = 12f;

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

    private static final int HOTBAR_SLOTS = 6;
    private static final float HOTBAR_SCALE = 3f;
    private static final float HOTBAR_BOTTOM_MARGIN = 0f;
    private static final float SLOT_START_X = 3f;
    private static final float SLOT_Y = 1f;
    private static final float SLOT_SIZE = 16f;
    private static final float SLOT_STEP = 16f;
    private static final float SLOT_ICON_PADDING = 1f;

    private final Stage stage;
    private final Group root;
    private final Group hotbarRoot;
    private final Rectangle[] slotHitboxes;
    private final Texture characterTexture;
    private final Texture hpBarTexture;
    private final Texture expBarTexture;
    private final Texture hotbarFrameTexture;
    private final Texture[] hotbarSlotTextures;
    private final TextureRegion hpBarRegion;
    private final TextureRegion expBarRegion;
    private final Image characterImage;
    private final Image hpBarImage;
    private final Image expBarImage;
    private final Image hotbarFrameImage;
    private final Image[] hotbarSlotImages;
    private final Image[] hotbarItemImages;
    private final BitmapFont goldFont;
    private final BitmapFont levelFont;
    private final Label goldLabel;
    private final Label levelLabel;

    public Hud() {
        stage = new Stage(new ScreenViewport());
        root = new Group();
        hotbarRoot = new Group();

        slotHitboxes = new Rectangle[HOTBAR_SLOTS];
        hotbarSlotTextures = new Texture[HOTBAR_SLOTS];
        hotbarSlotImages = new Image[HOTBAR_SLOTS];
        hotbarItemImages = new Image[HOTBAR_SLOTS];
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            slotHitboxes[i] = new Rectangle();
        }

        characterTexture = new Texture("ui/hud/CharacterHUD.png");
        characterTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        hpBarTexture = new Texture("ui/hud/HpBar.png");
        hpBarTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        hpBarRegion = new TextureRegion(hpBarTexture);

        expBarTexture = new Texture("ui/hud/expBar.png");
        expBarTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        expBarRegion = new TextureRegion(expBarTexture);

        hotbarFrameTexture = new Texture("ui/hud/ramka.png");
        hotbarFrameTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            hotbarSlotTextures[i] = new Texture("ui/hud/itemSlot" + (i + 1) + ".png");
            hotbarSlotTextures[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }

        characterImage = new Image(new TextureRegionDrawable(new TextureRegion(characterTexture)));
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
        stage.addActor(root);

        hotbarFrameImage = new Image(new TextureRegionDrawable(new TextureRegion(hotbarFrameTexture)));
        hotbarFrameImage.setSize(hotbarFrameTexture.getWidth() * HOTBAR_SCALE, hotbarFrameTexture.getHeight() * HOTBAR_SCALE);
        hotbarFrameImage.setPosition(0f, 0f);

        hotbarRoot.setSize(hotbarFrameImage.getWidth(), hotbarFrameImage.getHeight());
        hotbarRoot.addActor(hotbarFrameImage);

        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            Image slotImage = new Image(new TextureRegionDrawable(new TextureRegion(hotbarSlotTextures[i])));
            slotImage.setSize(SLOT_SIZE * HOTBAR_SCALE, SLOT_SIZE * HOTBAR_SCALE);
            slotImage.setPosition((SLOT_START_X + i * SLOT_STEP) * HOTBAR_SCALE, SLOT_Y * HOTBAR_SCALE);
            hotbarSlotImages[i] = slotImage;
            hotbarRoot.addActor(slotImage);
        }

        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            Image itemImage = new Image();
            itemImage.setVisible(false);
            itemImage.setSize(SLOT_SIZE * HOTBAR_SCALE, SLOT_SIZE * HOTBAR_SCALE);
            itemImage.setPosition((SLOT_START_X + i * SLOT_STEP) * HOTBAR_SCALE, SLOT_Y * HOTBAR_SCALE);
            hotbarItemImages[i] = itemImage;
            hotbarRoot.addActor(itemImage);
        }

        stage.addActor(hotbarRoot);
    }

    public void draw(com.badlogic.gdx.graphics.g2d.SpriteBatch batch, Player player) {
        updatePosition();
        updateHpBar(player);
        updateExpBar(player);
        updateGold(player);
        updateLevel(player);
        updateHotbar(player);
        stage.act();
        stage.draw();
    }

    private void updatePosition() {
        float rootY = stage.getViewport().getWorldHeight() - root.getHeight() - MARGIN;
        root.setPosition(MARGIN, rootY);

        float hotbarX = (stage.getViewport().getWorldWidth() - hotbarRoot.getWidth()) / 2f;
        hotbarRoot.setPosition(hotbarX, HOTBAR_BOTTOM_MARGIN);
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

    private void updateGold(Player player) {
        goldLabel.setText(String.valueOf(player.getGold()));
    }

    private void updateLevel(Player player) {
        levelLabel.setText(String.valueOf(player.getLevel()));
    }

    private void updateHotbar(Player player) {
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            Image slotImage = hotbarSlotImages[i];
            float slotX = hotbarRoot.getX() + slotImage.getX();
            float slotY = hotbarRoot.getY() + slotImage.getY();
            slotHitboxes[i].set(slotX, slotY, slotImage.getWidth(), slotImage.getHeight());

            Item item = player.getInventory().getItem(i);
            Image itemImage = hotbarItemImages[i];
            if (item == null) {
                itemImage.setVisible(false);
            } else {
                itemImage.setDrawable(new TextureRegionDrawable(item.getIcon()));
                fitItemImageToSlot(itemImage, item.getIcon(), slotImage);
                itemImage.setVisible(true);
            }
        }
    }

    private void fitItemImageToSlot(Image itemImage, TextureRegion icon, Image slotImage) {
        float maxIconWidth = slotImage.getWidth() - SLOT_ICON_PADDING * 2f * HOTBAR_SCALE;
        float maxIconHeight = slotImage.getHeight() - SLOT_ICON_PADDING * 2f * HOTBAR_SCALE;
        float iconAspect = (float) icon.getRegionWidth() / icon.getRegionHeight();
        float slotAspect = maxIconWidth / maxIconHeight;

        float iconWidth;
        float iconHeight;

        if (iconAspect >= slotAspect) {
            iconWidth = maxIconWidth;
            iconHeight = maxIconWidth / iconAspect;
        } else {
            iconHeight = maxIconHeight;
            iconWidth = maxIconHeight * iconAspect;
        }

        itemImage.setSize(iconWidth, iconHeight);
        itemImage.setPosition(
            slotImage.getX() + (slotImage.getWidth() - iconWidth) / 2f,
            slotImage.getY() + (slotImage.getHeight() - iconHeight) / 2f
        );
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        characterTexture.dispose();
        hpBarTexture.dispose();
        expBarTexture.dispose();
        hotbarFrameTexture.dispose();
        for (Texture slotTexture : hotbarSlotTextures) {
            slotTexture.dispose();
        }
        goldFont.dispose();
        levelFont.dispose();
    }

    public Viewport getViewport() {
        return stage.getViewport();
    }

    public Rectangle[] getSlotHitboxes() {
        return slotHitboxes;
    }
}
