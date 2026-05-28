package rpg.game.ui.dialog;

import com.badlogic.gdx.Gdx;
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
import com.badlogic.gdx.Input;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import rpg.game.ui.FontFactory;

import java.util.ArrayList;
import java.util.List;

public class DialogUI {
    private static final float PANEL_WIDTH = 800f;
    private static final float PANEL_HEIGHT = 262f;
    private static final float ICON_SIZE = 42f;
    private static final float SIDE_PADDING = 20f;
    private static final float ROW_HEIGHT = 46f;
    private static final float BACKGROUND_ALPHA = 0.82f;
    private static final Color GOLD = new Color(1f, 0.78f, 0.25f, 1f);

    private final Stage stage;
    private final Table rootTable;
    private final Table dialogBox;
    private final Label messageLabel;
    private final Table optionsTable;

    private static final int[] OPTION_KEYS = {
        Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3,
        Input.Keys.NUM_4, Input.Keys.NUM_5, Input.Keys.NUM_6,
        Input.Keys.NUM_7, Input.Keys.NUM_8, Input.Keys.NUM_9
    };

    private boolean isVisible = false;
    private Runnable closeAction;
    private DialogOption[] currentOptions = new DialogOption[0];

    private final BitmapFont font;
    private final TextButton.TextButtonStyle optionStyle;
    private final TextButton.TextButtonStyle exitOptionStyle;

    private final Texture backgroundTexture;
    private final Texture bubbleTexture;
    private final Texture separatorTexture;
    private final Texture closeTexture;

    public DialogUI() {
        stage = new Stage(new ScreenViewport());

        font = FontFactory.createFont(30, Color.WHITE);

        backgroundTexture = loadUiTexture("ui/dialog/TloDialogi.png");
        bubbleTexture = loadUiTexture("ui/dialog/chmurkaDialog.png");
        separatorTexture = loadUiTexture("ui/dialog/seperatorDialog.png");
        closeTexture = loadUiTexture("ui/dialog/wyjscieDialog.png");

        Label.LabelStyle messageStyle = new Label.LabelStyle(font, Color.WHITE);

        optionStyle = createOptionStyle(Color.WHITE, GOLD);
        exitOptionStyle = createOptionStyle(GOLD, Color.WHITE);

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.bottom();
        rootTable.padBottom(48f);

        dialogBox = new Table();
        dialogBox.setBackground(drawable(backgroundTexture));
        dialogBox.setColor(1f, 1f, 1f, BACKGROUND_ALPHA);
        dialogBox.pad(16f, SIDE_PADDING, 14f, SIDE_PADDING);

        messageLabel = new Label("", messageStyle);
        messageLabel.setWrap(true);
        messageLabel.setAlignment(Align.left);

        Table headerRow = new Table();
        headerRow.left();
        headerRow.add(new Image(drawable(bubbleTexture))).width(ICON_SIZE).height(ICON_SIZE).padRight(22f);
        headerRow.add(messageLabel).growX().left();

        optionsTable = new Table();
        optionsTable.left().top();

        dialogBox.add(headerRow).growX().height(50f).row();
        addSeparator(dialogBox, 5f, 7f);
        dialogBox.add(optionsTable).growX().top().left();

        rootTable.add(dialogBox).width(PANEL_WIDTH).height(PANEL_HEIGHT);
        rootTable.setVisible(false);
        stage.addActor(rootTable);
    }

    public void show(String message, DialogOption... options) {
        messageLabel.setText(message);
        optionsTable.clearChildren();

        List<DialogOption> validOptions = new ArrayList<>();
        for (DialogOption option : options) {
            if (option != null && option.getText() != null) {
                validOptions.add(option);
            }
        }
        currentOptions = validOptions.toArray(new DialogOption[0]);

        for (int i = 0; i < currentOptions.length; i++) {
            DialogOption option = currentOptions[i];
            addOption(i + 1, option.getText(), option.getAction());
        }

        isVisible = true;
        rootTable.setVisible(true);
    }

    public boolean handleKeyboardSelection() {
        if (!isVisible || currentOptions.length == 0) {
            return false;
        }

        int limit = Math.min(currentOptions.length, OPTION_KEYS.length);
        for (int i = 0; i < limit; i++) {
            if (Gdx.input.isKeyJustPressed(OPTION_KEYS[i])) {
                selectOption(i);
                return true;
            }
        }
        return false;
    }

    private void selectOption(int index) {
        DialogOption option = currentOptions[index];
        if (option.getAction() != null) {
            option.getAction().run();
        } else if (isExitOption(option.getText()) && closeAction != null) {
            closeAction.run();
        }
    }

    public void hide() {
        isVisible = false;
        rootTable.setVisible(false);
        currentOptions = new DialogOption[0];
    }

    public boolean isVisible() { return isVisible; }
    public Stage getStage() { return stage; }
    public void setCloseAction(Runnable closeAction) { this.closeAction = closeAction; }

    public void render(float delta) {
        if (isVisible) {
            stage.act(delta);
            stage.draw();
        }
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        font.dispose();
        backgroundTexture.dispose();
        bubbleTexture.dispose();
        separatorTexture.dispose();
        closeTexture.dispose();
    }

    private void addOption(int number, String text, Runnable action) {
        boolean exit = isExitOption(text);

        Table row = new Table();
        row.left();
        row.add(new Image(drawable(exit ? closeTexture : bubbleTexture)))
            .width(ICON_SIZE)
            .height(ICON_SIZE)
            .padRight(18f);

        TextButton optionButton = new TextButton(number + ". " + text, exit ? exitOptionStyle : optionStyle);
        optionButton.getLabel().setAlignment(Align.left);
        optionButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (action != null) {
                    action.run();
                } else if (exit && closeAction != null) {
                    closeAction.run();
                }
            }
        });

        row.add(optionButton).growX().height(ROW_HEIGHT).left();
        optionsTable.add(row).growX().height(ROW_HEIGHT).left().row();
        addSeparator(optionsTable, 4f, 4f);
    }

    private void addSeparator(Table table, float topPad, float bottomPad) {
        table.add(new Image(drawable(separatorTexture)))
            .growX()
            .height(3f)
            .padTop(topPad)
            .padBottom(bottomPad)
            .row();
    }

    private boolean isExitOption(String text) {
        String lower = text.toLowerCase();
        return lower.contains("nie")
            || lower.contains("zamknij")
            || lower.contains("odej")
            || lower.contains("wyj");
    }

    private TextButton.TextButtonStyle createOptionStyle(Color color, Color overColor) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = color;
        style.overFontColor = overColor;
        style.downFontColor = GOLD;
        return style;
    }

    private Texture loadUiTexture(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    private TextureRegionDrawable drawable(Texture texture) {
        return new TextureRegionDrawable(new TextureRegion(texture));
    }
}
