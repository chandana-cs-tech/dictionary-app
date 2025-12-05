package com.dictionaryapp.dictionary_app.service;

import com.dictionaryapp.dictionary_app.util.SpellCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class DictionaryService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final SpellCheck spellCheck;

    private final List<String> candidateWords = Collections.synchronizedList(new ArrayList<>());

    private static final String DICT_API = "https://api.dictionaryapi.dev/api/v2/entries/en/";
    private static final String WORD_LIST_API = "https://random-word-api.herokuapp.com/all";

    @Autowired
    public DictionaryService(SpellCheck spellCheck) {
        this.spellCheck = spellCheck;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadCandidateWords() {
        try {
            String[] words = restTemplate.getForObject(WORD_LIST_API, String[].class);
            if (words != null && words.length > 0) {
                candidateWords.clear();
                candidateWords.addAll(Arrays.asList(words));
                System.out.println("Loaded " + words.length + " candidate words for spellcheck.");
            } else {
                System.out.println("Candidate word list empty.");
            }
        } catch (Exception e) {
            System.out.println("Failed to preload candidate words: " + e.getMessage());
        }
    }

    /**
     * Returns a map:
     *  - "result": List (dictionaryapi.dev response) or empty list
     *  - "spellcheck": List<String> suggestions when result empty
     */
    public Map<String, Object> getWordData(String word) {
        Map<String, Object> out = new HashMap<>();
        if (word == null || word.isBlank()) {
            out.put("result", Collections.emptyList());
            return out;
        }

        try {
            String url = DICT_API + word.toLowerCase();
            Object[] response = restTemplate.getForObject(url, Object[].class);
            if (response != null && response.length > 0) {
                out.put("result", Arrays.asList(response));
                return out;
            }
        } catch (Exception ignored) {
            // API call failed or word not found -> continue to suggestions
        }

        out.put("result", Collections.emptyList());
        List<String> suggestions = spellCheck.getTopSuggestions(word, candidateWords, 3, 2);
        if (suggestions != null && !suggestions.isEmpty()) {
            out.put("spellcheck", suggestions);
        }
        return out;
    }
}
