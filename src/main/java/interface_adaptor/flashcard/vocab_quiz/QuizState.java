package interface_adaptor.flashcard.vocab_quiz;

import java.util.ArrayList;
import java.util.List;

public class QuizState {
    private String question = "";
    private List<String> options = new ArrayList<>();
    private String feedback = "";
    private boolean answered = false;
    private boolean finished = false;
    private String scoreText = "";
    private String error = "";

    public String getQuestion() { return question; }
    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) {
        this.options = options;
    }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public boolean isAnswered() { return answered; }
    public void setAnswered(boolean answered) {
        this.answered = answered;
    }

    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public String getScoreText() { return scoreText; }
    public void setScoreText(String scoreText) {
        this.scoreText = scoreText;
    }

    public String getError() { return error; }
    public void setError(String error) {
        this.error = error;
    }
}
