package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeckFactory {

    public Deck create(List<Word> words){
        return new Deck(words);
    }

    public Deck create(Map<String, String> input){
        Object[] inputKeys = input.keySet().toArray();
        List<Word> words = new ArrayList<>();
        for (Object key : inputKeys) {
            Word word = new Word((String) key, input.get(key));
            words.add(word);
        }
        return new Deck(words);
    }
}
