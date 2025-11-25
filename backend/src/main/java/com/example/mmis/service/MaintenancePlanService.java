package com.example.mmis.service;

import com.example.mmis.dto.MaintenancePlanRequestDto;
import com.example.mmis.dto.MaintenanceTaskDto;
import com.example.mmis.entity.Asset;
import com.example.mmis.entity.MaintenancePlan;
import com.example.mmis.entity.MaintenanceTask;
import com.example.mmis.entity.WorkOrder;
import com.example.mmis.repository.AssetRepository;
import com.example.mmis.repository.MaintenancePlanRepository;
import com.example.mmis.repository.MaintenanceTaskRepository;
import com.example.mmis.repository.WorkOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class MaintenancePlanService {
    private final MaintenancePlanRepository maintenancePlanRepository;
    private final AssetRepository assetRepository;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final WorkOrderRepository workOrderRepository;
    
    public MaintenancePlanService(MaintenancePlanRepository maintenancePlanRepository, 
                                  AssetRepository assetRepository,
                                  MaintenanceTaskRepository maintenanceTaskRepository,
                                  WorkOrderRepository workOrderRepository) {
        this.maintenancePlanRepository = maintenancePlanRepository;
        this.assetRepository = assetRepository;
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.workOrderRepository = workOrderRepository;
    }
    
    public List<MaintenancePlan> findAll() {
        return maintenancePlanRepository.findAll();
    }
    
    public MaintenancePlan findById(Long id) {
        return maintenancePlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Maintenance plan not found with id: " + id));
    }
    
    public List<MaintenancePlan> findOverdue() {
        return maintenancePlanRepository.findByNextDueDateBefore(LocalDate.now());
    }
    
    @Transactional
    public MaintenancePlan create(MaintenancePlanRequestDto dto) {
        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + dto.getAssetId()));
        
        MaintenancePlan plan = new MaintenancePlan();
        plan.setAsset(asset);
        plan.setFrequencyDays(dto.getFrequencyDays());
        plan.setLastPerformedDate(dto.getLastPerformedDate());
        plan.setDescription(dto.getDescription());
        
        // Compute nextDueDate if not provided
        if (dto.getNextDueDate() == null && dto.getLastPerformedDate() != null) {
            plan.setNextDueDate(dto.getLastPerformedDate().plusDays(dto.getFrequencyDays()));
        } else {
            plan.setNextDueDate(dto.getNextDueDate());
        }
        
        MaintenancePlan savedPlan = maintenancePlanRepository.save(plan);
        
        // Create tasks if provided
        if (dto.getTasks() != null && !dto.getTasks().isEmpty()) {
            createTasksForPlan(savedPlan, dto.getTasks());
        } else if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
            // Parse description into tasks if no tasks provided
            createTasksFromDescription(savedPlan, dto.getDescription());
        }
        
        return savedPlan;
    }
    
    @Transactional
    public MaintenancePlan update(Long id, MaintenancePlanRequestDto dto) {
        MaintenancePlan plan = findById(id);
        
        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + dto.getAssetId()));
        
        plan.setAsset(asset);
        plan.setFrequencyDays(dto.getFrequencyDays());
        plan.setLastPerformedDate(dto.getLastPerformedDate());
        if (dto.getDescription() != null) {
            plan.setDescription(dto.getDescription());
        }
        
        // Recompute nextDueDate if lastPerformedDate changed
        if (dto.getNextDueDate() == null && dto.getLastPerformedDate() != null) {
            plan.setNextDueDate(dto.getLastPerformedDate().plusDays(dto.getFrequencyDays()));
        } else {
            plan.setNextDueDate(dto.getNextDueDate());
        }
        
        MaintenancePlan savedPlan = maintenancePlanRepository.save(plan);
        
        // Update tasks if provided
        if (dto.getTasks() != null && !dto.getTasks().isEmpty()) {
            // Clear existing tasks
            plan.getTasks().clear();
            maintenancePlanRepository.save(plan);
            // Create new tasks
            createTasksForPlan(savedPlan, dto.getTasks());
        }
        
        return savedPlan;
    }
    
    @Transactional
    public MaintenancePlan markAsCompleted(Long id) {
        MaintenancePlan plan = findById(id);
        LocalDate today = LocalDate.now();
        plan.setLastPerformedDate(today);
        plan.setNextDueDate(today.plusDays(plan.getFrequencyDays()));
        return maintenancePlanRepository.save(plan);
    }
    
    @Transactional
    public void checkAndCompletePlanIfAllWorkOrdersClosed(Long maintenancePlanId) {
        MaintenancePlan plan = findById(maintenancePlanId);
        
        // Check if plan has any work orders
        long totalWorkOrdersCount = workOrderRepository.countByMaintenancePlanId(maintenancePlanId);
        
        // Only auto-complete if there are work orders created for this plan
        if (totalWorkOrdersCount > 0) {
            long openWorkOrdersCount = workOrderRepository.countByMaintenancePlanIdAndStatusNot(
                maintenancePlanId, "CLOSED");
            
            // If all work orders are closed, auto-complete the maintenance plan
            // Always update the dates when all work orders are closed, regardless of previous completion
            if (openWorkOrdersCount == 0) {
                markAsCompleted(maintenancePlanId);
            }
        }
    }
    
    private void createTasksForPlan(MaintenancePlan plan, List<MaintenanceTaskDto> taskDtos) {
        List<MaintenanceTask> tasks = new ArrayList<>();
        for (MaintenanceTaskDto taskDto : taskDtos) {
            MaintenanceTask task = new MaintenanceTask();
            task.setMaintenancePlan(plan);
            task.setTaskDescription(taskDto.getTaskDescription());
            task.setSequence(taskDto.getSequence());
            tasks.add(task);
        }
        plan.getTasks().addAll(tasks);
        maintenancePlanRepository.save(plan);
    }
    
    private void createTasksFromDescription(MaintenancePlan plan, String description) {
        // Parse description by commas or semicolons to create individual tasks
        String[] taskDescriptions = description.split("[;,\\n]");
        List<MaintenanceTask> tasks = new ArrayList<>();
        
        for (int i = 0; i < taskDescriptions.length; i++) {
            String taskDesc = taskDescriptions[i].trim();
            if (!taskDesc.isEmpty()) {
                MaintenanceTask task = new MaintenanceTask();
                task.setMaintenancePlan(plan);
                task.setTaskDescription(taskDesc);
                task.setSequence(i + 1);
                tasks.add(task);
            }
        }
        
        if (!tasks.isEmpty()) {
            plan.getTasks().addAll(tasks);
            maintenancePlanRepository.save(plan);
        }
    }
    
    @Transactional
    public void delete(Long id) {
        MaintenancePlan plan = findById(id);
        maintenancePlanRepository.delete(plan);
    }
}
