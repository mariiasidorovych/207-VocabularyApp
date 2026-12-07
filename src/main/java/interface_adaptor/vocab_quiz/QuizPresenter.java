package interface_adaptor.vocab_quiz;

import use_case.vocab_quiz.QuizOutputBoundary;
import use_case.vocab_quiz.QuizOutputData;

public class QuizPresenter implements QuizOutputBoundary {
    private final QuizViewModel viewModel;

    public QuizPresenter(QuizViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentQuestion(QuizOutputData data) {
        QuizState state = viewModel.getState();
        int questionNumber = state.isFinished()
            ? 1
            : state.getCurrentQuestion() + 1;

        state.setCurrentQuestion(questionNumber);
        state.setTotalQuestions(data.getTotalQuestions());
        state.setQuestion(data.getQuestion());
        state.setOptions(data.getOptions());
        state.setFeedback("");
        state.setAnswered(false);
        state.setFinished(false);
        state.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void presentAnswerResult(QuizOutputData data) {
        QuizState state = viewModel.getState();
        state.setAnswered(true);
        if (data.isLastAnswerCorrect()) {
            state.setFeedback("Correct!");
        } else {
            state.setFeedback("Incorrect. The answer is: " + data.getCorrectDefinition());
        }
        viewModel.firePropertyChanged();
    }

    @Override
    public void presentFinalScore(QuizOutputData data) {
        QuizState state = viewModel.getState();
        state.setFinished(true);
        state.setScoreText(data.getScore() + " / " + data.getTotalQuestions());
        viewModel.firePropertyChanged();
    }

    @Override
    public void presentError(String message) {
        QuizState state = viewModel.getState();
        state.setError(message);
        viewModel.firePropertyChanged();
    }
}
