package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Word;
import entity.DefinitionGroup;
import use_case.save_vocab.DictionaryLookupDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

            Map<String, List<String>> groupedDefinitions =
                    new LinkedHashMap<>();

            String foundWord = searchedWord;

            for (JsonElement entryElement : entries) {
                JsonObject entry = entryElement.getAsJsonObject();

                if (entry.has("word") && !entry.get("word").isJsonNull()) {
                    foundWord = entry.get("word").getAsString();
                }

                JsonArray meanings = entry.getAsJsonArray("meanings");

                if (meanings == null) {
                    continue;
                }

                for (JsonElement meaningElement : meanings) {
                    JsonObject meaning = meaningElement.getAsJsonObject();

                    if (!meaning.has("partOfSpeech")
                            || meaning.get("partOfSpeech").isJsonNull()) {
                        continue;
                    }

                    String partOfSpeech =
                            meaning.get("partOfSpeech").getAsString();

                    if (partOfSpeech.isBlank()) {
                        continue;
                    }

                    JsonArray definitions =
                            meaning.getAsJsonArray("definitions");

                    if (definitions == null) {
                        continue;
                    }

                    List<String> definitionList =
                            groupedDefinitions.computeIfAbsent(
                                    partOfSpeech,
                                    key -> new ArrayList<>()
                            );

                    for (JsonElement definitionElement : definitions) {
                        if (definitionList.size() >= 2) {
                            break;
                        }

                        JsonObject definitionObject =
                                definitionElement.getAsJsonObject();

                        if (!definitionObject.has("definition")
                                || definitionObject.get("definition").isJsonNull()) {
                            continue;
                        }

                        String definition = definitionObject
                                .get("definition")
                                .getAsString();

                        if (!definition.isBlank()
                                && !definitionList.contains(definition)) {
                            definitionList.add(definition);
                        }
                    }
                }
            }

            if (groupedDefinitions.isEmpty()) {
                return Optional.empty();
            }


            List<DefinitionGroup> definitionGroups = new ArrayList<>();

            for (Map.Entry<String, List<String>> group
                : groupedDefinitions.entrySet()) {

                if (!group.getValue().isEmpty()) {
                    definitionGroups.add(
                        new DefinitionGroup(
                            group.getKey(),
                            group.getValue()
                        )
                    );
                }
            }


            StringBuilder formattedMeaning = new StringBuilder();

            for (Map.Entry<String, List<String>> group
                    : groupedDefinitions.entrySet()) {

                if (group.getValue().isEmpty()) {
                    continue;
                }

                String part = group.getKey();

                String heading = Character.toUpperCase(part.charAt(0))
                        + part.substring(1);

                formattedMeaning.append(heading).append("\n");

                for (String definition : group.getValue()) {
                    formattedMeaning.append("• ")
                            .append(definition)
                            .append("\n");
                }

                formattedMeaning.append("\n");
            }

            if (formattedMeaning.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(
                new Word(
                    foundWord,
                    formattedMeaning.toString().trim(),
                    definitionGroups
                )
            );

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
