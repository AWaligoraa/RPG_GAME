package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import rpg.game.entities.Inventory;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class InventoryUI {
    private Stage stage;
    private Table rootTable;
    private Table gridTable;
    private Group equipGroup;
    private boolean isVisible = false;

    private Texture inventorySheet;
    private TextureRegion windowRegion;

    private int selectedInvSlot = -1;
    private int selectedEqSlot = -1;

    public InventoryUI() {
        stage = new Stage(new ScreenViewport());

        inventorySheet = new Texture(Gdx.files.internal("ui/Equipment.png"));
        windowRegion = new TextureRegion(inventorySheet, 10, 0, 160, 85);

        Table inventoryWindow = new Table();
        inventoryWindow.setBackground(new TextureRegionDrawable(windowRegion));
        inventoryWindow.padLeft(155).padTop(53).padRight(25).padBottom(25);

        equipGroup = new Group();
        inventoryWindow.addActor(equipGroup);

        gridTable = new Table();
        inventoryWindow.add(gridTable).top().left();

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setVisible(false);
        rootTable.add(inventoryWindow).width(480).height(255).expand().center();

        stage.addActor(rootTable);
    }

    public void refresh(final Player player) {
        gridTable.clearChildren();
        equipGroup.clearChildren();

        float[][] equipCoords = {
            {70, 165},
            {70, 115},
            {70, 70},
            {120, 119},
            {20, 119}
        };

        for (int i = 0; i < 5; i++) {
            final int eqIndex = i;
            Item eqItem = player.getInventory().getEquipment(eqIndex);

            Table eqCell = new Table();
            eqCell.setTouchable(Touchable.enabled);
            eqCell.setBounds(equipCoords[i][0], equipCoords[i][1], 36, 36);

            if (eqItem != null) {
                eqCell.add(new Image(eqItem.getIcon())).expand().fill();
            }

            eqCell.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleSlotClick(player, -1, eqIndex);
                }
            });
            equipGroup.addActor(eqCell);
        }

        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            final int invIndex = i;
            Item item = player.getInventory().getItem(invIndex);

            Table slotCell = new Table();
            slotCell.setTouchable(Touchable.enabled);

            if (item != null) {
                slotCell.add(new Image(item.getIcon())).expand().fill();
            }

            slotCell.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleSlotClick(player, invIndex, -1);
                }
            });

            gridTable.add(slotCell).width(32).height(32).pad(8).fill();
            if ((invIndex + 1) % 4 == 0) {
                gridTable.row();
            }
        }
    }

    private void handleSlotClick(Player player, int invIndex, int eqIndex) {
        Inventory inv = player.getInventory();
        boolean isInvClick = invIndex != -1;
        Item clickedItem = isInvClick ? inv.getItem(invIndex) : inv.getEquipment(eqIndex);

        if (selectedInvSlot == -1 && selectedEqSlot == -1) {
            if (clickedItem != null) {
                if (isInvClick) {
                    selectedInvSlot = invIndex;
                } else {
                    selectedEqSlot = eqIndex;
                }
                System.out.println("Zlapano przedmiot.");
            }
            return;
        }

        if (selectedInvSlot != -1) {
            if (isInvClick) {
                inv.swapItems(selectedInvSlot, invIndex);
            } else {
                inv.swapInventoryWithEquip(selectedInvSlot, eqIndex);
            }
        } else if (selectedEqSlot != -1) {
            if (isInvClick) {
                inv.swapInventoryWithEquip(invIndex, selectedEqSlot);
            }
        }

        selectedInvSlot = -1;
        selectedEqSlot = -1;
        refresh(player);
    }

    public void toggleVisibility() {
        isVisible = !isVisible;
        rootTable.setVisible(isVisible);
    }

    public boolean isVisible() { return isVisible; }
    public Stage getStage() { return stage; }
    public void render(float delta) { if (isVisible) { stage.act(delta); stage.draw(); } }
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    public void dispose() { stage.dispose(); if (inventorySheet != null) inventorySheet.dispose(); }
}
