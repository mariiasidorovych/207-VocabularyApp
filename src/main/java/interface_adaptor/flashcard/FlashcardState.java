package interface_adaptor.flashcard;

/**
 * The state for the Flashcard View Model.
 */
public class FlashcardState {

    private String display = "";
    private boolean showingDefinitions;

    public void setDisplay(String display) {
        this.display = display;
    }

    public String getDisplay() {
        return display;
    }

    public void setShowingDefinitions(boolean showingDefinitions) {
        this.showingDefinitions = showingDefinitions;
    }

    public boolean isShowingDefinitions() {
        return showingDefinitions;
    }
}
