package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import rpg.game.entities.Player;

public class Hud {
    private Texture panelDrewno;
    private Texture pustePaski;
    private Texture monetyIcon;
    private Texture background;
    private Texture hpVial; // Grafika czerwonego kółka
    private TextureRegion hpRegion;
    private BitmapFont font;
    private Viewport viewport;

    // --- USTAWIENIA SKALOWANIA I POZYCJI HP ---
    private static final float SCALE_FACTOR = 1.0f;

    // Twoje ustalone wartości pozycji i rozmiaru
    private float hpOffsetX = 244;
    private float hpOffsetY = -29;
    private float hpOrbBaseSize = 109;

    public Hud() {
        // Wczytywanie tekstur
        panelDrewno = new Texture("ui/ramka.png");
        pustePaski = new Texture("ui/interfejs.png");
        monetyIcon = new Texture("ui/monety.png");
        background = new Texture("ui/tloDoPisania.png");

        // Tekstura kółka HP
        hpVial = new Texture("ui/—Pngtree—circle clipart red circle_5553126.png");
        hpRegion = new TextureRegion(hpVial);

        font = new BitmapFont();
        font.setColor(Color.WHITE);

        viewport = new ScreenViewport();
    }

    public void draw(SpriteBatch batch, Player player) {
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float screenW = viewport.getWorldWidth();

        // Obliczamy wymiary całego interfejsu po skalowaniu
        float scaledInterfejsW = pustePaski.getWidth() * SCALE_FACTOR;
        float scaledInterfejsH = pustePaski.getHeight() * SCALE_FACTOR;

        // Centrowanie interfejsu na dole ekranu
        float interfejsX = (screenW / 2f) - (scaledInterfejsW / 2f);
        float interfejsY = 0;

        // 1. WARSTWA: DREWIENKO (Tło pod wszystkim)
        batch.draw(panelDrewno, 0, 0, screenW, 45 * SCALE_FACTOR);

        // 2. WARSTWA: RAMKA INTERFEJSU (interfejs.png)
        // Rysujemy ją tutaj, aby służyła jako tło pod czerwone kółko
        batch.draw(pustePaski, interfejsX, -4 * SCALE_FACTOR, scaledInterfejsW, scaledInterfejsH);

        // --- 3. WARSTWA: ZDROWIE (ORB) - NA PIERWSZYM PLANIE ---

        float hpPct = (float) player.getHp() / player.getMaxHp();

        // Logika mapowania: 0 HP w kodzie = 20% wysokości na ekranie (płyn nie znika)
        float minPct = 0.20f;
        float visualHpPct = minPct + (hpPct * (1.0f - minPct));

        int texW = hpVial.getWidth();
        int texH = hpVial.getHeight();

        // Obliczamy fragment tekstury do wycięcia (od dołu do góry)
        int regionH = (int) (texH * visualHpPct);
        hpRegion.setRegion(0, texH - regionH, texW, regionH);

        // Rysowanie orba zdrowIA (skalowanie pozycji i rozmiaru)
        // Używamy Twoich współrzędnych debugX (244) i debugY (-29)
        batch.draw(hpRegion,
            interfejsX + (hpOffsetX * SCALE_FACTOR),
            interfejsY + (hpOffsetY * SCALE_FACTOR),
            hpOrbBaseSize * SCALE_FACTOR,
            (hpOrbBaseSize * visualHpPct) * SCALE_FACTOR);

        // 4. WARSTWA: ZŁOTO I MONETY (Rysowane na końcu, na wierzchu)
        float goldAreaX = interfejsX + (pustePaski.getWidth() - 170) * SCALE_FACTOR;

        batch.draw(background, goldAreaX, 12 * SCALE_FACTOR, 120 * SCALE_FACTOR, 20 * SCALE_FACTOR);
        batch.draw(monetyIcon, goldAreaX - (28 * SCALE_FACTOR), 10 * SCALE_FACTOR, 25 * SCALE_FACTOR, 25 * SCALE_FACTOR);

        font.getData().setScale(1.2f * SCALE_FACTOR);
        font.draw(batch, String.valueOf(player.getGold()), goldAreaX + (10f * SCALE_FACTOR), 28f * SCALE_FACTOR);

        batch.end();
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void dispose() {
        panelDrewno.dispose();
        pustePaski.dispose();
        monetyIcon.dispose();
        background.dispose();
        hpVial.dispose();
        font.dispose();
    }
}
