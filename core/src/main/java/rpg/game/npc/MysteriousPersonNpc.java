package rpg.game.npc;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import rpg.game.player.Player;
import rpg.game.quest.GraveyardQuest;
import rpg.game.quest.QuestState;
import rpg.game.screens.GameScreen;
import rpg.game.world.MapHandler;

// NPC od questa z kluczem i otwieraniem przejscia do lasu.
public class MysteriousPersonNpc extends NPC {
    private static final int SPRITE_ROW = 4;
    private static final int SPRITE_COL = 0;

    public MysteriousPersonNpc(float x, float y, String message, TextureRegion[][] sprites) {
        super(sprites[SPRITE_ROW][SPRITE_COL], x, y, message);
    }

    @Override
    public void interact(GameScreen gameScreen, Player player, MapHandler mapHandler) {
        gameScreen.getQuestState().getQuest(GraveyardQuest.class).talkToMysteriousPerson(gameScreen);
    }

    @Override
    public boolean shouldShowQuestMarker(QuestState questState, Player player) {
        GraveyardQuest quest = questState.getQuest(GraveyardQuest.class);
        return !quest.isStarted() && !quest.isCompleted();
    }
}
