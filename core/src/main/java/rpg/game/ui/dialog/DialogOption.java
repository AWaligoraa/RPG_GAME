package rpg.game.ui.dialog;

public class DialogOption {
    private final String text;
    private final Runnable action;

    public DialogOption(String text, Runnable action) {
        this.text = text;
        this.action = action;
    }

    public String getText() {
        return text;
    }

    public Runnable getAction() {
        return action;
    }
}
