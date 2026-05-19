package rpg.game.controllers;

import com.badlogic.gdx.math.Vector3;
import rpg.game.entities.Item;
import rpg.game.entities.Player;
import rpg.game.ui.Hud;
import rpg.game.ui.ShopUI;

public class ShopController {

    private final ShopUI shopUI;
    private final Hud hud;

    public ShopController(ShopUI shopUI, Hud hud) {
        this.shopUI = shopUI;
        this.hud = hud;
    }

    public void handleBuyAction(Vector3 mousePos, Player player) {
        if (shopUI.getNextBtnHitbox().contains(mousePos.x, mousePos.y)) {
            shopUI.nextPage();
            return;
        }

        if (shopUI.getPrevBtnHitbox().contains(mousePos.x, mousePos.y)) {
            shopUI.prevPage();
            return;
        }

        int startIndex = shopUI.getCurrentPage() * 6;

        for (int i = 0; i < 6; i++) {
            int actualItemIndex = startIndex + i;
            if (actualItemIndex >= shopUI.getItemsForSale().size) {
                break;
            }

            if (shopUI.getBuyHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                Item item = shopUI.getItemsForSale().get(actualItemIndex);
                buyItem(item, player);
            }
        }
    }

    private void buyItem(Item item, Player player) {
        if (player.getGold() < item.getPrice()) {
            System.out.println("BLAD: Za malo zlota!");
            return;
        }

        if (!player.getInventory().addItem(item)) {
            System.out.println("BLAD: Brak miejsca w plecaku!");
            return;
        }

        player.removeGold(item.getPrice());
        System.out.println("Kupiono: " + item.getName());
    }

    public void handleSellAction(Vector3 mousePos, Player player) {
        for (int i = 0; i < hud.getSlotHitboxes().length; i++) {
            if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                sellItem(i, player);
                return;
            }
        }
    }

    private void sellItem(int slotIndex, Player player) {
        Item itemToSell = player.getInventory().getItem(slotIndex);
        if (itemToSell == null) {
            return;
        }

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
