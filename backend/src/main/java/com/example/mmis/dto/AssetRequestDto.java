package com.example.mmis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AssetRequestDto {
    @NotBlank(message = "Asset code is required")
    @Size(max = 100, message = "Asset code must not exceed 100 characters")
    private String assetCode;
    
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;
    
    @Size(max = 255, message = "Location must not exceed 255 characters")
    private String location;
    
    private String status; // ACTIVE | INACTIVE
    
    // Getters and Setters
    public String getAssetCode() {
        return assetCode;
    }
    
    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}