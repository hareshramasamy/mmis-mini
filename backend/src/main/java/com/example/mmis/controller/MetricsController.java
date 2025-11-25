package com.example.mmis.controller;

import com.example.mmis.service.AssetService;
import com.example.mmis.service.MaintenancePlanService;
import com.example.mmis.service.WorkOrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {
    private final AssetService assetService;
    private final WorkOrderService workOrderService;
    private final MaintenancePlanService maintenancePlanService;
    
    public MetricsController(AssetService assetService, WorkOrderService workOrderService, MaintenancePlanService maintenancePlanService) {
        this.assetService = assetService;
        this.workOrderService = workOrderService;
        this.maintenancePlanService = maintenancePlanService;
    }
    
    @GetMapping
    public ResponseEntity<MetricsDto> getMetrics() {
        MetricsDto metrics = new MetricsDto();
        metrics.setTotalAssets(assetService.findAll().size());
        metrics.setOpenWorkOrders(workOrderService.findByStatus("OPEN").size());
        metrics.setOverdueMaintenance(maintenancePlanService.findOverdue().size());
        return ResponseEntity.ok(metrics);
    }
    
    static class MetricsDto {
        private long totalAssets;
        private long openWorkOrders;
        private long overdueMaintenance;
        
        public long getTotalAssets() {
            return totalAssets;
        }
        
        public void setTotalAssets(long totalAssets) {
            this.totalAssets = totalAssets;
        }
        
        public long getOpenWorkOrders() {
            return openWorkOrders;
        }
        
        public void setOpenWorkOrders(long openWorkOrders) {
            this.openWorkOrders = openWorkOrders;
        }
        
        public long getOverdueMaintenance() {
            return overdueMaintenance;
        }
        
        public void setOverdueMaintenance(long overdueMaintenance) {
            this.overdueMaintenance = overdueMaintenance;
        }
    }
}
