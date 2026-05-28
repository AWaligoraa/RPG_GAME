package rpg.game.quest;

// Jeden wpis widoczny w trackerze: tytul questa i aktualny cel.
public class QuestTrackerEntry {
    private final String title;
    private final String objective;

    public QuestTrackerEntry(String title, String objective) {
        this.title = title;
        this.objective = objective;
    }

    public String getTitle() {
        return title;
    }

    public String getObjective() {
        return objective;
    }
}
