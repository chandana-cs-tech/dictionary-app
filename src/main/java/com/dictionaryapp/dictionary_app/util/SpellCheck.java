package com.dictionaryapp.dictionary_app.util;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class SpellCheck {

    /**
     * Return up to N best suggestions using Levenshtein distance
     */
    public List<String> getTopSuggestions(String input, List<String> candidates, int maxSuggestions, int maxDistance) {
        if (input == null || input.isBlank() || candidates == null || candidates.isEmpty()) return Collections.emptyList();

        String lower = input.toLowerCase();

        Map<String, Integer> scores = new HashMap<>();
        for (String cand : candidates) {
            if (cand == null || cand.isBlank()) continue;
            int d = levenshtein(lower, cand.toLowerCase());
            if (d <= maxDistance) {
                scores.put(cand, d);
            }
        }

        return scores.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String,Integer>, Integer>comparing(Map.Entry::getValue)
                        .thenComparing(Map.Entry::getKey))
                .limit(maxSuggestions)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /** Levenshtein distance */
    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }
        return dp[a.length()][b.length()];
    }
}

