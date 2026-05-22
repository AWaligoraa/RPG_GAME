package rpg.game.entities;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Item {
    private final String name;
    private final TextureRegion icon;
    private final ItemType type;
    private final int price;
    private final int value;

    public Item(String name, TextureRegion icon, ItemType type, int price, int value) {
        this.name = name;
        this.icon = icon;
        this.type = type;
        this.price = price;
        this.value = value;
    }

    public String getName() {
        return this.name;
    }

    public TextureRegion getIcon() {
        return icon;
    }

    public ItemType getType() {
        return type;
    }

    public int getPrice() {
        return price;
    }

    public int getValue() {
        return value;
    }

    public int getIconX() {
        return icon.getRegionX();
    }

    public int getIconY() {
        return icon.getRegionY();
    }

    public boolean isSellable() {
        return type != ItemType.KEY && type != ItemType.QUEST_ITEM;
    }
}
