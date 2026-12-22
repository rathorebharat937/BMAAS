package com.bmaas.service.duplicate;

import com.bmaas.config.DuplicateDetectionConfigProperties;
import com.bmaas.dto.bug.DuplicateCheckRequest;
import com.bmaas.dto.bug.DuplicateCheckResponse;
import com.bmaas.dto.bug.DuplicateMatchResponse;
import com.bmaas.entity.Bug;
import com.bmaas.entity.Bug.BugStatus;
import com.bmaas.repository.BugRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for detecting duplicate bug reports using TF-IDF and cosine similarity.
 * 
 * Methodology:
 * -----------
 * 1. Field-Aware Feature Extraction:
 *    - Extract features separately from each bug report field
 *    - Apply configurable field weights to control importance
 *    - Combine weighted field vectors into a single bug representation
 * 
 * 2. TF-IDF Vectorization:
 *    - Build global vocabulary across all bugs (new + existing)
 *    - Calculate IDF scores consistently for all documents
 *    - Transform each bug into normalized TF-IDF vector
 * 
 * 3. Similarity Calculation:
 *    - Compute cosine similarity between new bug and eligible existing bugs
 *    - Return top N matches above configured threshold
 * 
 * Note: This is LEXICAL similarity, not semantic similarity.
 * TF-IDF identifies textual overlap through weighted terms and character patterns,
 * but does not understand meaning or context.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DuplicateDetectionService {
    
    private final BugRepository bugRepository;
    private final DuplicateDetectionConfigProperties config;
    
    /**
     * Field weights for bug report components.
     * These weights control the relative importance of each field in duplicate detection.
     * 
     * Initial weights (not scientifically optimized):
     * - Title: 3.0 (most important - captures essence of bug)
     * - Description: 2.0 (detailed context)
     * - Steps to reproduce: 1.0 (specific reproduction steps)
     * - Expected result: 0.5 (less distinctive)
     * - Actual result: 0.5 (less distinctive)
     * - Environment: 0.25 (context, not core issue)
     * 
     * Note: These require calibration on labeled duplicate dataset for optimal results.
     */
    private static final double TITLE_WEIGHT = 3.0;
    private static final double DESCRIPTION_WEIGHT = 2.0;
    private static final double STEPS_WEIGHT = 1.0;
    private static final double EXPECTED_WEIGHT = 0.5;
    private static final double ACTUAL_WEIGHT = 0.5;
    private static final double ENVIRONMENT_WEIGHT = 0.25;
    
    /**
     * Check if a bug report is a potential duplicate of existing bugs.
     * Uses field-aware weighted TF-IDF vectorization and cosine similarity.
     * Compares against all eligible bugs (ASSIGNED, IN_PROGRESS, REOPENED status).
     * 
     * @param request The bug report to check
     * @return Response containing potential duplicate matches sorted by similarity
     */
    public DuplicateCheckResponse checkForDuplicates(DuplicateCheckRequest request) {
        // If duplicate detection is disabled, return no duplicates
        if (!config.isEnabled()) {
            log.debug("Duplicate detection is disabled");
            return new DuplicateCheckResponse(false, Collections.emptyList(), config.getSimilarityThreshold());
        }
        
        // Find all eligible bugs to compare against
        List<Bug> eligibleBugs = findEligibleBugs();
        
        if (eligibleBugs.isEmpty()) {
            log.debug("No eligible bugs found for comparison");
            return new DuplicateCheckResponse(false, Collections.emptyList(), config.getSimilarityThreshold());
        }
        
        log.info("Checking for duplicates against {} eligible bugs", eligibleBugs.size());
        
        // Extract field-aware features from new bug
        Map<String, List<String>> newBugFieldFeatures = extractFieldFeatures(
            request.getTitle(),
            request.getDescription(),
            request.getStepsToReproduce(),
            request.getExpectedResult(),
            request.getActualResult(),
            request.getEnvironment()
        );
        
        // Extract field-aware features from all existing bugs
        List<Map<String, List<String>>> existingBugFieldFeatures = new ArrayList<>();
        for (Bug bug : eligibleBugs) {
            Map<String, List<String>> fieldFeatures = extractFieldFeatures(
                bug.getTitle(),
                bug.getDescription(),
                bug.getStepsToReproduce(),
                bug.getExpectedResult(),
                bug.getActualResult(),
                bug.getEnvironment()
            );
            existingBugFieldFeatures.add(fieldFeatures);
        }
        
        // Build combined feature lists for TF-IDF corpus
        List<String> newBugCombinedFeatures = combineFieldFeatures(newBugFieldFeatures);
        List<List<String>> existingBugCombinedFeatures = existingBugFieldFeatures.stream()
                .map(this::combineFieldFeatures)
                .collect(Collectors.toList());
        
        // Build TF-IDF vectorizer using all documents (new bug + existing bugs)
        List<List<String>> allFeatures = new ArrayList<>();
        allFeatures.add(newBugCombinedFeatures);
        allFeatures.addAll(existingBugCombinedFeatures);
        
        TfIdfVectorizer vectorizer = new TfIdfVectorizer(allFeatures);
        
        // Transform new bug to TF-IDF vector
        Map<String, Double> newBugVector = vectorizer.transform(newBugCombinedFeatures);
        
        // Calculate similarity with each existing bug
        List<BugSimilarity> similarities = new ArrayList<>();
        for (int i = 0; i < eligibleBugs.size(); i++) {
            Bug existingBug = eligibleBugs.get(i);
            List<String> existingFeatures = existingBugCombinedFeatures.get(i);
            
            Map<String, Double> existingVector = vectorizer.transform(existingFeatures);
            double similarity = TfIdfVectorizer.cosineSimilarity(newBugVector, existingVector);
            
            if (similarity >= config.getSimilarityThreshold()) {
                similarities.add(new BugSimilarity(existingBug, similarity));
            }
        }
        
        // Sort by similarity (descending) and take top N
        List<DuplicateMatchResponse> matches = similarities.stream()
                .sorted(Comparator.comparingDouble(BugSimilarity::getSimilarity).reversed())
                .limit(config.getMaxResults())
                .map(bs -> DuplicateMatchResponse.fromBug(bs.getBug(), bs.getSimilarity()))
                .collect(Collectors.toList());
        
        log.info("Found {} potential duplicates above threshold {}", matches.size(), config.getSimilarityThreshold());
        
        return new DuplicateCheckResponse(
            !matches.isEmpty(),
            matches,
            config.getSimilarityThreshold()
        );
    }
    
    /**
     * Find all eligible bugs for duplicate comparison.
     * Eligible bugs are those with status: ASSIGNED, IN_PROGRESS, or REOPENED
     */
    private List<Bug> findEligibleBugs() {
        List<BugStatus> eligibleStatuses = Arrays.asList(
            BugStatus.ASSIGNED,
            BugStatus.IN_PROGRESS,
            BugStatus.REOPENED
        );
        
        return bugRepository.findByStatusInWithRelations(eligibleStatuses);
    }
    
    /**
     * Extract features from each field separately.
     * Allows for field-specific feature extraction and weighting.
     * 
     * @return Map of field name to feature list
     */
    private Map<String, List<String>> extractFieldFeatures(String title, String description,
                                                           String stepsToReproduce, String expectedResult,
                                                           String actualResult, String environment) {
        Map<String, List<String>> fieldFeatures = new HashMap<>();
        
        fieldFeatures.put("title", TextPreprocessor.extractFeatures(title != null ? title : ""));
        fieldFeatures.put("description", TextPreprocessor.extractFeatures(description != null ? description : ""));
        fieldFeatures.put("steps", TextPreprocessor.extractFeatures(stepsToReproduce != null ? stepsToReproduce : ""));
        fieldFeatures.put("expected", TextPreprocessor.extractFeatures(expectedResult != null ? expectedResult : ""));
        fieldFeatures.put("actual", TextPreprocessor.extractFeatures(actualResult != null ? actualResult : ""));
        fieldFeatures.put("environment", TextPreprocessor.extractFeatures(environment != null ? environment : ""));
        
        return fieldFeatures;
    }
    
    /**
     * Combine field features with appropriate weights.
     * 
     * Method: Repeat features according to weight to simulate field importance.
     * Example: Title weight of 3.0 means title features appear 3 times in final vector.
     * 
     * This is mathematically equivalent to scaling the TF-IDF values by the weight,
     * but simpler to implement and maintains compatibility with standard TF-IDF.
     * 
     * @param fieldFeatures Map of field name to feature list
     * @return Combined weighted feature list
     */
    private List<String> combineFieldFeatures(Map<String, List<String>> fieldFeatures) {
        List<String> combined = new ArrayList<>();
        
        // Apply weights by repeating features
        addWeightedFeatures(combined, fieldFeatures.get("title"), TITLE_WEIGHT);
        addWeightedFeatures(combined, fieldFeatures.get("description"), DESCRIPTION_WEIGHT);
        addWeightedFeatures(combined, fieldFeatures.get("steps"), STEPS_WEIGHT);
        addWeightedFeatures(combined, fieldFeatures.get("expected"), EXPECTED_WEIGHT);
        addWeightedFeatures(combined, fieldFeatures.get("actual"), ACTUAL_WEIGHT);
        addWeightedFeatures(combined, fieldFeatures.get("environment"), ENVIRONMENT_WEIGHT);
        
        return combined;
    }
    
    /**
     * Add features to combined list, weighted by repetition count.
     * 
     * @param combined Target list to add features to
     * @param features Features to add
     * @param weight Weight factor (number of repetitions)
     */
    private void addWeightedFeatures(List<String> combined, List<String> features, double weight) {
        if (features == null || features.isEmpty()) {
            return;
        }
        
        int repetitions = (int) Math.round(weight);
        for (int i = 0; i < repetitions; i++) {
            combined.addAll(features);
        }
    }
    
    /**
     * Helper class to hold bug and its similarity score
     */
    private static class BugSimilarity {
        private final Bug bug;
        private final double similarity;
        
        public BugSimilarity(Bug bug, double similarity) {
            this.bug = bug;
            this.similarity = similarity;
        }
        
        public Bug getBug() {
            return bug;
        }
        
        public double getSimilarity() {
            return similarity;
        }
    }
}
