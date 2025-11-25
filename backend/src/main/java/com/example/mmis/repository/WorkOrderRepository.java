package com.example.mmis.repository;

import com.example.mmis.entity.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    List<WorkOrder> findByStatus(String status);
    List<WorkOrder> findByAssetId(Long assetId);
    List<WorkOrder> findByMaintenancePlanId(Long maintenancePlanId);
    long countByMaintenancePlanIdAndStatusNot(Long maintenancePlanId, String status);
    long countByMaintenancePlanId(Long maintenancePlanId);
    
    @Query(value = "SELECT maintenance_plan_id FROM work_orders WHERE id = :workOrderId", nativeQuery = true)
    Optional<Long> findMaintenancePlanIdByWorkOrderId(@Param("workOrderId") Long workOrderId);
    
    // Check if there are any open work orders for a maintenance task
    long countByMaintenanceTaskIdAndStatusNot(Long maintenanceTaskId, String status);
}
