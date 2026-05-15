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
        for (int i = 0; i < shopUI.getItemsForSale().size; i++) {
            if (shopUI.getBuyHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                Item item = shopUI.getItemsForSale().get(i);

                if (player.getGold() >= item.price) {
                    if (player.getInventory().addItem(item)) {
                        player.removeGold(item.price);
                        System.out.println("Kupiono: " + item.name);
                    } else {
                        System.out.println("BŁĄD: Brak miejsca w plecaku!");
                    }
                } else {
                    System.out.println("BŁĄD: Za mało złota!");
                }
            }
        }
    }

    public void handleSellAction(Vector3 mousePos, Player player) {
        for (int i = 0; i < 6; i++) {
            if (hud.getSlotHitboxes()[i].contains(mousePos.x, mousePos.y)) {
                Item itemToSell = player.getInventory().getItem(i);
                if (itemToSell != null) {
                    int refund = itemToSell.price / 2;
                    player.addGold(refund);
                    player.getInventory().removeItem(i);
                    System.out.println("Sprzedano: " + itemToSell.name + " za " + refund + " G");
                }
            }
        }
    }
}
