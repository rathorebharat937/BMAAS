package com.bmaas.service.duplicate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * TF-IDF vectorizer for text similarity calculation.
 * Computes term frequency-inverse document frequency vectors for documents.
 * 
 * Mathematical Formulas:
 * ---------------------
 * TF(t, d) = count(t, d) / |d|
 *   where count(t, d) is the frequency of term t in document d,
 *   and |d| is the total number of terms in document d.
 * 
 * IDF(t, D) = log((1 + |D|) / (1 + df(t))) + 1
 *   where |D| is the total number of documents in corpus D,
 *   df(t) is the number of documents containing term t,
 *   and the +1 smoothing ensures positive IDF values.
 * 
 * TF-IDF(t, d, D) = TF(t, d) × IDF(t, D)
 * 
 * L2 Normalization:
 *   v_normalized = v / ||v||₂
 *   where ||v||₂ = sqrt(Σ(v_i²))
 * 
 * Cosine Similarity:
 *   cos(θ) = (v1 · v2) / (||v1||₂ × ||v2||₂)
 *   For pre-normalized vectors: cos(θ) = v1 · v2
 */
public class TfIdfVectorizer {
    
    private final Set<String> vocabulary;
    private final Map<String, Double> idfScores;
    private final int documentCount;
    
    /**
     * Build a TF-IDF vectorizer from a corpus of documents.
     * Uses smoothed IDF calculation to ensure all values are positive.
     * 
     * @param documents List of feature lists (each document is a list of extracted features)
     * @throws IllegalArgumentException if documents list is null or empty
     */
    public TfIdfVectorizer(List<List<String>> documents) {
        if (documents == null || documents.isEmpty()) {
            throw new IllegalArgumentException("Document corpus cannot be null or empty");
        }
        
        this.documentCount = documents.size();
        
        // Build vocabulary (all unique terms across all documents)
        this.vocabulary = documents.stream()
                .flatMap(List::stream)
                .collect(Collectors.toSet());
        
        // Calculate smoothed IDF for each term
        this.idfScores = new HashMap<>();
        for (String term : vocabulary) {
            int documentFrequency = (int) documents.stream()
                    .filter(doc -> doc.contains(term))
                    .count();
            
            // Smoothed IDF formula: log((1 + N) / (1 + df)) + 1
            // This ensures:
            // - Positive IDF values for all terms
            // - Terms in all documents still receive weight > 1
            // - No division by zero
            // - Mathematically sound smoothing
            double idf = Math.log((1.0 + documentCount) / (1.0 + documentFrequency)) + 1.0;
            idfScores.put(term, idf);
        }
    }
    
    /**
     * Transform a document (list of features) into a TF-IDF vector.
     * Returns L2-normalized sparse vector representation.
     * 
     * Formula: TF-IDF(t, d) = (count(t, d) / |d|) × IDF(t)
     * 
     * @param features List of extracted features from a document
     * @return Sparse vector representation as a map (term -> TF-IDF score), L2-normalized
     */
    public Map<String, Double> transform(List<String> features) {
        if (features == null || features.isEmpty()) {
            return new HashMap<>();
        }
        
        // Calculate term frequencies
        Map<String, Integer> termFrequencies = new HashMap<>();
        for (String feature : features) {
            termFrequencies.put(feature, termFrequencies.getOrDefault(feature, 0) + 1);
        }
        
        // Calculate TF-IDF
        Map<String, Double> tfidfVector = new HashMap<>();
        int totalTerms = features.size();
        
        if (totalTerms == 0) {
            return tfidfVector;
        }
        
        for (Map.Entry<String, Integer> entry : termFrequencies.entrySet()) {
            String term = entry.getKey();
            int frequency = entry.getValue();
            
            // TF = frequency / total terms in document
            double tf = (double) frequency / totalTerms;
            
            // Get IDF (use 0 if term not in vocabulary)
            double idf = idfScores.getOrDefault(term, 0.0);
            
            // TF-IDF = TF * IDF
            double tfidf = tf * idf;
            
            if (tfidf > 0) {
                tfidfVector.put(term, tfidf);
            }
        }
        
        // L2 normalization
        return normalize(tfidfVector);
    }
    
    /**
     * Normalize a vector using L2 norm (Euclidean norm).
     * 
     * Formula: v_normalized = v / ||v||₂
     * where ||v||₂ = sqrt(Σ(v_i²))
     * 
     * @param vector Sparse vector as a map
     * @return L2-normalized vector, or empty map if input is zero vector
     */
    private Map<String, Double> normalize(Map<String, Double> vector) {
        if (vector == null || vector.isEmpty()) {
            return new HashMap<>();
        }
        
        double norm = Math.sqrt(vector.values().stream()
                .mapToDouble(v -> v * v)
                .sum());
        
        // Handle zero vector
        if (norm == 0 || Double.isNaN(norm) || Double.isInfinite(norm)) {
            return new HashMap<>();
        }
        
        Map<String, Double> normalized = new HashMap<>();
        for (Map.Entry<String, Double> entry : vector.entrySet()) {
            double normalizedValue = entry.getValue() / norm;
            // Ensure no NaN or Infinity values
            if (!Double.isNaN(normalizedValue) && !Double.isInfinite(normalizedValue)) {
                normalized.put(entry.getKey(), normalizedValue);
            }
        }
        
        return normalized;
    }
    
    /**
     * Calculate cosine similarity between two TF-IDF vectors.
     * 
     * For L2-normalized vectors:
     * cos(θ) = v1 · v2 = Σ(v1_i × v2_i) for common terms
     * 
     * @param vector1 First TF-IDF vector (L2-normalized)
     * @param vector2 Second TF-IDF vector (L2-normalized)
     * @return Cosine similarity score in range [0.0, 1.0]
     */
    public static double cosineSimilarity(Map<String, Double> vector1, Map<String, Double> vector2) {
        // Handle null or empty vectors
        if (vector1 == null || vector2 == null || vector1.isEmpty() || vector2.isEmpty()) {
            return 0.0;
        }
        
        // Get common terms
        Set<String> commonTerms = new HashSet<>(vector1.keySet());
        commonTerms.retainAll(vector2.keySet());
        
        // No overlap means orthogonal vectors
        if (commonTerms.isEmpty()) {
            return 0.0;
        }
        
        // Calculate dot product of normalized vectors
        double dotProduct = commonTerms.stream()
                .mapToDouble(term -> {
                    Double v1 = vector1.get(term);
                    Double v2 = vector2.get(term);
                    // Safety check for null values
                    if (v1 == null || v2 == null) {
                        return 0.0;
                    }
                    return v1 * v2;
                })
                .sum();
        
        // Vectors are already L2-normalized, so dot product equals cosine similarity
        // Clamp to [0, 1] to handle any floating-point precision issues
        double similarity = Math.max(0.0, Math.min(1.0, dotProduct));
        
        // Final safety check for NaN or Infinity
        if (Double.isNaN(similarity) || Double.isInfinite(similarity)) {
            return 0.0;
        }
        
        return similarity;
    }
    
    public Set<String> getVocabulary() {
        return vocabulary;
    }
    
    public int getDocumentCount() {
        return documentCount;
    }
}
