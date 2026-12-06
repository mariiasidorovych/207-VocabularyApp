package interface_adaptor.save_vocab;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class VocabViewModel {

  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  private String word = "";
  private String meaning = "";
  private String message = "";
  private boolean error;

  public String getWord() {
    return word;
  }

  public String getMeaning() {
    return meaning;
  }

  public String getMessage() {
    return message;
  }

  public boolean isError() {
    return error;
  }

  public void setSearchResult(String word, String meaning) {
    this.word = word;
    this.meaning = meaning;
    this.message = "";
    this.error = false;
    notifyListeners();
  }

  public void setSearchFailure(String message) {
    this.word = "";
    this.meaning = "";
    this.message = message;
    this.error = true;
    notifyListeners();
  }

  public void setMessage(String message, boolean error) {
    this.message = message;
    this.error = error;
    notifyListeners();
  }

  public void addPropertyChangeListener(
      PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  private void notifyListeners() {
    support.firePropertyChange("state", null, this);
  }
}
