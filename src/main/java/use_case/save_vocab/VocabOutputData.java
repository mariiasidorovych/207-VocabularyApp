package use_case.save_vocab;

public class VocabOutputData {

  private final String word;
  private final String meaning;

  public VocabOutputData(String word, String meaning) {
    this.word = word;
    this.meaning = meaning;
  }

  public String getWord() {
    return word;
  }

  public String getMeaning() {
    return meaning;
  }
}
