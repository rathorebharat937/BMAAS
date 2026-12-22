package com.bmaas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for duplicate bug detection.
 * Maps to bmaas.duplicate-detection.* in application.yml
 */
@Data
@Component
@ConfigurationProperties(prefix = "bmaas.duplicate-detection")
public class DuplicateDetectionConfigProperties {
    
    /**
     * Whether duplicate detection is enabled
     */
    private boolean enabled = true;
    
    /**
     * Similarity threshold (0.0 to 1.0) above which bugs are considered potential duplicates
     * Default: 0.45 (45%)
     */
    private double similarityThreshold = 0.45;
    
    /**
     * Maximum number of similar bugs to return
     * Default: 3
     */
    private int maxResults = 3;
}
