package data_access;

import entity.Word;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonSavedVocabularyDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void savedWordsPersistAfterReloading() {
        Path file = tempDir.resolve("vocabulary.json");

        // First app session: save a word
        JsonSavedVocabularyDataAccessObject firstSession =
                new JsonSavedVocabularyDataAccessObject(file);

        Word word = new Word("clean", "Free from dirt");

        assertTrue(firstSession.saveWord(word));

        // Second app session: create a fresh DAO
        JsonSavedVocabularyDataAccessObject secondSession =
                new JsonSavedVocabularyDataAccessObject(file);

        // The saved word must still exist
        assertEquals(1, secondSession.getSavedWords().size());
        assertEquals(
                "clean",
                secondSession.getSavedWords().get(0).getWord()
        );

        // Duplicates should be rejected after reloading
        assertFalse(secondSession.saveWord(word));
    }
}
