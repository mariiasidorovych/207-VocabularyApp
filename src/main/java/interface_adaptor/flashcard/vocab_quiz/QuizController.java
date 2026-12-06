package interface_adaptor.flashcard.vocab_quiz;

import use_case.vocab_quiz.QuizInputBoundary;
import use_case.vocab_quiz.QuizInputData;

public class QuizController {
    private final QuizInputBoundary interactor;

    public QuizController(QuizInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void start(int numQuestions) { interactor.startQuiz(numQuestions); }
    public void answer(int index) { interactor.submitAnswer(new QuizInputData(index)); }
    public void next() { interactor.nextQuestion(); }
}
