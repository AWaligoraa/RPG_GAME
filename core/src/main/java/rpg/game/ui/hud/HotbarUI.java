package rpg.game.ui.hud;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class HotbarUI {
    private static final int HOTBAR_SLOTS = 6;
    private static final float HOTBAR_SCALE = 3f;
    private static final float SLOT_START_X = 3f;
    private static final float SLOT_Y = 1f;
    private static final float SLOT_SIZE = 16f;
    private static final float SLOT_STEP = 16f;
    private static final float SLOT_ICON_PADDING = 1f;

    private final Group root;
    private final Rectangle[] slotHitboxes;
    private final Texture frameTexture;
    private final Texture[] slotTextures;
    private final Image[] slotImages;
    private final Image[] itemImages;

    public HotbarUI() {
        root = new Group();
        slotHitboxes = new Rectangle[HOTBAR_SLOTS];
        slotTextures = new Texture[HOTBAR_SLOTS];
        slotImages = new Image[HOTBAR_SLOTS];
        itemImages = new Image[HOTBAR_SLOTS];

        frameTexture = new Texture("ui/hud/ramka.png");
        frameTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        Image frameImage = new Image(new TextureRegionDrawable(new TextureRegion(frameTexture)));
        frameImage.setSize(frameTexture.getWidth() * HOTBAR_SCALE, frameTexture.getHeight() * HOTBAR_SCALE);
        frameImage.setPosition(0f, 0f);

        root.setSize(frameImage.getWidth(), frameImage.getHeight());
        root.addActor(frameImage);

        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            slotHitboxes[i] = new Rectangle();

            slotTextures[i] = new Texture("ui/hud/itemSlot" + (i + 1) + ".png");
            slotTextures[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

            Image slotImage = new Image(new TextureRegionDrawable(new TextureRegion(slotTextures[i])));
            slotImage.setSize(SLOT_SIZE * HOTBAR_SCALE, SLOT_SIZE * HOTBAR_SCALE);
            slotImage.setPosition((SLOT_START_X + i * SLOT_STEP) * HOTBAR_SCALE, SLOT_Y * HOTBAR_SCALE);
            slotImages[i] = slotImage;
            root.addActor(slotImage);
        }

        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            Image itemImage = new Image();
            itemImage.setVisible(false);
            itemImage.setSize(SLOT_SIZE * HOTBAR_SCALE, SLOT_SIZE * HOTBAR_SCALE);
            itemImage.setPosition((SLOT_START_X + i * SLOT_STEP) * HOTBAR_SCALE, SLOT_Y * HOTBAR_SCALE);
            itemImages[i] = itemImage;
            root.addActor(itemImage);
        }
    }

    public void update(Player player) {
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            Image slotImage = slotImages[i];
            float slotX = root.getX() + slotImage.getX();
            float slotY = root.getY() + slotImage.getY();
            slotHitboxes[i].set(slotX, slotY, slotImage.getWidth(), slotImage.getHeight());

            Item item = player.getInventory().getItem(i);
            Image itemImage = itemImages[i];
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

    public Group getRoot() {
        return root;
    }

    public float getWidth() {
        return root.getWidth();
    }

    public void setPosition(float x, float y) {
        root.setPosition(x, y);
    }

    public Rectangle[] getSlotHitboxes() {
        return slotHitboxes;
    }

    public void dispose() {
        frameTexture.dispose();
        for (Texture slotTexture : slotTextures) {
            slotTexture.dispose();
        }
    }
}
