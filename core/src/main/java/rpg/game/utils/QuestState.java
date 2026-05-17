package rpg.game.utils;

public class QuestState {
    // Zadanie z dziadkiem
    private boolean grandfatherTalked = true;
    private boolean swordFound = true;
    private boolean completed = true;

    // Zadanie z bramą
    private boolean isForestUnlocked = false;
    private boolean mysteriousPersonTalked = false;

    // Gettery i Settery dla dziadka
    public boolean isGrandfatherTalked() { return grandfatherTalked; }
    public void setGrandfatherTalked(boolean talked) { this.grandfatherTalked = talked; }

    public boolean isSwordFound() { return swordFound; }
    public void setSwordFound(boolean found) { this.swordFound = found; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    // Gettery i Settery dla Tajemniczej Osoby
    public boolean isMysteriousPersonTalked() { return mysteriousPersonTalked; }
    public void setMysteriousPersonTalked(boolean talked) { this.mysteriousPersonTalked = talked; }

    // Gettery i Settery dla Bramy
    public boolean isForestUnlocked() { return isForestUnlocked; }
    public void setForestUnlocked(boolean unlocked) { this.isForestUnlocked = unlocked; }
}
