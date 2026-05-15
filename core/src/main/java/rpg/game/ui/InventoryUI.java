package rpg.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.scenes.scene2d.Group; // NOWY IMPORT
import rpg.game.entities.Inventory;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class InventoryUI {
    private Stage stage;
    private Table rootTable;
    private Table gridTable;
    private Group equipGroup; // Grupa na pola postaci
    private boolean isVisible = false;

    private Texture inventorySheet;
    private TextureRegion windowRegion;
    private Rectangle[] slotHitboxes;

    // Zmienne do "Drag and Drop" (kliknij-odłóż)
    private int selectedInvSlot = -1;
    private int selectedEqSlot = -1;

    public InventoryUI() {
        stage = new Stage(new ScreenViewport());

        inventorySheet = new Texture(Gdx.files.internal("ui/Equipment.png"));
        windowRegion = new TextureRegion(inventorySheet, 10, 0, 160, 85);

        Table inventoryWindow = new Table();
        inventoryWindow.setBackground(new TextureRegionDrawable(windowRegion));
        inventoryWindow.padLeft(155).padTop(53).padRight(25).padBottom(25);

        // NOWE: Dodajemy grupę na sloty postaci (na lewej stronie)
        equipGroup = new Group();
        inventoryWindow.addActor(equipGroup);

        gridTable = new Table();
        inventoryWindow.add(gridTable).top().left();

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setVisible(false);
        rootTable.add(inventoryWindow).width(480).height(255).expand().center();

        slotHitboxes = new Rectangle[Inventory.INVENTORY_SIZE];
        for (int i = 0; i < slotHitboxes.length; i++) slotHitboxes[i] = new Rectangle();

        stage.addActor(rootTable);
    }

    public void refresh(final Player player) {
        gridTable.clearChildren();
        equipGroup.clearChildren(); // Czyścimy postać przy odświeżaniu

        // --- 1. RYSOWANIE PÓL NA POSTACI (EQUIPMENT) ---
        // Tablica koordynatów [X, Y] dla poszczególnych części ciała (Hełm, Zbroja, Buty, Broń, Tarcza)
        // Jeśli sloty nie trafiają w grafikę, lekko zmień te wartości!
        float[][] equipCoords = {
            {70, 165}, // 0: Hełm (Środek góra)
            {70, 115}, // 1: Zbroja (Środek)
            {70, 70},  // 2: Buty (Środek dół)
            {120, 119},// 3: Broń (Prawa ręka na grafice)
            {20, 119}  // 4: Tarcza (Lewa ręka na grafice)
        };

        for (int i = 0; i < 5; i++) {
            final int eqIndex = i;
            Item eqItem = player.getInventory().getEquipment(eqIndex);

            Table eqCell = new Table();
            eqCell.setTouchable(Touchable.enabled);
            // Ustawiamy sztywne miejsce na grafice
            eqCell.setBounds(equipCoords[i][0], equipCoords[i][1], 36, 36);

            if (eqItem != null) {
                eqCell.add(new Image(eqItem.icon)).expand().fill();
            }

            eqCell.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleSlotClick(player, -1, eqIndex);
                }
            });
            equipGroup.addActor(eqCell);
        }

        // --- 2. RYSOWANIE PÓL W PLECAKU ---
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            final int invIndex = i;
            Item item = player.getInventory().getItem(invIndex);

            Table slotCell = new Table();
            slotCell.setTouchable(Touchable.enabled);

            if (item != null) {
                slotCell.add(new Image(item.icon)).expand().fill();
            }

            slotCell.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    handleSlotClick(player, invIndex, -1);
                }
            });

            gridTable.add(slotCell).width(32).height(32).pad(8).fill();
            if ((invIndex + 1) % 4 == 0) gridTable.row();
        }

        rootTable.validate();
        updateHitboxes();
    }

    // --- NOWA LOGIKA ZARZĄDZANIA KLIKNIĘCIAMI (Plecak <-> Postać) ---
    private void handleSlotClick(Player player, int invIndex, int eqIndex) {
        Inventory inv = player.getInventory();
        boolean isInvClick = (invIndex != -1);
        Item clickedItem = isInvClick ? inv.getItem(invIndex) : inv.getEquipment(eqIndex);

        // KROK 1: Jeśli nic nie mamy zaznaczone, a kliknięty slot nie jest pusty - łapiemy go
        if (selectedInvSlot == -1 && selectedEqSlot == -1) {
            if (clickedItem != null) {
                if (isInvClick) selectedInvSlot = invIndex;
                else selectedEqSlot = eqIndex;
                System.out.println("Złapano przedmiot.");
            }
            return;
        }

        // KROK 2: Jeśli coś już trzymamy, próbujemy zamienić
        if (selectedInvSlot != -1) {
            // Trzymamy item z plecaka
            if (isInvClick) inv.swapItems(selectedInvSlot, invIndex); // Plecak <-> Plecak
            else inv.swapInventoryWithEquip(selectedInvSlot, eqIndex); // Plecak <-> Postać
        } else if (selectedEqSlot != -1) {
            // Trzymamy założony item
            if (isInvClick) inv.swapInventoryWithEquip(invIndex, selectedEqSlot); // Postać <-> Plecak
            // (Zablokowałem Postać <-> Postać, bo nie ma to sensu logicznego)
        }

        // Reset i odświeżenie grafiki
        selectedInvSlot = -1;
        selectedEqSlot = -1;
        refresh(player);
    }

    private void updateHitboxes() {
        float winX = rootTable.getX() + (rootTable.getWidth() - 480) / 2f;
        float winY = rootTable.getY() + (rootTable.getHeight() - 255) / 2f;
        float startX = winX + 155 + 8;
        float startY = winY + 255 - 53 - 32 - 8;

        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            int row = i / 4;
            int col = i % 4;
            float x = startX + (col * 48);
            float y = startY - (row * 48);
            slotHitboxes[i].set(x, y, 32, 32);
        }
    }

    public void checkHudClicks(Hud hud, Player player) {
        if (Gdx.input.isButtonJustPressed(com.badlogic.gdx.Input.Buttons.LEFT)) {
            com.badlogic.gdx.math.Vector3 mousePos = new com.badlogic.gdx.math.Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            hud.getViewport().unproject(mousePos);

            for (int i = 0; i < 6; i++) {
                if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                    // Wykorzystujemy nową uniwersalną funkcję!
                    handleSlotClick(player, i, -1);
                    return;
                }
            }
        }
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
    public Rectangle[] getSlotHitboxes() { return slotHitboxes; }
}
