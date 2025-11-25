package com.example.mmis.service;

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
public class MaintenanceTaskService {
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final MaintenancePlanRepository maintenancePlanRepository;
    private final WorkOrderRepository workOrderRepository;
    private final AssetRepository assetRepository;
    
    public MaintenanceTaskService(MaintenanceTaskRepository maintenanceTaskRepository,
                                 MaintenancePlanRepository maintenancePlanRepository,
                                 WorkOrderRepository workOrderRepository,
                                 AssetRepository assetRepository) {
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.maintenancePlanRepository = maintenancePlanRepository;
        this.workOrderRepository = workOrderRepository;
        this.assetRepository = assetRepository;
    }
    
    public List<MaintenanceTask> findByMaintenancePlanId(Long maintenancePlanId) {
        return maintenanceTaskRepository.findByMaintenancePlanIdOrderBySequenceAsc(maintenancePlanId);
    }
    
    @Transactional
    public List<WorkOrder> createWorkOrdersFromTasks(Long maintenancePlanId) {
        MaintenancePlan plan = maintenancePlanRepository.findById(maintenancePlanId)
                .orElseThrow(() -> new RuntimeException("Maintenance plan not found with id: " + maintenancePlanId));
        
        List<MaintenanceTask> tasks = maintenanceTaskRepository.findByMaintenancePlanIdOrderBySequenceAsc(maintenancePlanId);
        
        if (tasks.isEmpty()) {
            throw new RuntimeException("No tasks found for this maintenance plan");
        }
        
        List<WorkOrder> workOrders = new ArrayList<>();
        
        for (MaintenanceTask task : tasks) {
            // Check if there are any OPEN work orders for this task
            // Only skip if there's already an OPEN work order (not CLOSED)
            long openWorkOrdersCount = workOrderRepository.countByMaintenanceTaskIdAndStatusNot(
                task.getId(), "CLOSED");
            
            // Skip only if there's already an open work order for this task
            if (openWorkOrdersCount > 0) {
                continue;
            }
            
            // Create new work order for this task (all previous ones are closed)
            WorkOrder workOrder = new WorkOrder();
            workOrder.setAsset(plan.getAsset());
            workOrder.setDescription(task.getTaskDescription());
            workOrder.setStatus("OPEN");
            workOrder.setOpenedDate(LocalDate.now());
            workOrder.setSeverity("MEDIUM");
            workOrder.setMaintenancePlan(plan);
            workOrder.setMaintenanceTask(task);
            
            WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);
            // Update task's workOrder reference (for backward compatibility with OneToOne)
            task.setWorkOrder(savedWorkOrder);
            maintenanceTaskRepository.save(task);
            
            workOrders.add(savedWorkOrder);
        }
        
        return workOrders;
    }
}
