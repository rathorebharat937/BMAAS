package com.bmaas.service.duplicate;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for text preprocessing.
 * Validates normalization, tokenization, stop word removal, and n-gram generation.
 */
class TextPreprocessorTest {

    @Test
    void testNormalization() {
        String text = "Login Failed: 404 Error!";
        String normalized = TextPreprocessor.normalize(text);
        
        assertEquals("login failed 404 error", normalized);
    }

    @Test
    void testNormalizationPreservesTechnicalIdentifiers() {
        String text = "NullPointerException at /api/users/123";
        String normalized = TextPreprocessor.normalize(text);
        
        // Should preserve slashes, dots, underscores, hyphens
        assertTrue(normalized.contains("/api/users/123"));
    }

    @Test
    void testNormalizationPreservesErrorCodes() {
        String text = "HTTP_500 Internal_Server_Error";
        String normalized = TextPreprocessor.normalize(text);
        
        assertTrue(normalized.contains("500"));
        assertTrue(normalized.contains("_"));
    }

    @Test
    void testNormalizationPreservesFilenames() {
        String text = "Error in config.yml file";
        String normalized = TextPreprocessor.normalize(text);
        
        assertTrue(normalized.contains("config.yml"));
    }

    @Test
    void testNormalizationHandlesNull() {
        String normalized = TextPreprocessor.normalize(null);
        assertEquals("", normalized);
    }

    @Test
    void testNormalizationHandlesEmpty() {
        String normalized = TextPreprocessor.normalize("");
        assertEquals("", normalized);
    }

    @Test
    void testNormalizationHandlesWhitespace() {
        String text = "   multiple    spaces   ";
        String normalized = TextPreprocessor.normalize(text);
        
        assertEquals("multiple spaces", normalized);
    }

    @Test
    void testTokenization() {
        String text = "Login button not working";
        List<String> tokens = TextPreprocessor.tokenize(text);
        
        assertEquals(4, tokens.size());
        assertTrue(tokens.contains("login"));
        assertTrue(tokens.contains("button"));
        assertTrue(tokens.contains("not"));
        assertTrue(tokens.contains("working"));
    }

    @Test
    void testTokenizationWithTechnicalTerms() {
        String text = "Error at /api/login with status_code 500";
        List<String> tokens = TextPreprocessor.tokenize(text);
        
        assertTrue(tokens.contains("/api/login"));
        assertTrue(tokens.contains("status_code"));
        assertTrue(tokens.contains("500"));
    }

    @Test
    void testTokenizationHandlesEmpty() {
        List<String> tokens = TextPreprocessor.tokenize("");
        assertTrue(tokens.isEmpty());
    }

    @Test
    void testStopWordRemoval() {
        List<String> tokens = List.of("the", "login", "button", "is", "not", "working");
        List<String> filtered = TextPreprocessor.removeStopWords(tokens);
        
        // "the" and "is" are stop words
        assertFalse(filtered.contains("the"));
        assertFalse(filtered.contains("is"));
        
        // Content words should remain
        assertTrue(filtered.contains("login"));
        assertTrue(filtered.contains("button"));
        assertTrue(filtered.contains("not"));
        assertTrue(filtered.contains("working"));
    }

    @Test
    void testStopWordRemovalPreservesTechnicalTerms() {
        List<String> tokens = List.of("error", "404", "api", "null");
        List<String> filtered = TextPreprocessor.removeStopWords(tokens);
        
        // Technical terms should not be removed
        assertEquals(4, filtered.size());
    }

    @Test
    void testStopWordRemovalHandlesNull() {
        List<String> filtered = TextPreprocessor.removeStopWords(null);
        assertTrue(filtered.isEmpty());
    }

    @Test
    void testStopWordRemovalHandlesEmpty() {
        List<String> filtered = TextPreprocessor.removeStopWords(List.of());
        assertTrue(filtered.isEmpty());
    }

