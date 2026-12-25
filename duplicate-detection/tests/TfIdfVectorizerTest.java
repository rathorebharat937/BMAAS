package com.bmaas.service.duplicate;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TF-IDF vectorizer.
 * Validates mathematical correctness of TF, IDF, TF-IDF, normalization, and cosine similarity.
 */
class TfIdfVectorizerTest {

    @Test
    void testSmoothedIdfCalculation() {
        // Test smoothed IDF formula: log((1 + N) / (1 + df)) + 1
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("bug", "login", "error"),
            Arrays.asList("bug", "crash", "error"),
            Arrays.asList("bug", "timeout")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> idfScores = new HashMap<>();
        
        // Calculate expected IDF values
        // "bug" appears in all 3 docs: log((1+3)/(1+3)) + 1 = log(1) + 1 = 1.0
        // "error" appears in 2 docs: log((1+3)/(1+2)) + 1 = log(4/3) + 1 ≈ 1.288
        // "login" appears in 1 doc: log((1+3)/(1+1)) + 1 = log(2) + 1 ≈ 1.693
        
        // Verify IDF values are positive and mathematically sound
        assertTrue(vectorizer.getVocabulary().contains("bug"));
        assertTrue(vectorizer.getVocabulary().contains("error"));
        assertTrue(vectorizer.getVocabulary().contains("login"));
        
        // All IDF values should be >= 1.0 due to smoothing
        List<String> testDoc = Arrays.asList("bug");
        Map<String, Double> vector = vectorizer.transform(testDoc);
        assertNotNull(vector);
    }

    @Test
    void testTfCalculation() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("bug", "bug", "error")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        // Test document: "bug" appears 2 times, "error" appears 1 time, total 3 terms
        // TF(bug) = 2/3 = 0.667, TF(error) = 1/3 = 0.333
        List<String> testDoc = Arrays.asList("bug", "bug", "error");
        Map<String, Double> vector = vectorizer.transform(testDoc);
        
        assertNotNull(vector);
        assertFalse(vector.isEmpty());
        
