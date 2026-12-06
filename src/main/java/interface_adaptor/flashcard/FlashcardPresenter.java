package interface_adaptor.flashcard;

import use_case.flashcard.FlashcardDefinitionData;
import use_case.flashcard.FlashcardOutputBoundary;
import use_case.flashcard.FlashcardOutputData;

import java.util.List;
import java.util.Locale;

public class FlashcardPresenter implements FlashcardOutputBoundary {

    private final FlashcardViewModel viewModel;

    public FlashcardPresenter(FlashcardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void changeCard(FlashcardOutputData outputData) {
        FlashcardState state = viewModel.getState();

        if (outputData.isShowingDefinitions()) {
            state.setDisplay(
                formatDefinitions(
                    outputData.getDefinitionGroups(),
                    outputData.getDefinition()
                )
            );
            state.setShowingDefinitions(true);
        } else {
            state.setDisplay(outputData.getDefinition());
            state.setShowingDefinitions(false);
        }

        viewModel.notifyStateChanged();
    }

    private String formatDefinitions(
        List<FlashcardDefinitionData> groups,
        String fallbackMeaning) {

        StringBuilder result = new StringBuilder();

        for (FlashcardDefinitionData group : groups) {
            if (group.getDefinitions().isEmpty()) {
                continue;
            }

            String category = group.getPartOfSpeech();

            if (category == null || category.isBlank()) {
                category = "Meaning";
            } else {
                category = category.substring(0, 1)
                    .toUpperCase(Locale.ROOT)
                    + category.substring(1)
                    .toLowerCase(Locale.ROOT);
            }

            if (result.length() > 0) {
                result.append("\n\n");
            }

            result.append(category);

            for (String definition : group.getDefinitions()) {
                result.append("\n• ").append(definition);
            }
        }

        if (result.length() == 0) {
            result.append("Meaning\n• ");

            if (fallbackMeaning == null || fallbackMeaning.isBlank()) {
                result.append("No definitions available.");
            } else {
                result.append(fallbackMeaning);
            }
        }

        return result.toString();
    }
}
