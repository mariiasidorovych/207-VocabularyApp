package interface_adaptor.vocab_quiz;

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
    private int currentQuestion = 0;
    private int totalQuestions = 0;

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

    public int getCurrentQuestion() {
        return currentQuestion;
    }

    public void setCurrentQuestion(int currentQuestion) {
        this.currentQuestion = currentQuestion;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

}