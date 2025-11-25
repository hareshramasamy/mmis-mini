package com.example.mmis.repository;

import com.example.mmis.entity.MaintenanceTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
    List<MaintenanceTask> findByMaintenancePlanId(Long maintenancePlanId);
    List<MaintenanceTask> findByMaintenancePlanIdOrderBySequenceAsc(Long maintenancePlanId);
}
