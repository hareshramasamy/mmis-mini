package com.example.mmis.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_plans")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MaintenancePlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    
    @Column(nullable = false)
    private Integer frequencyDays;
    
    private LocalDate lastPerformedDate;
    
    private LocalDate nextDueDate;
    
    @Column(length = 500)
    private String description;
    
    @OneToMany(mappedBy = "maintenancePlan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"maintenancePlan", "workOrder"})
    private java.util.List<MaintenanceTask> tasks = new java.util.ArrayList<>();
    
    // Constructors
    public MaintenancePlan() {
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Asset getAsset() {
        return asset;
    }
    
    public void setAsset(Asset asset) {
        this.asset = asset;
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
    
    public java.util.List<MaintenanceTask> getTasks() {
        return tasks;
    }
    
    public void setTasks(java.util.List<MaintenanceTask> tasks) {
        this.tasks = tasks;
    }
}