package rpg.game.entities;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Item {
    public String name;
    public TextureRegion icon;
    public String type;

    public Item(String name, TextureRegion icon, String type) {
        this.name = name;
        this.icon = icon;
        this.type = type;
    }
}
