package com.example.mmis.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "work_orders")
public class WorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String status; // OPEN | IN_PROGRESS | CLOSED
    
    @Column(nullable = false)
    private LocalDate openedDate;
    
    private LocalDate closedDate;
    
    private String severity; // LOW | MEDIUM | HIGH
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_plan_id")
    @JsonIgnoreProperties({"tasks", "hibernateLazyInitializer", "handler"})
    private MaintenancePlan maintenancePlan;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_task_id")
    @JsonIgnoreProperties({"maintenancePlan", "workOrder", "hibernateLazyInitializer", "handler"})
    private MaintenanceTask maintenanceTask;
    
    // Constructors
    public WorkOrder() {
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
    
    public LocalDate getOpenedDate() {
        return openedDate;
    }
    
    public void setOpenedDate(LocalDate openedDate) {
        this.openedDate = openedDate;
    }
    
    public LocalDate getClosedDate() {
        return closedDate;
    }
    
    public void setClosedDate(LocalDate closedDate) {
        this.closedDate = closedDate;
    }
    
    public String getSeverity() {
        return severity;
    }
    
    public void setSeverity(String severity) {
        this.severity = severity;
    }
    
    public MaintenancePlan getMaintenancePlan() {
        return maintenancePlan;
    }
    
    public void setMaintenancePlan(MaintenancePlan maintenancePlan) {
        this.maintenancePlan = maintenancePlan;
    }
    
    public MaintenanceTask getMaintenanceTask() {
        return maintenanceTask;
    }
    
    public void setMaintenanceTask(MaintenanceTask maintenanceTask) {
        this.maintenanceTask = maintenanceTask;
    }
}