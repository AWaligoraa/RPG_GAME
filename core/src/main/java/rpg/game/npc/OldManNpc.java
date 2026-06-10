package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.player.Player;
import rpg.game.quest.OldManQuest;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// NPC od questa ze Starym Mieczem.
public class OldManNpc extends NPC {
    private static final int SPRITE_ROW = 10;
    private static final int SPRITE_COL = 0;

    public OldManNpc(float x, float y, String message, TextureRegion[][] sprites) {
        super(sprites[SPRITE_ROW][SPRITE_COL], x, y, message);
    }

    @Override
    public void interact(GameScreen gameScreen, Player player, MapHandler mapHandler) {
        gameScreen.getQuestState().getQuest(OldManQuest.class).talkToOldMan(gameScreen);
    }

    @Override
    public boolean shouldShowQuestMarker(QuestState questState, Player player) {
        OldManQuest quest = questState.getQuest(OldManQuest.class);
        return !quest.isStarted() && !quest.isCompleted();
    }
}
