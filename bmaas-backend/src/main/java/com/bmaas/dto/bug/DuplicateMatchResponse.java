package com.bmaas.dto.bug;

import com.bmaas.entity.Bug;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO representing a single potential duplicate bug match.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateMatchResponse {
    
    private Long bugId;
    private String title;
    private String description;
    private String status;
    private String severity;
    private String priority;
    private Double similarityScore;
    private LocalDateTime createdAt;
    private String projectName;
    private String moduleName;
    private String assignedDeveloperName;
    
    /**
     * Create a DuplicateMatchResponse from a Bug entity and similarity score
     */
    public static DuplicateMatchResponse fromBug(Bug bug, double similarityScore) {
        DuplicateMatchResponse response = new DuplicateMatchResponse();
        response.setBugId(bug.getId());
        response.setTitle(bug.getTitle());
        response.setDescription(bug.getDescription());
        response.setStatus(bug.getStatus().name());
        response.setSeverity(bug.getSeverity().name());
        response.setPriority(bug.getPriority().name());
        response.setSimilarityScore(similarityScore);
        response.setCreatedAt(bug.getCreatedAt());
        
        if (bug.getModule() != null) {
            response.setModuleName(bug.getModule().getName());
            if (bug.getModule().getProject() != null) {
                response.setProjectName(bug.getModule().getProject().getName());
            }
        }
        
        if (bug.getAssignedDeveloper() != null) {
            response.setAssignedDeveloperName(bug.getAssignedDeveloper().getName());
        }
        
        return response;
    }
}
