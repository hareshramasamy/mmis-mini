package com.example.mmis.controller;

import com.example.mmis.dto.MaintenancePlanRequestDto;
import com.example.mmis.entity.MaintenancePlan;
import com.example.mmis.entity.MaintenanceTask;
import com.example.mmis.entity.WorkOrder;
import com.example.mmis.service.MaintenancePlanService;
import com.example.mmis.service.MaintenanceTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {
    private final MaintenancePlanService maintenancePlanService;
    private final MaintenanceTaskService maintenanceTaskService;
    
    public MaintenanceController(MaintenancePlanService maintenancePlanService,
                                MaintenanceTaskService maintenanceTaskService) {
        this.maintenancePlanService = maintenancePlanService;
        this.maintenanceTaskService = maintenanceTaskService;
    }
    
    @GetMapping("/plans")
    public ResponseEntity<List<MaintenancePlan>> getAllPlans() {
        return ResponseEntity.ok(maintenancePlanService.findAll());
    }
    
    @PostMapping("/plans")
    public ResponseEntity<MaintenancePlan> createPlan(@Valid @RequestBody MaintenancePlanRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maintenancePlanService.create(dto));
    }
    
    @PutMapping("/plans/{id}")
    public ResponseEntity<MaintenancePlan> updatePlan(@PathVariable Long id, @Valid @RequestBody MaintenancePlanRequestDto dto) {
        return ResponseEntity.ok(maintenancePlanService.update(id, dto));
    }
    
    @DeleteMapping("/plans/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        maintenancePlanService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<List<MaintenancePlan>> getOverduePlans() {
        return ResponseEntity.ok(maintenancePlanService.findOverdue());
    }
    
    @PatchMapping("/plans/{id}/complete")
    public ResponseEntity<MaintenancePlan> markAsCompleted(@PathVariable Long id) {
        return ResponseEntity.ok(maintenancePlanService.markAsCompleted(id));
    }
    
    @GetMapping("/plans/{id}/tasks")
    public ResponseEntity<List<MaintenanceTask>> getTasks(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceTaskService.findByMaintenancePlanId(id));
    }
    
    @PostMapping("/plans/{id}/create-workorders")
    public ResponseEntity<List<WorkOrder>> createWorkOrdersFromTasks(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maintenanceTaskService.createWorkOrdersFromTasks(id));
    }
}
