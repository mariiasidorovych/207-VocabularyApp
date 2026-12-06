package use_case.vocab_quiz;

import entity.QuizQuestion;
import entity.QuizResult;
import entity.Word;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizInteractor implements QuizInputBoundary {
    private final QuizDataAccessInterface dataAccess;
    private final QuizOutputBoundary presenter;

    private List<QuizQuestion> questions;
    private int currentIndex;
    private int score;

    public QuizInteractor(QuizDataAccessInterface dataAccess, QuizOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void startQuiz(int numQuestions) {
        if (numQuestions < 1) {
            presenter.presentError("Choose at least 1 question.");
            return;
        }

        List<Word> words = dataAccess.getSavedWords();
        if (words.size() < 4) {
            presenter.presentError("Save at least 4 words before taking a quiz.");
            return;
        }
        int total = Math.min(numQuestions, words.size());
        questions = buildQuestions(words, total);
        currentIndex = 0;
        score = 0;
        presenter.presentQuestion(toOutput(questions.get(0), false));
    }

    @Override
    public void submitAnswer(QuizInputData input) {
        QuizQuestion q = questions.get(currentIndex);
        boolean correct = q.isCorrect(input.getSelectedIndex());
        if (correct) {
            score++;
        }
        presenter.presentAnswerResult(toOutput(q, correct));
    }

    @Override
    public void nextQuestion() {
        currentIndex++;
        if (currentIndex < questions.size()) {
            presenter.presentQuestion(toOutput(questions.get(currentIndex), false));
        } else {
            dataAccess.saveQuizResult(new QuizResult(score, questions.size(), LocalDateTime.now()));
            presenter.presentFinalScore(
                    new QuizOutputData(null, null, false, null, score, questions.size()));
        }
    }

    private List<QuizQuestion> buildQuestions(List<Word> words, int n) {
        List<Word> shuffled = new ArrayList<>(words);
        Collections.shuffle(shuffled);

        int count = n;
        if (count > shuffled.size()) {
            count = shuffled.size();
        }

        List<QuizQuestion> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Word correct = shuffled.get(i);

            List<String> options = new ArrayList<>();
            for (int j = 0; j < 4; j++) {
                options.add(shuffled.get((i + j) % shuffled.size()).getMeaning());
            }
            Collections.shuffle(options);

            questions.add(new QuizQuestion(correct.getWord(), options,
                    options.indexOf(correct.getMeaning())));
        }
        return questions;
    }

    private QuizOutputData toOutput(QuizQuestion q, boolean correct) {
        return new QuizOutputData(q.getQuestion(), q.getOptions(), correct,
                q.getCorrectDefinition(), score, questions.size());
    }
}