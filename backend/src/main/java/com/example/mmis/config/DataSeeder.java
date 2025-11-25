package com.example.mmis.config;

import com.example.mmis.entity.Asset;
import com.example.mmis.entity.MaintenancePlan;
import com.example.mmis.entity.MaintenanceTask;
import com.example.mmis.entity.WorkOrder;
import com.example.mmis.repository.AssetRepository;
import com.example.mmis.repository.MaintenancePlanRepository;
import com.example.mmis.repository.MaintenanceTaskRepository;
import com.example.mmis.repository.WorkOrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {
    private final AssetRepository assetRepository;
    private final MaintenancePlanRepository maintenancePlanRepository;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final WorkOrderRepository workOrderRepository;
    
    public DataSeeder(AssetRepository assetRepository, MaintenancePlanRepository maintenancePlanRepository, MaintenanceTaskRepository maintenanceTaskRepository, WorkOrderRepository workOrderRepository) {
        this.assetRepository = assetRepository;
        this.maintenancePlanRepository = maintenancePlanRepository;
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.workOrderRepository = workOrderRepository;
    }
    
    @Override
    public void run(String... args) throws Exception {
        // Create sample assets
        Asset asset1 = new Asset();
        asset1.setAssetCode("TRN-001");
        asset1.setName("Train Engine Alpha");
        asset1.setLocation("Platform 1");
        asset1.setStatus("ACTIVE");
        
        Asset asset2 = new Asset();
        asset2.setAssetCode("TRN-002");
        asset2.setName("Train Engine Beta");
        asset2.setLocation("Platform 2");
        asset2.setStatus("ACTIVE");
        
        Asset asset3 = new Asset();
        asset3.setAssetCode("COMP-001");
        asset3.setName("Brake System A");
        asset3.setLocation("Workshop A");
        asset3.setStatus("ACTIVE");
        
        Asset asset4 = new Asset();
        asset4.setAssetCode("COMP-002");
        asset4.setName("HVAC Unit 1");
        asset4.setLocation("Station Building");
        asset4.setStatus("INACTIVE");
        
        asset1 = assetRepository.save(asset1);
        asset2 = assetRepository.save(asset2);
        asset3 = assetRepository.save(asset3);
        asset4 = assetRepository.save(asset4);
        
        // Create sample maintenance plans
        MaintenancePlan plan1 = new MaintenancePlan();
        plan1.setAsset(asset1);
        plan1.setFrequencyDays(30);
        plan1.setLastPerformedDate(LocalDate.now().minusDays(35)); // Overdue
        plan1.setNextDueDate(LocalDate.now().minusDays(5));
        plan1.setDescription("Engine oil change, filter replacement, and general inspection");
        plan1 = maintenancePlanRepository.save(plan1);
        
        // Create tasks for plan1
        MaintenanceTask task1_1 = new MaintenanceTask();
        task1_1.setMaintenancePlan(plan1);
        task1_1.setTaskDescription("Engine oil change");
        task1_1.setSequence(1);
        maintenanceTaskRepository.save(task1_1);
        
        MaintenanceTask task1_2 = new MaintenanceTask();
        task1_2.setMaintenancePlan(plan1);
        task1_2.setTaskDescription("Filter replacement");
        task1_2.setSequence(2);
        maintenanceTaskRepository.save(task1_2);
        
        MaintenanceTask task1_3 = new MaintenanceTask();
        task1_3.setMaintenancePlan(plan1);
        task1_3.setTaskDescription("General inspection");
        task1_3.setSequence(3);
        maintenanceTaskRepository.save(task1_3);
        
        MaintenancePlan plan2 = new MaintenancePlan();
        plan2.setAsset(asset2);
        plan2.setFrequencyDays(60);
        plan2.setLastPerformedDate(LocalDate.now().minusDays(30));
        plan2.setNextDueDate(LocalDate.now().plusDays(30)); // Not overdue
        plan2.setDescription("Complete brake system inspection and fluid check");
        plan2 = maintenancePlanRepository.save(plan2);
        
        // Create tasks for plan2
        MaintenanceTask task2_1 = new MaintenanceTask();
        task2_1.setMaintenancePlan(plan2);
        task2_1.setTaskDescription("Brake system inspection");
        task2_1.setSequence(1);
        maintenanceTaskRepository.save(task2_1);
        
        MaintenanceTask task2_2 = new MaintenanceTask();
        task2_2.setMaintenancePlan(plan2);
        task2_2.setTaskDescription("Brake fluid check");
        task2_2.setSequence(2);
        maintenanceTaskRepository.save(task2_2);
        
        MaintenancePlan plan3 = new MaintenancePlan();
        plan3.setAsset(asset3);
        plan3.setFrequencyDays(90);
        plan3.setLastPerformedDate(LocalDate.now().minusDays(100)); // Overdue
        plan3.setNextDueDate(LocalDate.now().minusDays(10));
        plan3.setDescription("Calibrate brake pressure, inspect pads and rotors");
        plan3 = maintenancePlanRepository.save(plan3);
        
        // Create tasks for plan3
        MaintenanceTask task3_1 = new MaintenanceTask();
        task3_1.setMaintenancePlan(plan3);
        task3_1.setTaskDescription("Calibrate brake pressure");
        task3_1.setSequence(1);
        maintenanceTaskRepository.save(task3_1);
        
        MaintenanceTask task3_2 = new MaintenanceTask();
        task3_2.setMaintenancePlan(plan3);
        task3_2.setTaskDescription("Inspect brake pads");
        task3_2.setSequence(2);
        maintenanceTaskRepository.save(task3_2);
        
        MaintenanceTask task3_3 = new MaintenanceTask();
        task3_3.setMaintenancePlan(plan3);
        task3_3.setTaskDescription("Inspect brake rotors");
        task3_3.setSequence(3);
        maintenanceTaskRepository.save(task3_3);
        
        // Create sample work orders
        WorkOrder wo1 = new WorkOrder();
        wo1.setAsset(asset1);
        wo1.setDescription("Routine inspection required");
        wo1.setStatus("OPEN");
        wo1.setOpenedDate(LocalDate.now().minusDays(2));
        wo1.setSeverity("MEDIUM");
        workOrderRepository.save(wo1);
        
        WorkOrder wo2 = new WorkOrder();
        wo2.setAsset(asset2);
        wo2.setDescription("Replace worn brake pads");
        wo2.setStatus("IN_PROGRESS");
        wo2.setOpenedDate(LocalDate.now().minusDays(5));
        wo2.setSeverity("HIGH");
        workOrderRepository.save(wo2);
        
        WorkOrder wo3 = new WorkOrder();
        wo3.setAsset(asset3);
        wo3.setDescription("Oil change completed");
        wo3.setStatus("CLOSED");
        wo3.setOpenedDate(LocalDate.now().minusDays(10));
        wo3.setClosedDate(LocalDate.now().minusDays(8));
        wo3.setSeverity("LOW");
        workOrderRepository.save(wo3);
        
        WorkOrder wo4 = new WorkOrder();
        wo4.setAsset(asset1);
        wo4.setDescription("Check engine performance");
        wo4.setStatus("OPEN");
        wo4.setOpenedDate(LocalDate.now());
        wo4.setSeverity("LOW");
        workOrderRepository.save(wo4);
    }
}