    @Test
    void testUnigramGeneration() {
        List<String> tokens = List.of("login", "error", "bug");
        List<String> unigrams = TextPreprocessor.generateUnigrams(tokens);
        
        assertEquals(3, unigrams.size());
        assertTrue(unigrams.contains("login"));
        assertTrue(unigrams.contains("error"));
        assertTrue(unigrams.contains("bug"));
    }

    @Test
    void testBigramGeneration() {
        List<String> tokens = List.of("login", "button", "error");
        List<String> bigrams = TextPreprocessor.generateBigrams(tokens);
        
        assertEquals(2, bigrams.size());
        assertTrue(bigrams.contains("login_button"));
        assertTrue(bigrams.contains("button_error"));
    }

    @Test
    void testBigramGenerationSingleToken() {
        List<String> tokens = List.of("login");
        List<String> bigrams = TextPreprocessor.generateBigrams(tokens);
        
        // Single token cannot form bigrams
        assertTrue(bigrams.isEmpty());
    }

    @Test
    void testCharacterNgrams() {
        String text = "login";
        List<String> trigrams = TextPreprocessor.generateCharNgrams(text, 3);
        
        // "login" -> "log", "ogi", "gin"
        assertEquals(3, trigrams.size());
        assertTrue(trigrams.contains("CHAR_log"));
        assertTrue(trigrams.contains("CHAR_ogi"));
        assertTrue(trigrams.contains("CHAR_gin"));
    }

    @Test
    void testCharacterNgramsShortText() {
        String text = "ab";
        List<String> trigrams = TextPreprocessor.generateCharNgrams(text, 3);
        
        // Text shorter than n-gram size
        assertTrue(trigrams.isEmpty());
    }

    @Test
    void testCharacterNgramsHandlesNull() {
        List<String> trigrams = TextPreprocessor.generateCharNgrams(null, 3);
        assertTrue(trigrams.isEmpty());
    }

    @Test
    void testCharacterNgramsHandlesEmpty() {
        List<String> trigrams = TextPreprocessor.generateCharNgrams("", 3);
        assertTrue(trigrams.isEmpty());
    }

    @Test
    void testCharacterNgramsInvalidSize() {
        List<String> trigrams = TextPreprocessor.generateCharNgrams("test", 0);
        assertTrue(trigrams.isEmpty());
    }

    @Test
    void testFeatureExtraction() {
        String text = "Login button not working";
        List<String> features = TextPreprocessor.extractFeatures(text);
        
        // Should contain unigrams, bigrams, and character trigrams
        assertFalse(features.isEmpty());
        
        // Check for unigrams (without stop words)
        assertTrue(features.contains("login"));
        assertTrue(features.contains("button"));
        
        // Check for bigrams
        assertTrue(features.stream().anyMatch(f -> f.contains("_")));
        
        // Check for character trigrams
        assertTrue(features.stream().anyMatch(f -> f.startsWith("CHAR_")));
    }

    @Test
    void testFeatureExtractionHandlesNull() {
        List<String> features = TextPreprocessor.extractFeatures(null);
        assertTrue(features.isEmpty());
    }

    @Test
    void testFeatureExtractionHandlesEmpty() {
        List<String> features = TextPreprocessor.extractFeatures("");
        assertTrue(features.isEmpty());
    }

    @Test
    void testFeatureExtractionComplexText() {
        String text = "NullPointerException in UserService.java at line 42: cannot access /api/users/null";
        List<String> features = TextPreprocessor.extractFeatures(text);
        
        assertFalse(features.isEmpty());
        
        // Should preserve technical identifiers
        assertTrue(features.stream().anyMatch(f -> f.contains("userservice") || f.contains("nullpointerexception")));
    }

    @Test
    void testNormalizationRemovesAccents() {
        String text = "Résumé naïve café";
        String normalized = TextPreprocessor.normalize(text);
        
        assertEquals("resume naive cafe", normalized);
    }

    @Test
    void testTokenizationPreservesNumbers() {
        String text = "Error 404 at port 8080";
        List<String> tokens = TextPreprocessor.tokenize(text);
        
        assertTrue(tokens.contains("404"));
        assertTrue(tokens.contains("8080"));
    }
}
