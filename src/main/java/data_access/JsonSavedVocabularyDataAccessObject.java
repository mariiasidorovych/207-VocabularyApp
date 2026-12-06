package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import entity.Deck;
import entity.DeckFactory;
import entity.Word;
import use_case.flashcard.FlashcardDataAccessInterface;
import use_case.save_vocab.SavedVocabularyDataAccessInterface;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonSavedVocabularyDataAccessObject
        implements SavedVocabularyDataAccessInterface, FlashcardDataAccessInterface {

    private final InMemorySavedVocabularyDataAccessObject storage =
            new InMemorySavedVocabularyDataAccessObject();

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Path filePath;

    public JsonSavedVocabularyDataAccessObject() {
        this(Path.of("data", "saved-vocabulary.json"));
    }

    public JsonSavedVocabularyDataAccessObject(Path filePath) {
        this.filePath = filePath;
        loadWords();
    }

    @Override
    public boolean saveWord(Word word) {
        boolean saved = storage.saveWord(word);

        if (saved) {
            writeWords();
        }

        return saved;
    }

    @Override
    public List<Word> getSavedWords() {
        return storage.getSavedWords();
    }

    private void loadWords() {
        if (!Files.exists(filePath)) {
            return;
        }

        Type listType = new TypeToken<List<Word>>() {
        }.getType();

        try (Reader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            List<Word> words = gson.fromJson(reader, listType);

            if (words != null) {
                for (Word word : words) {
                    storage.saveWord(word);
                }
            }

        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException(
                    "Could not load saved vocabulary", exception);
        }
    }

    private void writeWords() {
        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    filePath,
                    gson.toJson(storage.getSavedWords()),
                    StandardCharsets.UTF_8
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not save vocabulary", exception);
        }
    }

    @Override
    public Deck retrieveSavedWords() {
        List<Word> savedWords = this.getSavedWords();
        DeckFactory deckFactory = new DeckFactory();
        return deckFactory.create(savedWords);
    }
}
