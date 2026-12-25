package com.bmaas.service.duplicate;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for duplicate detection workflow.
 * Tests the complete pipeline from text preprocessing to similarity calculation.
 */
class DuplicateDetectionIntegrationTest {

    @Test
    void testIdenticalBugs() {
        String title1 = "Login button not working";
        String desc1 = "Users cannot click the login button on the homepage";
        
        String title2 = "Login button not working";
        String desc2 = "Users cannot click the login button on the homepage";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Identical bugs should have very high similarity (close to 1.0)
        assertTrue(similarity > 0.9);
    }

    @Test
    void testSimilarBugsWithDifferentWording() {
        String title1 = "Login button not working";
        String desc1 = "Users cannot click the login button";
        
        String title2 = "Login button is broken";
        String desc2 = "Cannot tap the login button";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Similar bugs with different wording should have moderate similarity
        assertTrue(similarity > 0.4);
        assertTrue(similarity < 0.9);
    }

    @Test
    void testCompletelyDifferentBugs() {
        String title1 = "Login button not working";
        String desc1 = "Users cannot click the login button";
        
        String title2 = "Database connection timeout";
        String desc2 = "PostgreSQL connection pool exhausted";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Completely different bugs should have low similarity
        assertTrue(similarity < 0.3);
    }

    @Test
    void testBugsWithSpellingMistakes() {
        String title1 = "Application crashes on submit button click";
        String desc1 = "The application crashes when submit button is clicked";
        
        String title2 = "Application crashs on submitt buton click";
        String desc2 = "The aplication crashes when submitt button is cliked";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Bugs with spelling mistakes should still have high similarity
        // Character n-grams help with typo tolerance
        assertTrue(similarity > 0.6);
    }

    @Test
    void testBugsWithTechnicalIdentifiers() {
        String title1 = "NullPointerException in UserService";
        String desc1 = "Error at /api/users with status code 500";
        
        String title2 = "NullPointerException in UserService";
        String desc2 = "Error at /api/users endpoint with 500 status";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Bugs with same technical identifiers should have high similarity
        assertTrue(similarity > 0.7);
    }

    @Test
    void testBugsWithDifferentErrorCodes() {
        String title1 = "HTTP 404 error on user page";
        String desc1 = "Page not found error";
        
        String title2 = "HTTP 500 error on user page";
        String desc2 = "Internal server error";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Different error codes should reduce similarity
        assertTrue(similarity > 0.3); // Some overlap in context
        assertTrue(similarity < 0.7); // But different core issue
    }

    @Test
    void testEmptyBugDescription() {
        String title1 = "Login error";
        String desc1 = "";
        
        String title2 = "Login error";
        String desc2 = "";
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Should handle empty descriptions gracefully
        assertTrue(similarity > 0.5); // Same title provides some similarity
    }

    @Test
    void testVeryLongDescriptions() {
        String title1 = "Login issue";
        String desc1 = "This is a very long description ".repeat(50);
        
        String title2 = "Login issue";
        String desc2 = "This is a very long description ".repeat(50);
        
        double similarity = calculateSimilarity(title1, desc1, title2, desc2);
        
        // Should handle long descriptions efficiently
        assertTrue(similarity > 0.9);
    }

    /**
     * Helper method to calculate similarity between two bug reports.
     * Simulates the complete duplicate detection pipeline.
     */
    private double calculateSimilarity(String title1, String desc1, String title2, String desc2) {
        // Extract features from both bugs
        List<String> features1 = extractBugFeatures(title1, desc1);
        List<String> features2 = extractBugFeatures(title2, desc2);
        
        // Build vectorizer with both documents
        List<List<String>> docs = Arrays.asList(features1, features2);
        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        // Transform to vectors
        Map<String, Double> vector1 = vectorizer.transform(features1);
        Map<String, Double> vector2 = vectorizer.transform(features2);
        
        // Calculate similarity
        return TfIdfVectorizer.cosineSimilarity(vector1, vector2);
    }

    /**
     * Helper method to extract features from a bug report.
     * Applies field weighting (title has higher weight).
     */
    private List<String> extractBugFeatures(String title, String description) {
        List<String> features = new java.util.ArrayList<>();
        
        // Title with higher weight (3x)
        List<String> titleFeatures = TextPreprocessor.extractFeatures(title != null ? title : "");
        for (int i = 0; i < 3; i++) {
            features.addAll(titleFeatures);
        }
        
        // Description with medium weight (2x)
        List<String> descFeatures = TextPreprocessor.extractFeatures(description != null ? description : "");
        for (int i = 0; i < 2; i++) {
            features.addAll(descFeatures);
        }
        
        return features;
    }
}
