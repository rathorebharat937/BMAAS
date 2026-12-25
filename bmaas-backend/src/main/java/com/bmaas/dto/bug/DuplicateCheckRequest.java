package com.bmaas.dto.bug;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for checking if a bug report is a potential duplicate.
 * Contains the same fields as BugRequest, used before actual bug creation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DuplicateCheckRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    private String stepsToReproduce;
    
    private String expectedResult;
    
    private String actualResult;
    
    private String environment;
}
