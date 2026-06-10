package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.player.Player;
import rpg.game.quest.OrcCampQuest;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.utils.GameConfig;
import rpg.game.world.MapHandler;

// Straznik przy bramie do lasu - wpuszcza gracza do obozu orkow.
public class ForestGuardNpc extends NPC {
    private static final int SPRITE_ROW = 8;
    private static final int SPRITE_COL = 0;

    public ForestGuardNpc(float x, float y, String message, TextureRegion[][] sprites) {
        super(sprites[SPRITE_ROW][SPRITE_COL], x, y, message);
    }

    // Cala logika dialogu straznika jest w OrcCampQuest.
    @Override
    public void interact(GameScreen gameScreen, Player player, MapHandler mapHandler) {
        gameScreen.getQuestState().getQuest(OrcCampQuest.class).talkToGuard(gameScreen, player);
    }

    @Override
    public boolean shouldShowQuestMarker(QuestState questState, Player player) {
        OrcCampQuest quest = questState.getQuest(OrcCampQuest.class);
        return questState.isForestUnlocked()
            && player.getLevel() >= GameConfig.ORC_CAMP_REQUIRED_LEVEL
            && !quest.isStarted()
            && !quest.isCompleted();
    }
}
