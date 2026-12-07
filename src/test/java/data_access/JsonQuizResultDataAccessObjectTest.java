package data_access;

import entity.QuizResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonQuizResultDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void quizResultsPersistAfterReloading() {
        Path file = tempDir.resolve("quiz-results.json");
        LocalDateTime takenAt = LocalDateTime.of(2026, 12, 7, 12, 30);

        // First app session: save a quiz result
        JsonQuizResultDataAccessObject firstSession =
                new JsonQuizResultDataAccessObject(file);

        firstSession.saveQuizResult(new QuizResult(3, 4, takenAt));

        // Second app session: create a fresh DAO
        JsonQuizResultDataAccessObject secondSession =
                new JsonQuizResultDataAccessObject(file);

        // The saved result must still exist, with the same data
        List<QuizResult> results = secondSession.getQuizResults();

        assertEquals(1, results.size());
        assertEquals(3, results.get(0).getScore());
        assertEquals(4, results.get(0).getTotalQuestions());
        assertEquals(takenAt, results.get(0).getTakenAt());
    }

    @Test
    void multipleResultsAreKeptInOrder() {
        Path file = tempDir.resolve("quiz-results.json");

        // First app session: save two quiz results
        JsonQuizResultDataAccessObject firstSession =
                new JsonQuizResultDataAccessObject(file);

        firstSession.saveQuizResult(
                new QuizResult(2, 4, LocalDateTime.of(2026, 12, 6, 10, 0)));
        firstSession.saveQuizResult(
                new QuizResult(4, 4, LocalDateTime.of(2026, 12, 7, 10, 0)));

        // Second app session: both results must be loaded, oldest first
        JsonQuizResultDataAccessObject secondSession =
                new JsonQuizResultDataAccessObject(file);

        List<QuizResult> results = secondSession.getQuizResults();

        assertEquals(2, results.size());
        assertEquals(2, results.get(0).getScore());
        assertEquals(4, results.get(1).getScore());
    }

    @Test
    void noFileMeansNoResults() {
        Path file = tempDir.resolve("quiz-results.json");

        // No quiz has been saved yet, so the file does not exist
        JsonQuizResultDataAccessObject dataAccess =
                new JsonQuizResultDataAccessObject(file);

        assertTrue(dataAccess.getQuizResults().isEmpty());
    }
}