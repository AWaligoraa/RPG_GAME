package rpg.game.utils;

public class QuestState {
    // Zadanie z dziadkiem
    private boolean grandfatherTalked = false;
    private boolean swordFound = false;
    private boolean completed = false;

    // Tutaj w przyszłości dodasz kolejne zadania, np:
    // private int ratsKilled = 0;
    // private boolean bossDefeated = false;

    // Gettery i Settery
    public boolean isGrandfatherTalked() { return grandfatherTalked; }
    public void setGrandfatherTalked(boolean talked) { this.grandfatherTalked = talked; }

    public boolean isSwordFound() { return swordFound; }
    public void setSwordFound(boolean found) { this.swordFound = found; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
