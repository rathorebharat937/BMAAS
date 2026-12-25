package com.bmaas.service.duplicate;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Text preprocessing utility for duplicate detection.
 * Handles tokenization, normalization, stop word removal, and n-gram generation.
 * 
 * Preprocessing Pipeline:
 * 1. Lowercase normalization
 * 2. Accent removal (Unicode NFD decomposition)
 * 3. Selective character preservation (keeps alphanumeric + technical symbols)
 * 4. Tokenization
 * 5. Stop word removal
 * 6. N-gram generation (unigrams, bigrams, character trigrams)
 * 
 * Technical identifiers (error codes, HTTP status, API routes, filenames) are preserved.
 */
public class TextPreprocessor {
    
    // Common English stop words (technical terms excluded)
    private static final Set<String> STOP_WORDS = Set.of(
        "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
        "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
        "to", "was", "will", "with", "i", "me", "my", "myself", "we",
        "our", "ours", "ourselves", "you", "your", "yours", "yourself",
        "yourselves", "him", "his", "himself", "she", "her", "hers",
        "herself", "they", "them", "their", "theirs", "themselves"
    );
    
    /**
     * Normalize and clean text: lowercase, remove accents, preserve technical identifiers.
     * 
     * Preserves:
     * - Error codes (e.g., ERR_404, NullPointerException)
     * - HTTP status codes (e.g., 404, 500)
     * - API routes (e.g., /api/users)
     * - Filenames and extensions (e.g., config.yml)
     * - Version numbers (e.g., v1.2.3)
     * 
     * @param text Input text
     * @return Normalized text with technical identifiers preserved
     */
    public static String normalize(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        
        // Lowercase
        text = text.toLowerCase();
        
        // Remove accents
        text = Normalizer.normalize(text, Normalizer.Form.NFD);
        text = text.replaceAll("\\p{M}", "");
        
        // Preserve technical patterns:
        // - Keep forward slashes for paths (/api/users)
        // - Keep dots for filenames and versions (config.yml, v1.2.3)
        // - Keep underscores for identifiers (ERR_404, user_id)
        // - Keep hyphens for compound words (time-out, check-in)
        // Replace other non-alphanumeric characters with space
        text = text.replaceAll("[^a-z0-9\\s/_.-]", " ");
        
        // Collapse multiple spaces but preserve single spaces
        text = text.replaceAll("\\s+", " ").trim();
        
        return text;
    }
    
    /**
     * Tokenize text into words.
     * Preserves technical identifiers as single tokens where appropriate.
     * 
     * @param text Input text
     * @return List of tokens
     */
    public static List<String> tokenize(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return Collections.emptyList();
        }
        
        return Arrays.stream(normalized.split("\\s+"))
                .filter(token -> !token.isEmpty())
                .filter(token -> token.length() > 0) // Additional safety
                .collect(Collectors.toList());
    }
    
    /**
     * Remove stop words from token list.
     * Preserves technical terms and identifiers.
     * 
     * @param tokens List of tokens
     * @return Filtered list without stop words
     */
    public static List<String> removeStopWords(List<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return Collections.emptyList();
        }
        
        return tokens.stream()
                .filter(token -> !STOP_WORDS.contains(token))
                .filter(token -> !token.isBlank()) // Remove any blank tokens
                .collect(Collectors.toList());
    }
    
    /**
     * Generate unigrams (single tokens)
     */
    public static List<String> generateUnigrams(List<String> tokens) {
        return new ArrayList<>(tokens);
    }
    
    /**
     * Generate bigrams (consecutive token pairs)
     */
    public static List<String> generateBigrams(List<String> tokens) {
        List<String> bigrams = new ArrayList<>();
        for (int i = 0; i < tokens.size() - 1; i++) {
            bigrams.add(tokens.get(i) + "_" + tokens.get(i + 1));
        }
        return bigrams;
    }
    
    /**
     * Generate character n-grams from text (for handling typos and variations).
     * Character n-grams provide robustness to spelling variations but do not
     * provide semantic understanding.
     * 
     * @param text Input text
     * @param n Size of n-gram (typically 3 for trigrams)
     * @return List of character n-grams with CHAR_ prefix
     */
    public static List<String> generateCharNgrams(String text, int n) {
        if (text == null || text.isBlank() || n <= 0) {
            return Collections.emptyList();
        }
        
        String normalized = normalize(text).replaceAll("\\s", "");
        List<String> ngrams = new ArrayList<>();
        
        if (normalized.length() < n) {
            return ngrams;
        }
        
        for (int i = 0; i <= normalized.length() - n; i++) {
            ngrams.add("CHAR_" + normalized.substring(i, i + n));
        }
        return ngrams;
    }
    
    /**
     * Extract all features from text: unigrams, bigrams, and character trigrams.
     * 
     * This provides multi-level textual similarity detection:
     * - Unigrams: individual word matching
     * - Bigrams: phrase matching
     * - Character trigrams: typo-tolerant matching
     * 
     * @param text Input text
     * @return List of all extracted features
     */
    public static List<String> extractFeatures(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        
        List<String> features = new ArrayList<>();
        
        // Word-level features
        List<String> tokens = tokenize(text);
        List<String> filteredTokens = removeStopWords(tokens);
        
        // Add unigrams and bigrams
        features.addAll(generateUnigrams(filteredTokens));
        features.addAll(generateBigrams(filteredTokens));
        
        // Character-level features (trigrams)
        features.addAll(generateCharNgrams(text, 3));
        
        return features;
    }
}
