package com.example.mmis.service;

import com.example.mmis.dto.WorkOrderRequestDto;
import com.example.mmis.entity.Asset;
import com.example.mmis.entity.MaintenancePlan;
import com.example.mmis.entity.MaintenanceTask;
import com.example.mmis.entity.WorkOrder;
import com.example.mmis.repository.AssetRepository;
import com.example.mmis.repository.WorkOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkOrderService {
    private final WorkOrderRepository workOrderRepository;
    private final AssetRepository assetRepository;
    private final MaintenancePlanService maintenancePlanService;
    
    public WorkOrderService(WorkOrderRepository workOrderRepository, 
                           AssetRepository assetRepository,
                           MaintenancePlanService maintenancePlanService) {
        this.workOrderRepository = workOrderRepository;
        this.assetRepository = assetRepository;
        this.maintenancePlanService = maintenancePlanService;
    }
    
    public List<WorkOrder> findAll() {
        return workOrderRepository.findAll();
    }
    
    public WorkOrder findById(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Work order not found with id: " + id));
    }
    
    public List<WorkOrder> findByStatus(String status) {
        return workOrderRepository.findByStatus(status);
    }
    
    public List<WorkOrder> findByAssetId(Long assetId) {
        return workOrderRepository.findByAssetId(assetId);
    }
    
    @Transactional
    public WorkOrder create(WorkOrderRequestDto dto) {
        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + dto.getAssetId()));
        
        WorkOrder workOrder = new WorkOrder();
        workOrder.setAsset(asset);
        workOrder.setDescription(dto.getDescription());
        workOrder.setStatus(dto.getStatus() != null ? dto.getStatus() : "OPEN");
        workOrder.setOpenedDate(LocalDate.now());
        workOrder.setSeverity(dto.getSeverity());
        
        return workOrderRepository.save(workOrder);
    }
    
    @Transactional
    public WorkOrder update(Long id, WorkOrderRequestDto dto) {
        WorkOrder workOrder = findById(id);
        
        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() -> new RuntimeException("Asset not found with id: " + dto.getAssetId()));
        
        workOrder.setAsset(asset);
        workOrder.setDescription(dto.getDescription());
        MaintenancePlan maintenancePlan = workOrder.getMaintenancePlan();
        
        if (dto.getStatus() != null) {
            workOrder.setStatus(dto.getStatus());
            
            // Set closedDate if status is CLOSED
            if ("CLOSED".equals(dto.getStatus()) && workOrder.getClosedDate() == null) {
                workOrder.setClosedDate(LocalDate.now());
            }
            // Clear closedDate if status is not CLOSED
            if (!"CLOSED".equals(dto.getStatus())) {
                workOrder.setClosedDate(null);
            }
        }
        if (dto.getSeverity() != null) {
            workOrder.setSeverity(dto.getSeverity());
        }
        
        WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);
        
        // Check if all work orders for this maintenance plan are closed
        if ("CLOSED".equals(dto.getStatus())) {
            Long maintenancePlanId = workOrderRepository.findMaintenancePlanIdByWorkOrderId(id)
                    .orElse(null);
            if (maintenancePlanId != null) {
                maintenancePlanService.checkAndCompletePlanIfAllWorkOrdersClosed(maintenancePlanId);
            }
        }
        
        return savedWorkOrder;
    }
    
    @Transactional
    public WorkOrder close(Long id) {
        WorkOrder workOrder = findById(id);
        
        // Get maintenance plan ID directly from database to avoid LAZY loading issues
        Long maintenancePlanId = workOrderRepository.findMaintenancePlanIdByWorkOrderId(id)
                .orElse(null);
        
        workOrder.setStatus("CLOSED");
        workOrder.setClosedDate(LocalDate.now());
        WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);
        
        // Check if all work orders for this maintenance plan are closed
        if (maintenancePlanId != null) {
            maintenancePlanService.checkAndCompletePlanIfAllWorkOrdersClosed(maintenancePlanId);
        }
        
        return savedWorkOrder;
    }
    
    @Transactional
    public void delete(Long id) {
        WorkOrder workOrder = findById(id);
        workOrderRepository.delete(workOrder);
    }
}
