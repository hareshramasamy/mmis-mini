package com.example.mmis.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.List;

public class MaintenancePlanRequestDto {
    @NotNull(message = "Asset ID is required")
    private Long assetId;
    
    @NotNull(message = "Frequency in days is required")
    @Min(value = 1, message = "Frequency must be at least 1 day")
    private Integer frequencyDays;
    
    private LocalDate lastPerformedDate;
    
    private LocalDate nextDueDate;
    
    private String description;
    
    private List<MaintenanceTaskDto> tasks;
    
    // Getters and Setters
    public Long getAssetId() {
        return assetId;
    }
    
    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }
    
    public Integer getFrequencyDays() {
        return frequencyDays;
    }
    
    public void setFrequencyDays(Integer frequencyDays) {
        this.frequencyDays = frequencyDays;
    }
    
    public LocalDate getLastPerformedDate() {
        return lastPerformedDate;
    }
    
    public void setLastPerformedDate(LocalDate lastPerformedDate) {
        this.lastPerformedDate = lastPerformedDate;
    }
    
    public LocalDate getNextDueDate() {
        return nextDueDate;
    }
    
    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public List<MaintenanceTaskDto> getTasks() {
        return tasks;
    }
    
    public void setTasks(List<MaintenanceTaskDto> tasks) {
        this.tasks = tasks;
    }
}