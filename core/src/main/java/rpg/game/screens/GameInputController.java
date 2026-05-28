package rpg.game.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;
import rpg.game.player.Player;
import rpg.game.shop.ShopController;
import rpg.game.ui.Hud;
import rpg.game.ui.dialog.DialogUI;
import rpg.game.ui.inventory.InventoryUI;
import rpg.game.ui.shop.ShopUI;
import rpg.game.utils.GameMode;

// Obsluguje klawiature i mysz dla glownego ekranu gry.
// GameScreen pyta tylko, czy input zostal obsluzony, a szczegoly sa tutaj.
class GameInputController {
    private static final int[] HOTBAR_SLOT_KEYS = {
        Input.Keys.NUM_1, Input.Keys.NUM_2, Input.Keys.NUM_3,
        Input.Keys.NUM_4, Input.Keys.NUM_5, Input.Keys.NUM_6
    };

    private final GameScreen screen;
    private final Player player;
    private final Hud hud;
    private final InventoryUI inventoryUI;
    private final DialogUI dialogUI;
    private final ShopUI shopUI;
    private final ShopController shopController;

    GameInputController(
        GameScreen screen,
        Player player,
        Hud hud,
        InventoryUI inventoryUI,
        DialogUI dialogUI,
        ShopUI shopUI,
        ShopController shopController
    ) {
        this.screen = screen;
        this.player = player;
        this.hud = hud;
        this.inventoryUI = inventoryUI;
        this.dialogUI = dialogUI;
        this.shopUI = shopUI;
        this.shopController = shopController;
    }

    // Obsluguje klawisze dzialajace w wielu trybach gry: ESC, I, C, hotbar.
    boolean handleGlobalInput() {
        GameMode mode = screen.getMode();

        if (mode == GameMode.GAME_OVER) {
            return false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {

            if (mode == GameMode.MESSAGE && dialogUI.isVisible()) {
                screen.hideMessage();
                return true;
            }

            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                if (mode == GameMode.SHOP) {
                    screen.closeShop();
                    return true;
                } else if (mode == GameMode.INVENTORY) {
                    screen.toggleInventory();
                    return true;
                } else if (mode == GameMode.PLAYING) {
                    screen.returnToMainMenu();
                    return true;
                }
            }
        }

        if (mode == GameMode.PLAYING) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
                hud.toggleStatsPanel();
                return true;
            }

            if (useHotbarWithKeyAndMouseCombo()) {
                return true;
            }

            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                return useHotbarSlotAtMouse();
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.I) && (mode == GameMode.PLAYING || mode == GameMode.INVENTORY)) {
            screen.toggleInventory();
            return true;
        }

        return false;
    }

    // Obsluguje klikniecia w sklepie: kupno, sprzedaz i zamkniecie okna.
    void handleShopInput() {
        Vector3 mousePos = getHudMousePosition();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {

            if (shopUI.getCloseHitbox().contains(mousePos.x, mousePos.y)) {
                screen.closeShop();
                return;
            }
            shopController.handleBuyAction(mousePos, player);
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            shopController.handleSellAction(mousePos, player);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            screen.closeShop();
        }
    }

    // Obsluguje wybor opcji w oknie dialogowym.
    void handleMessageInput() {
        if (dialogUI.handleKeyboardSelection()) {
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            screen.hideMessage();
        }
    }

    // Uzywa przedmiotu z hotbara i odswieza inventory po zmianie.
    private void usePotionFromHotbar(int hotbarSlot) {
        player.useItem(hotbarSlot);
        inventoryUI.refresh(player);
    }

    // Pozwala uzyc hotbara kombinacja: numer slota + lewy przycisk myszy.
    private boolean useHotbarWithKeyAndMouseCombo() {
        boolean lmbJustPressed = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        boolean lmbHeld = Gdx.input.isButtonPressed(Input.Buttons.LEFT);

        for (int i = 0; i < HOTBAR_SLOT_KEYS.length; i++) {
            boolean keyJustPressed = Gdx.input.isKeyJustPressed(HOTBAR_SLOT_KEYS[i]);
            boolean keyHeld = Gdx.input.isKeyPressed(HOTBAR_SLOT_KEYS[i]);

            if ((lmbJustPressed && keyHeld) || (keyJustPressed && lmbHeld)) {
                usePotionFromHotbar(i);
                return true;
            }
        }
        return false;
    }

    // Sprawdza, czy klik myszy trafil w ktorys slot hotbara.
    private boolean useHotbarSlotAtMouse() {
        Vector3 mousePos = getHudMousePosition();

        for (int i = 0; i < hud.getSlotHitboxes().length; i++) {
            if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                usePotionFromHotbar(i);
                return true;
            }
        }

        return false;
    }

    // Zamienia pozycje myszy z okna gry na wspolrzedne HUD/stage.
    private Vector3 getHudMousePosition() {
        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        hud.getViewport().unproject(mousePos);
        return mousePos;
    }
}
