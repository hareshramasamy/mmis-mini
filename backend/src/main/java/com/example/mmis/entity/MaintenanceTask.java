package com.example.mmis.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@Entity
@Table(name = "maintenance_tasks")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class MaintenanceTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maintenance_plan_id", nullable = false)
    @JsonIgnore
    private MaintenancePlan maintenancePlan;
    
    @Column(nullable = false, length = 500)
    private String taskDescription;
    
    @Column(nullable = false)
    private Integer sequence; // Order of tasks in the plan
    
    @OneToOne(mappedBy = "maintenanceTask", fetch = FetchType.LAZY)
    @JsonIgnore
    private WorkOrder workOrder;
    
    // Constructors
    public MaintenanceTask() {
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public MaintenancePlan getMaintenancePlan() {
        return maintenancePlan;
    }
    
    public void setMaintenancePlan(MaintenancePlan maintenancePlan) {
        this.maintenancePlan = maintenancePlan;
    }
    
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
    
    public WorkOrder getWorkOrder() {
        return workOrder;
    }
    
    public void setWorkOrder(WorkOrder workOrder) {
        this.workOrder = workOrder;
    }
}
