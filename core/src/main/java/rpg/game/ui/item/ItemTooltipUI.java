package rpg.game.ui.item;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.items.Item;
import rpg.game.items.ItemType;
import rpg.game.ui.FontFactory;

public class ItemTooltipUI {
    private static final float TOOLTIP_SCALE = 1.65f;
    private static final float TOOLTIP_PADDING = 14f;
    private static final float TOOLTIP_TITLE_OFFSET_Y = 42f;
    private static final float TOOLTIP_LINE_OFFSET_Y = 24f;

    private final Texture backgroundTexture;
    private final TextureRegion backgroundRegion;
    private final BitmapFont font;

    public ItemTooltipUI() {
        backgroundTexture = new Texture("ui/stats/statsUI.png");
        backgroundTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        backgroundRegion = new TextureRegion(backgroundTexture);
        font = FontFactory.createFont(26, Color.WHITE);
    }

    public void draw(SpriteBatch batch, Item item, float x, float y) {
        if (item == null) {
            return;
        }

        float tooltipWidth = backgroundTexture.getWidth() * TOOLTIP_SCALE;
        float tooltipHeight = backgroundTexture.getHeight() * TOOLTIP_SCALE;

        batch.draw(backgroundRegion, x, y, tooltipWidth, tooltipHeight);

        float textX = x + TOOLTIP_PADDING;
        float textY = y + tooltipHeight - TOOLTIP_TITLE_OFFSET_Y;

        font.setColor(new Color(1f, 0.78f, 0.25f, 1f));
        font.draw(batch, item.getName(), textX, textY);

        font.setColor(Color.WHITE);
        textY -= TOOLTIP_LINE_OFFSET_Y;
        font.draw(batch, getItemEffectText(item), textX, textY);

        if (isDefenseItem(item)) {
            textY -= TOOLTIP_LINE_OFFSET_Y;
            font.draw(batch, getDamageReductionText(item), textX, textY);
        }

        font.setColor(Color.WHITE);
    }

    public void dispose() {
        backgroundTexture.dispose();
        font.dispose();
    }

    private String getItemEffectText(Item item) {
        if (item.getType() == ItemType.WEAPON) {
            return "DMG: +" + item.getValue();
        }

        if (item.getType() == ItemType.HP_POTION) {
            return "HP: +" + item.getValue();
        }

        if (item.getType() == ItemType.EXP_POTION) {
            return "EXP: +" + item.getValue();
        }

        if (isDefenseItem(item)) {
            return "ARMOR: +" + item.getValue();
        }

        return "ITEM";
    }

    private String getDamageReductionText(Item item) {
        int dmgReduction = item.getValue() / 10;
        return "RED: -" + dmgReduction + " DMG";
    }

    private boolean isDefenseItem(Item item) {
        return item.getType() == ItemType.ARMOR
            || item.getType() == ItemType.HELMET
            || item.getType() == ItemType.BOOTS
            || item.getType() == ItemType.SHIELD;
    }
}
