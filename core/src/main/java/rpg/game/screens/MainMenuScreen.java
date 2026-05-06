package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import rpg.game.MyGDXGame;

public class MainMenuScreen implements Screen {

    private final MyGDXGame game;
    private Stage stage;

    private Texture backgroundTexture;
    private Texture buttonTexture;
    private BitmapFont customFont;

    public MainMenuScreen(final MyGDXGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());

        //obsluga myszki
        Gdx.input.setInputProcessor(stage);

        // tło
        backgroundTexture = new Texture(Gdx.files.internal("screens/menu/background_menu.png"));
        Image backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        // grafika przycisków
        buttonTexture = new Texture(Gdx.files.internal("screens/menu/button.png"));
        buttonTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(new TextureRegion(buttonTexture));

        // czcionka
        customFont = new BitmapFont();
        // Zmuszamy teksturę czcionki, by nie używała "wygładzania" (antyaliasingu)
        customFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        customFont.getData().setScale(2.0f);

        // styl przyciskow
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY); // Ciemniejszy przy kliknięciu
        buttonStyle.over = buttonDrawable.tint(Color.valueOf("eeeeee")); // Lekko inny kolor po najechaniu myszką
        buttonStyle.font = customFont;

        // tabela na przyciski
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // tworzenie przyciskow
        TextButton newGameBtn = new TextButton("Nowa Gra", buttonStyle);
        TextButton loadGameBtn = new TextButton("Wczytaj Gre", buttonStyle);
        TextButton exitBtn = new TextButton("Wyjscie", buttonStyle);

        // akcje
        newGameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // Zmieniamy ekran na GameScreen
                game.setScreen(new GameScreen(game));

                // Czyścimy pamięć menu, bo już go nie potrzebujemy
                dispose();
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // dodawanie przyciskow do tabeli
        table.add(newGameBtn).width(450).height(100).padBottom(20);
        table.row(); // nowy wiersz w tabeli

        table.add(loadGameBtn).width(450).height(100).padBottom(20);
        table.row();

        table.add(exitBtn).width(450).height(100);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1f);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        backgroundTexture.dispose();
        buttonTexture.dispose();
        customFont.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
