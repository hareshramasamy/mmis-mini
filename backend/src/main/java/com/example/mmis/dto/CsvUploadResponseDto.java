package com.example.mmis.dto;

import java.util.List;

public class CsvUploadResponseDto {
    private int recordsCreated;
    private int recordsSkipped;
    private List<String> errors;
    
    public CsvUploadResponseDto() {
    }
    
    public CsvUploadResponseDto(int recordsCreated, int recordsSkipped, List<String> errors) {
        this.recordsCreated = recordsCreated;
        this.recordsSkipped = recordsSkipped;
        this.errors = errors;
    }
    
    // Getters and Setters
    public int getRecordsCreated() {
        return recordsCreated;
    }
    
    public void setRecordsCreated(int recordsCreated) {
        this.recordsCreated = recordsCreated;
    }
    
    public int getRecordsSkipped() {
        return recordsSkipped;
    }
    
    public void setRecordsSkipped(int recordsSkipped) {
        this.recordsSkipped = recordsSkipped;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}