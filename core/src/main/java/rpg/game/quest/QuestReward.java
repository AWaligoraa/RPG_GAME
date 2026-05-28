package rpg.game.quest;

import rpg.game.player.Player;

// Nagroda za ukonczenie questa: exp i zloto w jednym obiekcie.
public class QuestReward {
    private final int exp;
    private final int gold;

    private QuestReward(int exp, int gold) {
        this.exp = exp;
        this.gold = gold;
    }

    public static QuestReward of(int exp, int gold) {
        return new QuestReward(exp, gold);
    }

    public void applyTo(Player player) {
        player.addExp(exp);
        player.addGold(gold);
    }

    public String getNotificationText() {
        return "Quest skonczony EXP: " + exp + " | GOLD: " + gold;
    }
}
