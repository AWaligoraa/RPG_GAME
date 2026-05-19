package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class FontFactory {
    private static final String FONT_PATH = "font/myFont.ttf";

    private FontFactory() {
    }

    public static BitmapFont createFont(int size, Color color) {
        if (!Gdx.files.internal(FONT_PATH).exists()) {
            BitmapFont fallbackFont = new BitmapFont();
            fallbackFont.setColor(color);
            return fallbackFont;
        }

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(FONT_PATH));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = size;
        parameter.color = color;
        parameter.borderWidth = 1f;
        parameter.borderColor = new Color(0f, 0f, 0f, 0.7f);

        BitmapFont font = generator.generateFont(parameter);
        generator.dispose();

        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return font;
    }
}
