package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Word;
import use_case.save_vocab.DictionaryLookupDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

public class DictionaryApiDataAccessObject
        implements DictionaryLookupDataAccessInterface {

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public Optional<Word> lookupWord(String word) {
        if (word == null || word.isBlank()) {
            return Optional.empty();
        }

        String searchedWord = word.trim();
        String encodedWord = URLEncoder.encode(
                searchedWord, StandardCharsets.UTF_8
        ).replace("+", "%20");

        String url = "https://api.dictionaryapi.dev/api/v2/entries/en/"
                + encodedWord;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 404) {
                return Optional.empty();
            }

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Dictionary API error: " + response.statusCode()
                );
            }

            JsonArray entries = JsonParser.parseString(
                    response.body()
            ).getAsJsonArray();

            if (entries.isEmpty()) {
                return Optional.empty();
            }

            JsonObject entry = entries.get(0).getAsJsonObject();
            JsonArray meanings = entry.getAsJsonArray("meanings");

            if (meanings == null) {
                return Optional.empty();
            }

            for (JsonElement meaning : meanings) {
                JsonArray definitions = meaning.getAsJsonObject()
                        .getAsJsonArray("definitions");

                if (definitions != null && !definitions.isEmpty()) {
                    String definition = definitions.get(0)
                            .getAsJsonObject()
                            .get("definition")
                            .getAsString();

                    return Optional.of(new Word(
                            entry.get("word").getAsString(),
                            definition
                    ));
                }
            }

            return Optional.empty();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not connect to the dictionary API",
                    exception
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Dictionary lookup was interrupted",
                    exception
            );
        }
    }
}
