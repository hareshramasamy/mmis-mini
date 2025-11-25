package com.example.mmis.controller;

import com.example.mmis.dto.WorkOrderRequestDto;
import com.example.mmis.entity.WorkOrder;
import com.example.mmis.service.WorkOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workorders")
public class WorkOrderController {
    private final WorkOrderService workOrderService;
    
    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }
    
    @GetMapping
    public ResponseEntity<List<WorkOrder>> getAllWorkOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long assetId) {
        
        List<WorkOrder> workOrders;
        
        if (status != null && assetId != null) {
            workOrders = workOrderService.findAll().stream()
                    .filter(wo -> wo.getStatus().equals(status) && wo.getAsset().getId().equals(assetId))
                    .toList();
        } else if (status != null) {
            workOrders = workOrderService.findByStatus(status);
        } else if (assetId != null) {
            workOrders = workOrderService.findByAssetId(assetId);
        } else {
            workOrders = workOrderService.findAll();
        }
        
        return ResponseEntity.ok(workOrders);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WorkOrder> getWorkOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<WorkOrder> createWorkOrder(@Valid @RequestBody WorkOrderRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.create(dto));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<WorkOrder> updateWorkOrder(@PathVariable Long id, @Valid @RequestBody WorkOrderRequestDto dto) {
        return ResponseEntity.ok(workOrderService.update(id, dto));
    }
    
    @PatchMapping("/{id}/close")
    public ResponseEntity<WorkOrder> closeWorkOrder(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.close(id));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkOrder(@PathVariable Long id) {
        workOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
