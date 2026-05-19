package rpg.game.utils;

import java.util.ArrayList;
import java.util.List;

public class QuestState {
    // Zadanie z dziadkiem
    private boolean grandfatherTalked = false;
    private boolean swordFound = false;
    private boolean completed = false;

    // Zadanie z bramą
    private boolean isForestUnlocked = false;
    private boolean mysteriousPersonTalked = false;

    private boolean gateKeyFound = false;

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

    public boolean isGateKeyFound() { return gateKeyFound; }
    public void setGateKeyFound(boolean found) { this.gateKeyFound = found; }

    public List<String> getActiveObjectives() {
        List<String> objectives = new ArrayList<>();

        if (grandfatherTalked && !swordFound) {
            objectives.add("Znajdz Stary Miecz na zachodzie");
        } else if (grandfatherTalked && swordFound && !completed) {
            objectives.add("Wroc do dziadka");
        }

        if (mysteriousPersonTalked && !gateKeyFound) {
            objectives.add("Znajdz klucz na cmentarzu");
        } else if (mysteriousPersonTalked && gateKeyFound && !isForestUnlocked) {
            objectives.add("Wroc do tajemniczej osoby");
        }

        return objectives;
    }
}
