package rpg.game.entities;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Item {
    public String name;
    public TextureRegion icon;
    public String type;
    public int price;
    public int value;

    public Item(String name, TextureRegion icon, String type, int price, int value) {
        this.name = name;
        this.icon = icon;
        this.type = type;
        this.price = price;
        this.value = value;
    }

    public String getName() {
        return this.name;
    }

    public String getType() { return this.type; }
}
