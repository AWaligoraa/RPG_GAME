package rpg.game.controllers;

import com.badlogic.gdx.math.Vector3;
import rpg.game.entities.Inventory;
import rpg.game.entities.Item;
import rpg.game.entities.Player;
import rpg.game.ui.Hud;
import rpg.game.ui.InventoryUI;
import rpg.game.ui.ShopUI;

public class ShopController {

    private final ShopUI shopUI;
    private final Hud hud;

    public ShopController(ShopUI shopUI, Hud hud) {
        this.shopUI = shopUI;
        this.hud = hud;
    }

    public void handleBuyAction(Vector3 mousePos, Player player) {
        // 1. Sprawdzamy czy gracz kliknął zmianę strony
        if (shopUI.getNextBtnHitbox().contains(mousePos.x, mousePos.y)) {
            shopUI.nextPage();
            return; // Zmieniono stronę, przerywamy kupowanie
        }
        if (shopUI.getPrevBtnHitbox().contains(mousePos.x, mousePos.y)) {
            shopUI.prevPage();
            return; // Zmieniono stronę, przerywamy kupowanie
        }

        // 2. Logika kupowania z uwzględnieniem obecnej strony
        int startIndex = shopUI.getCurrentPage() * 6;

        for (int i = 0; i < 6; i++) {
            int actualItemIndex = startIndex + i;

            // Zabezpieczenie: jeśli na ostatniej stronie jest mniej niż 6 przedmiotów
            if (actualItemIndex >= shopUI.getItemsForSale().size) break;

            if (shopUI.getBuyHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                // Pobieramy przedmiot z WŁAŚCIWEGO miejsca na pełnej liście
                Item item = shopUI.getItemsForSale().get(actualItemIndex);

                if (player.getGold() >= item.getPrice()) {
                    if (player.getInventory().addItem(item)) {
                        player.removeGold(item.getPrice());
                        System.out.println("Kupiono: " + item.getName());
                    } else {
                        System.out.println("BŁĄD: Brak miejsca w plecaku!");
                    }
                } else {
                    System.out.println("BŁĄD: Za mało złota!");
                }
            }
        }
    }

    public void handleSellAction(Vector3 mousePos, Player player, InventoryUI invUI) {
        // Sprawdzamy TYLKO 6 slotów paska HUD
        for (int i = 0; i < 6; i++) {
            // Rectangle.contains() działa poprawnie z unprojected mousePos
            if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                sellItem(i, player);
                return;
            }
        }
        // Usunęliśmy sprawdzanie invUI, bo chcesz, żeby nie działało w sklepie
    }

    private void sellItem(int slotIndex, Player player) {
        Item itemToSell = player.getInventory().getItem(slotIndex);
        if (itemToSell != null) {
            if (!itemToSell.isSellable()) {
                System.out.println("Tego przedmiotu nie mozna sprzedac.");
                return;
            }

            int refund = itemToSell.getPrice() / 2;
            player.addGold(refund);
            player.getInventory().removeItem(slotIndex);
            System.out.println("Sprzedano z slotu " + slotIndex + ": " + itemToSell.getName());
        }
    }
}
