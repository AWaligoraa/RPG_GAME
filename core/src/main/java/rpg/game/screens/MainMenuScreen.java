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
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import rpg.game.MyGDXGame;
import rpg.game.save.SaveManager;
import rpg.game.ui.FontFactory;

public class MainMenuScreen implements Screen {

    private final MyGDXGame game;
    private Stage stage;

    private Texture backgroundTexture;
    private Texture buttonTexture;
    private BitmapFont customFont;
    private BitmapFont messageFont;
    private Label statusLabel;
    private TextButton loadGameBtn;

    public MainMenuScreen(final MyGDXGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());

        Gdx.input.setInputProcessor(stage);

        backgroundTexture = new Texture(Gdx.files.internal("screens/menu/background_menu.png"));
        Image backgroundImage = new Image(backgroundTexture);
        backgroundImage.setFillParent(true);
        stage.addActor(backgroundImage);

        buttonTexture = new Texture(Gdx.files.internal("screens/menu/button.png"));
        buttonTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(new TextureRegion(buttonTexture));

        customFont = FontFactory.createFont(42, Color.WHITE);
        messageFont = FontFactory.createFont(24, Color.valueOf("ffcc66"));

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY);
        buttonStyle.over = buttonDrawable.tint(Color.valueOf("eeeeee"));
        buttonStyle.font = customFont;
        buttonStyle.disabled = buttonDrawable.tint(Color.DARK_GRAY);
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.disabledFontColor = Color.LIGHT_GRAY;

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        TextButton newGameBtn = new TextButton("Nowa Gra", buttonStyle);
        loadGameBtn = new TextButton("Wczytaj Gre", buttonStyle);
        TextButton exitBtn = new TextButton("Wyjscie", buttonStyle);

        newGameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SaveManager.deleteSave();
                game.setScreen(new GameScreen(game));
                dispose();
            }
        });

        loadGameBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!SaveManager.hasSave()) {
                    showStatus("Brak zapisanej gry.");
                    return;
                }
                game.setScreen(new GameScreen(game, SaveManager.load()));
                dispose();
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        table.add(newGameBtn).width(450).height(100).padBottom(20);
        table.row();
        table.add(loadGameBtn).width(450).height(100).padBottom(20);
        table.row();
        table.add(exitBtn).width(450).height(100).row();

        Label.LabelStyle statusStyle = new Label.LabelStyle(messageFont, Color.valueOf("ffcc66"));
        statusLabel = new Label("", statusStyle);
        table.add(statusLabel).padTop(16f);

        refreshLoadButton();
    }

    private void refreshLoadButton() {
        boolean hasSave = SaveManager.hasSave();
        loadGameBtn.setDisabled(!hasSave);
        if (hasSave) {
            showStatus("Zapisana gra jest dostepna.");
        } else {
            showStatus("");
        }
    }

    private void showStatus(String text) {
        statusLabel.setText(text);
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
        messageFont.dispose();
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
