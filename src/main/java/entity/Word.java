package entity;

import java.util.List;

public class Word {

    private final String word;
    private final String meaning;
    private final List<DefinitionGroup> definitionGroups;

    public Word(String word, String meaning) {
        this(word, meaning, List.of());
    }

    public Word(
        String word,
        String meaning,
        List<DefinitionGroup> definitionGroups) {

        this.word = word;
        this.meaning = meaning;
        this.definitionGroups = List.copyOf(definitionGroups);
    }

    public String getMeaning() {
        return meaning;
    }

    public String getWord() {
        return word;
    }

    public List<DefinitionGroup> getDefinitionGroups() {
        if (definitionGroups == null) {
            return List.of();
        }

        return List.copyOf(definitionGroups);
    }
}
