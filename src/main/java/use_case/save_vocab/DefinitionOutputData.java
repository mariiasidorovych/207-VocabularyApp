package use_case.save_vocab;

import java.util.List;

public class DefinitionOutputData {

  private final String partOfSpeech;
  private final List<String> definitions;

  public DefinitionOutputData(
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
