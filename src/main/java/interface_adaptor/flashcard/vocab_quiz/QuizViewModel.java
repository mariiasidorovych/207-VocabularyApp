package interface_adaptor.flashcard.vocab_quiz;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class QuizViewModel {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private QuizState state = new QuizState();

    public QuizState getState() { return state; }
    public void setState(QuizState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
