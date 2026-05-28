package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.player.Player;
import rpg.game.screens.GameScreen;
import rpg.game.ui.dialog.DialogOption;
import rpg.game.world.MapHandler;

// Zwykly NPC bez specjalnej logiki questa lub sklepu.
public class GenericNpc extends NPC {
    private static final int SPRITE_ROW = 0;
    private static final int SPRITE_COL = 0;

    public GenericNpc(float x, float y, String message, TextureRegion[][] sprites) {
        super(sprites[SPRITE_ROW][SPRITE_COL], x, y, message);
    }

    @Override
    public void interact(GameScreen gameScreen, Player player, MapHandler mapHandler) {
        gameScreen.showConversation(
            getMessage(),
            new DialogOption("Odejdz", () -> gameScreen.hideMessage())
        );
    }
}
