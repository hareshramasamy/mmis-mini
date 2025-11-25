package com.example.mmis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MaintenanceTaskDto {
    @NotBlank(message = "Task description is required")
    private String taskDescription;
    
    @NotNull(message = "Sequence is required")
    private Integer sequence;
    
    // Getters and Setters
    public String getTaskDescription() {
        return taskDescription;
    }
    
    public void setTaskDescription(String taskDescription) {
        this.taskDescription = taskDescription;
    }
    
    public Integer getSequence() {
        return sequence;
    }
    
    public void setSequence(Integer sequence) {
        this.sequence = sequence;
    }
}
