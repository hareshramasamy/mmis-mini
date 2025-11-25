package com.example.mmis.repository;

import com.example.mmis.entity.MaintenancePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenancePlanRepository extends JpaRepository<MaintenancePlan, Long> {
    List<MaintenancePlan> findByNextDueDateBefore(LocalDate date);
    List<MaintenancePlan> findByAssetId(Long assetId);
}
