package rpg.game.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import rpg.game.entities.Player;

public class Hud {
    private Texture panelDrewno; // ramka.png
    private Texture pustePaski;  // interfejs.png
    private Texture monetyIcon; // monety.png
    private Texture background;     // tloDopisania.png
    private com.badlogic.gdx.graphics.g2d.BitmapFont font;
    private com.badlogic.gdx.utils.viewport.Viewport viewport;

    public Hud() {
        // Wczytujemy Twoje przygotowane grafiki
        panelDrewno = new Texture("ui/ramka.png");
        pustePaski = new Texture("ui/interfejs.png");
        monetyIcon = new Texture("ui/monety.png");
        background = new Texture("ui/tloDoPisania.png");

        font = new com.badlogic.gdx.graphics.g2d.BitmapFont();
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        font.getData().setScale(1.2f);

        // Tworzymy macierz, która pilnuje, by UI było zawsze w tym samym miejscu ekranu
        viewport = new com.badlogic.gdx.utils.viewport.ScreenViewport();
    }

    public void draw(SpriteBatch batch, Player player) {
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float screenW = viewport.getWorldWidth();
        float screenH = viewport.getWorldHeight();

        // 1. Drewienko na dole (rozciągnięte na całą szerokość świata)
        batch.draw(panelDrewno, 0, 0, screenW, 45);

        // 2. Interfejs (paski) wyśrodkowany
        float interfejsX = (screenW / 2f) - (pustePaski.getWidth() / 2f);
        batch.draw(pustePaski, interfejsX, -4);

        // --- KLUCZOWA ZMIANA: POZYCJONOWANIE RELATYWNE ---

        // Zamiast 765, bierzemy koniec pasków (interfejsX + szerokość) i dodajemy mały odstęp (np. 20px)
        float goldAreaX = interfejsX + pustePaski.getWidth() - 170;
        float goldAreaY = 10f;

        // Tło pod złoto
        batch.draw(background, goldAreaX, goldAreaY + 2, 120, 20);

        // Ikona monet (pozycja względem goldAreaX)
        batch.draw(monetyIcon, goldAreaX - 28, goldAreaY, 25, 25);

        // Tekst (pozycja względem goldAreaX)
        font.draw(batch, String.valueOf(player.getGold()), goldAreaX + 10f, goldAreaY + 18f);

        batch.end();
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true); // Centruje kamerę
    }

    public void dispose() {
        panelDrewno.dispose(); //
        pustePaski.dispose();  //
        monetyIcon.dispose();
        background.dispose();
        font.dispose();
    }

}
