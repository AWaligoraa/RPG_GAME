package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.world.MapHandler;

// NPC sklepu. Odpowiada za dialog i otwieranie ShopUI.
public class MerchantNpc extends NPC {
    private static final int SPRITE_ROW = 1;
    private static final int SPRITE_COL = 0;

    public MerchantNpc(float x, float y, String message, TextureRegion[][] sprites) {
        super(sprites[SPRITE_ROW][SPRITE_COL], x, y, message);
    }

    @Override
    public void interact(GameScreen gameScreen, Player player, MapHandler mapHandler) {
        gameScreen.showConversation(
            "Witaj w moim sklepie! Chcesz obejrzec moje towary?",
            new DialogOption("Pokaz sklep", () -> {
                gameScreen.hideMessage();
                gameScreen.openShop();
            }),
            new DialogOption("Powiedz mi cos o tym miejscu.", () -> gameScreen.showConversation(
                "To spokojna okolica, dopoki nie probujesz isc dalej bez broni.",
                new DialogOption("Rozumiem", () -> gameScreen.hideMessage())
            )),
            new DialogOption("Nie dziekuje", () -> gameScreen.hideMessage())
        );
    }
}
