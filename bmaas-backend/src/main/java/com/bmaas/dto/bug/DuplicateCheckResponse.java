package com.bmaas.dto.bug;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for duplicate bug check.
 * Contains a list of potential duplicate matches sorted by similarity score (descending).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateCheckResponse {
    
    /**
     * Whether potential duplicates were found
     */
    private boolean hasDuplicates;
    
    /**
     * List of potential duplicate bugs, sorted by similarity score (highest first)
     */
    private List<DuplicateMatchResponse> matches;
    
    /**
     * The similarity threshold used for detection
     */
    private double threshold;
}
