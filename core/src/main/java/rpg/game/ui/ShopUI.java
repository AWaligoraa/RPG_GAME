package rpg.game.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.entities.Item;
import rpg.game.entities.Player;

public class ShopUI {
    private TextureRegion windowRegion;
    private TextureRegion buyBtnRegion;
    private Array<Item> itemsForSale;
    private Rectangle[] buyHitboxes;
    private boolean isOpen = false;

    public ShopUI(Texture shopSheet, Texture iconsSheet) {
        // Wycinamy trzecie okno od lewej na podstawie linijki
        // X=495, Y=10, Szerokość=230, Wysokość=295
        windowRegion = new TextureRegion(shopSheet, 390, 0, 130, 155);

        // Wycinamy zielony przycisk BUY (okolice X=215, Y=333)
        buyBtnRegion = new TextureRegion(shopSheet, 215, 333, 48, 22);

        itemsForSale = new Array<>();
        buyHitboxes = new Rectangle[6];
        for (int i = 0; i < 6; i++) buyHitboxes[i] = new Rectangle();

        // Przykładowe przedmioty wycięte z dołu arkusza
        itemsForSale.add(new Item("Tani miecz", new TextureRegion(iconsSheet, 32, 160, 32, 32), "WEAPON", 50));
        itemsForSale.add(new Item("Ostrze twojego starego", new TextureRegion(iconsSheet, 128, 160, 32, 32), "ARMOR", 275));
        itemsForSale.add(new Item("Ostrze na twojego starego", new TextureRegion(iconsSheet, 192, 160, 32, 32), "ARMOR", 735));
        itemsForSale.add(new Item("Ostrze ", new TextureRegion(iconsSheet, 224, 160, 32, 32), "ARMOR", 1175));
        itemsForSale.add(new Item("Ostrze nieskonczonosci", new TextureRegion(iconsSheet, 258, 160, 32, 32), "ARMOR", 1015));
        itemsForSale.add(new Item("Miecz", new TextureRegion(iconsSheet, 288, 160, 32, 32), "ARMOR", 1275));
    }

    public void draw(SpriteBatch batch, float x, float y) {
        batch.draw(windowRegion, x, y, 400, 520);

        for (int i = 0; i < itemsForSale.size; i++) {
            int row = i / 3;
            int col = i % 3;
            float itemX = x + 67 + (col * 98);
            float itemY = y + 367 - (row * 188);

            // Ikona przedmiotu
            batch.draw(itemsForSale.get(i).icon, itemX - 10, itemY + 40, 45, 45);

            // Przycisk BUY pod ikoną
            buyHitboxes[i].set(itemX - 20, itemY - 50, 65, 42);
            batch.draw(buyBtnRegion, buyHitboxes[i].x, buyHitboxes[i].y, buyHitboxes[i].width, buyHitboxes[i].height);
        }
    }

    public void handlePurchase(com.badlogic.gdx.math.Vector3 mousePos, Player player) {
        for (int i = 0; i < itemsForSale.size; i++) {
            if (buyHitboxes[i].contains(mousePos.x, mousePos.y)) {
                Item item = itemsForSale.get(i);

                // Logika sprawdzania
                if (player.getGold() >= item.price) {
                    if (player.addItem(item)) {
                        player.removeGold(item.price);
                        System.out.println("SUKCES: Kupiono " + item.name);
                    } else {
                        System.out.println("BŁĄD: Brak miejsca w ekwipunku!");
                    }
                } else {
                    System.out.println("BŁĄD: Masz za mało złota! Cena: " + item.price);
                }
            }
        }
    }

    public void setOpen(boolean open) { this.isOpen = open; }
    public boolean isOpen() { return isOpen; }
}
