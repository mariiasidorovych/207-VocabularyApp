package use_case.vocab_quiz;

import entity.QuizResult;
import entity.Word;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuizInteractorTest {

    static class FakeDataAccess implements QuizDataAccessInterface {
        List<Word> words = new ArrayList<>();
        List<QuizResult> savedResults = new ArrayList<>();

        @Override
        public List<Word> getSavedWords() { return words; }

        @Override
        public void saveQuizResult(QuizResult result) { savedResults.add(result); }
    }

    static class FakePresenter implements QuizOutputBoundary {
        QuizOutputData lastQuestion;
        QuizOutputData lastAnswer;
        QuizOutputData finalScore;
        String error;

        @Override
        public void presentQuestion(QuizOutputData data) { lastQuestion = data; }

        @Override
        public void presentAnswerResult(QuizOutputData data) { lastAnswer = data; }

        @Override
        public void presentFinalScore(QuizOutputData data) { finalScore = data; }

        @Override
        public void presentError(String message) { error = message; }
    }

    private FakeDataAccess dao;
    private FakePresenter presenter;
    private QuizInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new FakeDataAccess();
        presenter = new FakePresenter();
        interactor = new QuizInteractor(dao, presenter);
        dao.words.add(new Word("benevolent", "kind and generous"));
        dao.words.add(new Word("ephemeral", "lasting a very short time"));
        dao.words.add(new Word("ubiquitous", "found everywhere"));
        dao.words.add(new Word("meticulous", "very careful about details"));
        dao.words.add(new Word("candid", "honest and straightforward"));
    }

    private int correctIndex() {
        return presenter.lastQuestion.getOptions()
                .indexOf(presenter.lastQuestion.getCorrectDefinition());
    }

    private int wrongIndex() {
        return (correctIndex() + 1) % presenter.lastQuestion.getOptions().size();
    }

    @Test
    void startQuiz_presentsQuestionWithFourOptions() {
        interactor.startQuiz(3);

        Assertions.assertEquals(4, presenter.lastQuestion.getOptions().size());
    }

    @Test
    void startQuiz_fewerThanFourWords_presentsError() {
        dao.words.subList(3, 5).clear();

        interactor.startQuiz(3);

        Assertions.assertNotNull(presenter.error);
    }

    @Test
    void submitAnswer_correct_incrementsScore() {
        interactor.startQuiz(3);

        interactor.submitAnswer(new QuizInputData(correctIndex()));

        Assertions.assertEquals(1, presenter.lastAnswer.getScore());
    }

    @Test
    void submitAnswer_wrong_keepsScore() {
        interactor.startQuiz(3);

        interactor.submitAnswer(new QuizInputData(wrongIndex()));

        Assertions.assertEquals(0, presenter.lastAnswer.getScore());
    }

    @Test
    void finishingQuiz_presentsFinalScoreAndSavesResult() {
        interactor.startQuiz(2);
        for (int i = 0; i < 2; i++) {
            interactor.submitAnswer(new QuizInputData(correctIndex()));
            interactor.nextQuestion();
        }

        Assertions.assertEquals(2, presenter.finalScore.getScore());
        Assertions.assertEquals(1, dao.savedResults.size());
    }
}