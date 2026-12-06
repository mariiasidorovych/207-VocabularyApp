package use_case.flashcard;

import java.util.List;

public class FlashcardOutputData {

    private final String definition;
    private final boolean showingDefinitions;
    private final List<FlashcardDefinitionData> definitionGroups;

    public FlashcardOutputData(String definition) {
        this(definition, false, List.of());
    }

    public FlashcardOutputData(
        String definition,
        boolean showingDefinitions,
        List<FlashcardDefinitionData> definitionGroups) {

        this.definition = definition;
        this.showingDefinitions = showingDefinitions;
        this.definitionGroups = List.copyOf(definitionGroups);
    }

    public String getDefinition() {
        return definition;
    }

    public boolean isShowingDefinitions() {
        return showingDefinitions;
    }

    public List<FlashcardDefinitionData> getDefinitionGroups() {
        return definitionGroups;
    }

    @Override
    public String toString() {
        return definition;
    }
}
