package data_access;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import entity.QuizResult;
import entity.Word;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;
import use_case.vocab_quiz.QuizDataAccessInterface;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JsonQuizDataAccessObject implements QuizDataAccessInterface {
    private final List<QuizResult> quizResults = new ArrayList<>();
    private final InMemoryQuizDataAccessObject storage;
    private final Path filePath;
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (value, type, context) ->
                            new JsonPrimitive(value.toString()))
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonDeserializer<LocalDateTime>) (json, type, context) ->
                            LocalDateTime.parse(json.getAsString()))
            .create();

    public JsonQuizDataAccessObject(SavedVocabularyDataAccessInterface savedVocabulary) {
        this(savedVocabulary, Path.of("data", "quiz-results.json"));
    }

    public JsonQuizDataAccessObject(SavedVocabularyDataAccessInterface savedVocabulary,
                                    Path filePath) {
        this.storage = new InMemoryQuizDataAccessObject(savedVocabulary);
        this.filePath = filePath;
        loadResults();
    }

    @Override
    public List<Word> getSavedWords() {
        return storage.getSavedWords();
    }

    @Override
    public void saveQuizResult(QuizResult result) {
        storage.saveQuizResult(result);
        writeResults();
    }

    public List<QuizResult> getQuizResults() {
        return storage.getQuizResults();
    }

    private void loadResults() {
        if (!Files.exists(filePath)) {
            return;
        }

        Type listType = new TypeToken<List<QuizResult>>() {
        }.getType();

        try (Reader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            List<QuizResult> results = gson.fromJson(reader, listType);

            if (results != null) {
                for (QuizResult result : results) {
                    storage.saveQuizResult(result);
                }
            }

        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Could not load quiz results", exception);
        }
    }

    private void writeResults() {
        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    filePath,
                    gson.toJson(storage.getQuizResults()),
                    StandardCharsets.UTF_8
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not save quiz results", exception);
        }
    }
}
