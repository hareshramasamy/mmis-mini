package com.example.mmis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WorkOrderRequestDto {
    @NotNull(message = "Asset ID is required")
    private Long assetId;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    private String status; // OPEN | IN_PROGRESS | CLOSED
    
    private String severity; // LOW | MEDIUM | HIGH
    
    // Getters and Setters
    public Long getAssetId() {
        return assetId;
    }
    
    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getSeverity() {
        return severity;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
}