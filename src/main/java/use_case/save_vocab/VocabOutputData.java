package use_case.save_vocab;

import entity.DefinitionGroup;
import java.util.List;

public class VocabOutputData {

  private final String word;
  private final String meaning;
  private final List<DefinitionGroup> definitionGroups;

  public VocabOutputData(String word, String meaning) {
    this(word, meaning, List.of());
  }

  public VocabOutputData(
      String word,
      String meaning,
      List<DefinitionGroup> definitionGroups) {

    this.word = word;
    this.meaning = meaning;
    this.definitionGroups = List.copyOf(definitionGroups);
  }

  public String getWord() {
    return word;
  }

  public String getMeaning() {
    return meaning;
  }

  public List<DefinitionGroup> getDefinitionGroups() {
    return definitionGroups;
  }
}
