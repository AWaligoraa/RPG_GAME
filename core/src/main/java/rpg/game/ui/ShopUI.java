package rpg.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import rpg.game.entities.Item;
import rpg.game.entities.ItemType;

public class ShopUI {
    private TextureRegion windowRegion;
    private TextureRegion buyBtnRegion;
    private Array<Item> itemsForSale;
    private Rectangle[] buyHitboxes;
    private boolean isOpen = false;

    // NOWE POLE DO PAGINACJI
    private BitmapFont font;
    private int currentPage = 0;
    private final int ITEMS_PER_PAGE = 6;
    private Rectangle nextBtnHitbox;
    private Rectangle prevBtnHitbox;
    private Rectangle closeHitbox;

    public ShopUI(Texture shopSheet, Texture iconsSheet) {
        windowRegion = new TextureRegion(shopSheet, 390, 0, 130, 155);
        buyBtnRegion = new TextureRegion(shopSheet, 215, 333, 48, 22);

        font = FontFactory.createFont(20, Color.WHITE);
        closeHitbox = new Rectangle();
        nextBtnHitbox = new Rectangle();
        prevBtnHitbox = new Rectangle();

        itemsForSale = new Array<>();
        buyHitboxes = new Rectangle[6];
        for (int i = 0; i < 6; i++) buyHitboxes[i] = new Rectangle();

        // --- STRONA 1: Miecze i Zbroje (indeksy 0 - 5) ---
        itemsForSale.add(new Item("Tani miecz", new TextureRegion(iconsSheet, 32, 160, 32, 32), ItemType.WEAPON, 50, 10));
        itemsForSale.add(new Item("Mocny Miecz", new TextureRegion(iconsSheet, 64, 160, 32, 32), ItemType.WEAPON, 200, 17));
        itemsForSale.add(new Item("Miecz Krola", new TextureRegion(iconsSheet, 96, 160, 32, 32), ItemType.WEAPON, 500, 25));
        itemsForSale.add(new Item("Ostrze Lancelota", new TextureRegion(iconsSheet, 192, 160, 32, 32), ItemType.WEAPON, 1500, 50));
        itemsForSale.add(new Item("Zelazna Zbroja", new TextureRegion(iconsSheet, 128, 224, 32, 32), ItemType.ARMOR, 735, 40));
        itemsForSale.add(new Item("Pancerz Smoka", new TextureRegion(iconsSheet, 224, 224, 32, 32), ItemType.ARMOR, 1175, 60));

        // --- STRONA 2: Potki (indeksy 6 - 11) ---
        // Używam przykładowych koordynatów dla ikonek, dostosuj je do swojego arkusza Icons.png!
        itemsForSale.add(new Item("Mala Potka HP", new TextureRegion(iconsSheet, 0, 288, 32, 32), ItemType.HP_POTION, 20, 10));
        itemsForSale.add(new Item("Srednia Potka HP", new TextureRegion(iconsSheet, 128, 288, 32, 32), ItemType.HP_POTION, 50, 20));
        itemsForSale.add(new Item("Duza Potka HP", new TextureRegion(iconsSheet, 256, 288, 32, 32), ItemType.HP_POTION, 100, 100));
        itemsForSale.add(new Item("Mala Potka EXP", new TextureRegion(iconsSheet, 64, 288, 32, 32), ItemType.EXP_POTION, 150, 10));
        itemsForSale.add(new Item("Srednia Potka EXP", new TextureRegion(iconsSheet, 192, 288, 32, 32), ItemType.EXP_POTION, 300, 20));
        itemsForSale.add(new Item("Duza Potka EXP", new TextureRegion(iconsSheet, 320, 288, 32, 32), ItemType.EXP_POTION, 600, 100));

        itemsForSale.add(new Item("Helm podstawowy", new TextureRegion(iconsSheet, 32, 224, 32, 32), ItemType.HELMET, 400, 5));
        itemsForSale.add(new Item("Helm skorzany", new TextureRegion(iconsSheet, 64, 224, 32, 32), ItemType.HELMET, 550, 10));
        itemsForSale.add(new Item("Helm stalowy", new TextureRegion(iconsSheet, 96, 224, 32, 32), ItemType.HELMET, 800, 20));
        itemsForSale.add(new Item("Cichobiegi", new TextureRegion(iconsSheet, 64, 256, 32, 32), ItemType.BOOTS, 400, 5));
        itemsForSale.add(new Item("Stalowe Buty", new TextureRegion(iconsSheet, 96, 256, 32, 32), ItemType.BOOTS, 550, 10));
        itemsForSale.add(new Item("Tarcza Rycerza", new TextureRegion(iconsSheet, 0, 192, 32, 32), ItemType.SHIELD, 1600, 30));
    }