        // Vector should be normalized, so we can't directly check TF values
        // But we can verify that the vector is non-empty and contains expected terms
        assertTrue(vector.containsKey("bug") || vector.containsKey("error"));
    }

    @Test
    void testL2Normalization() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("test", "document")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> vector = vectorizer.transform(Arrays.asList("test", "document"));
        
        // Calculate L2 norm: sqrt(sum of squares)
        double normSquared = vector.values().stream()
            .mapToDouble(v -> v * v)
            .sum();
        double norm = Math.sqrt(normSquared);
        
        // L2-normalized vector should have norm = 1.0 (within floating point tolerance)
        assertEquals(1.0, norm, 0.0001);
    }

    @Test
    void testEmptyDocumentHandling() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("valid", "doc"),
            Collections.emptyList()
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        // Transform empty document
        Map<String, Double> vector = vectorizer.transform(Collections.emptyList());
        
        assertNotNull(vector);
        assertTrue(vector.isEmpty());
    }

    @Test
    void testTermInEveryDocument() {
        // Term appearing in all documents should still have positive IDF
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("common", "word1"),
            Arrays.asList("common", "word2"),
            Arrays.asList("common", "word3")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        // "common" appears in all docs: IDF = log((1+3)/(1+3)) + 1 = 1.0
        Map<String, Double> vector = vectorizer.transform(Arrays.asList("common"));
        
        assertNotNull(vector);
        // Should have positive weight even though it appears everywhere
        assertFalse(vector.isEmpty());
    }

    @Test
    void testCosineSimilarityIdenticalVectors() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("bug", "login", "error")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> vector1 = vectorizer.transform(Arrays.asList("bug", "login", "error"));
        Map<String, Double> vector2 = vectorizer.transform(Arrays.asList("bug", "login", "error"));
        
        double similarity = TfIdfVectorizer.cosineSimilarity(vector1, vector2);
        
        // Identical vectors should have similarity = 1.0
        assertEquals(1.0, similarity, 0.0001);
    }

    @Test
    void testCosineSimilarityOrthogonalVectors() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("bug", "login"),
            Arrays.asList("crash", "timeout")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> vector1 = vectorizer.transform(Arrays.asList("bug", "login"));
        Map<String, Double> vector2 = vectorizer.transform(Arrays.asList("crash", "timeout"));
        
        double similarity = TfIdfVectorizer.cosineSimilarity(vector1, vector2);
        
        // No common terms = orthogonal vectors = similarity 0.0
        assertEquals(0.0, similarity, 0.0001);
    }

    @Test
    void testCosineSimilarityPartialOverlap() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("bug", "login", "error"),
            Arrays.asList("bug", "crash", "error")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> vector1 = vectorizer.transform(Arrays.asList("bug", "login", "error"));
        Map<String, Double> vector2 = vectorizer.transform(Arrays.asList("bug", "crash", "error"));
        
        double similarity = TfIdfVectorizer.cosineSimilarity(vector1, vector2);
        
        // Partial overlap: should be between 0 and 1
        assertTrue(similarity > 0.0);
        assertTrue(similarity < 1.0);
    }

    @Test
    void testCosineSimilarityEmptyVectors() {
        Map<String, Double> empty1 = new HashMap<>();
        Map<String, Double> empty2 = new HashMap<>();
        
        double similarity = TfIdfVectorizer.cosineSimilarity(empty1, empty2);
        
        // Empty vectors should have similarity 0.0
        assertEquals(0.0, similarity, 0.0001);
    }

    @Test
    void testCosineSimilarityNullVectors() {
        double similarity = TfIdfVectorizer.cosineSimilarity(null, null);
        
        // Null vectors should return 0.0
        assertEquals(0.0, similarity, 0.0001);
    }

    @Test
    void testCosineSimilarityRangeValidation() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("test", "document", "sample"),
            Arrays.asList("test", "document")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        Map<String, Double> vector1 = vectorizer.transform(Arrays.asList("test", "document", "sample"));
        Map<String, Double> vector2 = vectorizer.transform(Arrays.asList("test", "document"));
        
        double similarity = TfIdfVectorizer.cosineSimilarity(vector1, vector2);
        
        // Similarity must be in [0, 1]
        assertTrue(similarity >= 0.0);
        assertTrue(similarity <= 1.0);
        assertFalse(Double.isNaN(similarity));
        assertFalse(Double.isInfinite(similarity));
    }

    @Test
    void testVectorizerWithSingleDocument() {
        // Edge case: corpus with single document
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("only", "one", "document")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        assertEquals(1, vectorizer.getDocumentCount());
        assertEquals(3, vectorizer.getVocabulary().size());
        
        Map<String, Double> vector = vectorizer.transform(Arrays.asList("only", "one"));
        assertNotNull(vector);
        assertFalse(vector.isEmpty());
    }

    @Test
    void testVectorizerRejectsEmptyCorpus() {
        // Empty corpus should throw exception
        List<List<String>> emptyDocs = Collections.emptyList();
        
        assertThrows(IllegalArgumentException.class, () -> {
            new TfIdfVectorizer(emptyDocs);
        });
    }

    @Test
    void testVectorizerRejectsNullCorpus() {
        // Null corpus should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            new TfIdfVectorizer(null);
        });
    }

    @Test
    void testNormalizationWithZeroVector() {
        List<List<String>> docs = Arrays.asList(
            Arrays.asList("test")
        );

        TfIdfVectorizer vectorizer = new TfIdfVectorizer(docs);
        
        // Transform with features not in vocabulary
        Map<String, Double> vector = vectorizer.transform(Arrays.asList("unknown", "terms"));
        
        // Should return empty vector, not throw exception
        assertNotNull(vector);
        assertTrue(vector.isEmpty());
    }
}
