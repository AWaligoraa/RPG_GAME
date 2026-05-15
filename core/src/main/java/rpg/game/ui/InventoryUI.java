package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import rpg.game.entities.Inventory;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class InventoryUI {
    private Stage stage;
    private Table rootTable;
    private Table gridTable; // Wyciągnięte do klasy
    private TextureRegionDrawable slotBg; // Wyciągnięte do klasy
    private boolean isVisible = false;

    private Texture windowBgTexture;
    private Texture slotTexture;
    private BitmapFont font;

    public InventoryUI() {
        stage = new Stage(new ScreenViewport());

        windowBgTexture = new Texture(Gdx.files.internal("ui/tloDoPisania.png"));
        slotTexture = new Texture(Gdx.files.internal("ui/oneItemSlotToRepeat.png"));
        TextureRegion slotRegion = new TextureRegion(slotTexture, 0, 0, 32, 32);

        TextureRegionDrawable windowBg = new TextureRegionDrawable(new TextureRegion(windowBgTexture));
        slotBg = new TextureRegionDrawable(slotRegion);

        font = new BitmapFont();
        font.getData().setScale(1.5f);
        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);

        Table inventoryWindow = new Table();
        inventoryWindow.setBackground(windowBg);
        inventoryWindow.pad(20);

        Label invLabel = new Label("Ekwipunek", labelStyle);
        inventoryWindow.add(invLabel).padBottom(15).row();

        // Siatka przedmiotów jest teraz pusta na start
        gridTable = new Table();
        inventoryWindow.add(gridTable);

        // Panel prawy
        Table gearWindow = new Table();
        gearWindow.setBackground(windowBg);
        gearWindow.pad(20);
        Label gearLabel = new Label("Wyposazenie", labelStyle);
        gearWindow.add(gearLabel).padBottom(15).row();
        Table gearLayout = new Table();
        gearLayout.add(createGearSlot(slotBg, null)).width(48).height(48).padBottom(5).row();
        Table middleRow = new Table();
        middleRow.add(createGearSlot(slotBg, null)).width(48).height(48).padRight(5);
        middleRow.add(createGearSlot(slotBg, null)).width(48).height(48).padRight(5);
        middleRow.add(createGearSlot(slotBg, null)).width(48).height(48);
        gearLayout.add(middleRow).padBottom(5).row();
        gearLayout.add(createGearSlot(slotBg, null)).width(48).height(48).row();
        gearWindow.add(gearLayout);

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.center();
        rootTable.setVisible(false);
        rootTable.add(inventoryWindow).padRight(30);
        rootTable.add(gearWindow);

        stage.addActor(rootTable);
    }

    public void refresh(Player player) {
        gridTable.clearChildren(); // Czyścimy stare ikonki!
        int cols = 6;
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            Stack slotStack = new Stack();
            slotStack.add(new Image(slotBg));

            Item item = player.getInventory().getItem(i);
            if (item != null) {
                slotStack.add(new Image(item.icon));
            }

            gridTable.add(slotStack).width(48).height(48).pad(5);
            if ((i + 1) % cols == 0) {
                gridTable.row();
            }
        }
    }

    private Stack createGearSlot(TextureRegionDrawable bg, Item item) {
        Stack stack = new Stack();
        stack.add(new Image(bg));
        if (item != null) stack.add(new Image(item.icon));
        return stack;
    }

    public void toggleVisibility() {
        isVisible = !isVisible;
        rootTable.setVisible(isVisible);
        // Usunięte ustawianie inputu!
    }

    public boolean isVisible() { return isVisible; }
    public Stage getStage() { return stage; } // Dodany getter na Stage

    public void render(float delta) {
        if (isVisible) {
            stage.act(delta);
            stage.draw();
        }
    }
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    public void dispose() { stage.dispose(); windowBgTexture.dispose(); slotTexture.dispose(); font.dispose(); }
}