    // W ShopUI.java
    public void draw(SpriteBatch batch, float x, float y, com.badlogic.gdx.math.Vector3 mousePos) {
        batch.draw(windowRegion, x, y, 400, 520);
        Item hoveredItem = null;
        closeHitbox.set(x + 330, y + 480, 30, 30);
        for (int i = 0; i < 6; i++) buyHitboxes[i].set(0, 0, 0, 0);
        prevBtnHitbox.set(0, 0, 0, 0);
        nextBtnHitbox.set(0, 0, 0, 0);

        // Obliczamy które przedmioty narysować
        int startIndex = currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(itemsForSale.size, startIndex + ITEMS_PER_PAGE);

        for (int i = startIndex; i < endIndex; i++) {
            int screenIndex = i - startIndex; // Zawsze od 0 do 5 na ekranie
            int row = screenIndex / 3;
            int col = screenIndex % 3;

            float itemX = x + 67 + (col * 98);
            float itemY = y + 367 - (row * 188);

            Item currentItem = itemsForSale.get(i);

            // Ikona przedmiotu
            batch.draw(currentItem.getIcon(), itemX - 10, itemY + 40, 45, 45);

            // Sprawdzamy hover (czy myszka jest nad ikoną)
            if (mousePos.x >= itemX - 10 && mousePos.x <= itemX + 35 &&
                mousePos.y >= itemY + 40 && mousePos.y <= itemY + 85) {
                hoveredItem = currentItem;
            }

            // Złota cena
            font.setColor(com.badlogic.gdx.graphics.Color.GOLD);
            font.draw(batch, currentItem.getPrice() + " G", itemX - 5, itemY + 15);
            font.setColor(com.badlogic.gdx.graphics.Color.WHITE);

            // Przycisk BUY pod ikoną
            buyHitboxes[screenIndex].set(itemX - 20, itemY - 50, 65, 42);
            batch.draw(buyBtnRegion, buyHitboxes[screenIndex].x, buyHitboxes[screenIndex].y, buyHitboxes[screenIndex].width, buyHitboxes[screenIndex].height);
        }

        // RYSOWANIE PRZYCISKÓW ZMIANY STRON NA DOLE OKNA (To przez przypadek usunąłem!)
        if (currentPage > 0) {
            prevBtnHitbox.set(x + 25, y + 28, 48, 30);
            batch.draw(buyBtnRegion, prevBtnHitbox.x, prevBtnHitbox.y, prevBtnHitbox.width, prevBtnHitbox.height);
            font.draw(batch, "<-", prevBtnHitbox.x + 15, prevBtnHitbox.y + 20);
        }

        if (endIndex < itemsForSale.size) {
            nextBtnHitbox.set(x + 280, y + 28, 48, 30);
            batch.draw(buyBtnRegion, nextBtnHitbox.x, nextBtnHitbox.y, nextBtnHitbox.width, nextBtnHitbox.height);
            font.draw(batch, "->", nextBtnHitbox.x + 15, nextBtnHitbox.y + 20);
        }

        // RYSOWANIE TOOLTIPA (po pętli i przyciskach, żeby był na samym wierzchu)
        if (hoveredItem != null) {
            drawTooltip(batch, hoveredItem, mousePos.x + 15, mousePos.y + 15);
        }
    }

    private void drawTooltip(SpriteBatch batch, Item item, float tx, float ty) {
        // Prosta chmurka tekstowa (możesz tu dodać tło batch.draw() z czarnym kwadratem)
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        font.draw(batch, item.getName(), tx, ty + 20);

        font.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
        if (item.getType() == ItemType.WEAPON) {
            font.draw(batch, "DMG: " + item.getValue(), tx, ty);
        } else if (item.getType() == ItemType.HP_POTION) {
            font.draw(batch, "Daje: +" + item.getValue() + " HP", tx, ty);
        } else if (item.getType() == ItemType.EXP_POTION) {
            font.draw(batch, "Daje: +" + item.getValue() + " EXP", tx, ty);
        } else if (item.getType() == ItemType.ARMOR || item.getType() == ItemType.HELMET ||
            item.getType() == ItemType.BOOTS || item.getType() == ItemType.SHIELD) {
            int dmgReduction = item.getValue() / 10;
            font.draw(batch, "Obrona: +" + item.getValue(), tx, ty + 20);
            font.draw(batch, "Redukcja dmg: -" + dmgReduction, tx, ty);
        }
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);
    }

    // Metody do obsługi stron
    public void nextPage() { if ((currentPage + 1) * ITEMS_PER_PAGE < itemsForSale.size) currentPage++; }
    public void prevPage() { if (currentPage > 0) currentPage--; }
    public int getCurrentPage() { return currentPage; }
    public Rectangle getNextBtnHitbox() { return nextBtnHitbox; }
    public Rectangle getPrevBtnHitbox() { return prevBtnHitbox; }

    // Stare gettery
    public void setOpen(boolean open) { this.isOpen = open; }
    public boolean isOpen() { return isOpen; }
    public Array<Item> getItemsForSale() { return itemsForSale; }
    public Rectangle[] getBuyHitboxes() { return buyHitboxes; }
    public Rectangle getCloseHitbox() { return closeHitbox; }

    public void dispose() {
        font.dispose();
    }
}
