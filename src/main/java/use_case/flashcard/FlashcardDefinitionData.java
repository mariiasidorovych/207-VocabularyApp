package use_case.flashcard;

import java.util.List;

public class FlashcardDefinitionData {

  private final String partOfSpeech;
  private final List<String> definitions;

  public FlashcardDefinitionData(
      String partOfSpeech,
      List<String> definitions) {
    this.partOfSpeech = partOfSpeech;
    this.definitions = List.copyOf(definitions);
  }

  public String getPartOfSpeech() {
    return partOfSpeech;
  }

  public List<String> getDefinitions() {
    return definitions;
  }
}
