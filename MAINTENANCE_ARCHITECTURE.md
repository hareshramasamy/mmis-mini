# Maintenance Plan Architecture with Tasks

## Overview

The maintenance system now uses a three-tier architecture with an intermediate entity (`MaintenanceTask`) that links `MaintenancePlan` to `WorkOrder`.

## Entity Relationship Diagram

```
MaintenancePlan (1) ──────< (Many) MaintenanceTask (1) ──────< (One) WorkOrder
       │                                                               │
       └───────────────────────────────────────────────────────────────┘
                              (Many) ──────< (One)
```

## How It Works

### 1. Maintenance Plan Creation

When you create a maintenance plan:
- **Description** is parsed automatically to create individual `MaintenanceTask` entities
- Tasks are created by splitting the description on commas, semicolons, or newlines
- Each task gets a sequence number (1, 2, 3, etc.)

**Example:**
```
Description: "Oil change, Filter replacement, Inspection"
↓ Creates:
  - Task 1: "Oil change"
  - Task 2: "Filter replacement"  
  - Task 3: "Inspection"
```

### 2. Creating Work Orders from Tasks

When maintenance is overdue:
- Click **"Create WOs"** button (shows for overdue plans with tasks)
- This creates **one work order per task**
- Each work order is linked to:
  - The maintenance plan
  - The specific maintenance task
  - The asset

**Result:**
- Plan with 3 tasks → Creates 3 work orders
- Each work order has a specific task description
- Work orders can be tracked individually

### 3. Auto-Completion Logic

When you **close a work order**:
1. System checks if this work order belongs to a maintenance plan
2. System counts remaining open work orders for that plan
3. **If all work orders are CLOSED:**
   - Automatically marks maintenance plan as completed
   - Sets `lastPerformedDate` to today
   - Calculates new `nextDueDate` (today + frequencyDays)
   - Plan status changes from overdue → up-to-date

**Example Flow:**
```
Maintenance Plan: "Engine Service" (3 tasks)
├── Work Order 1: "Oil change" [CLOSED]
├── Work Order 2: "Filter replacement" [OPEN]
└── Work Order 3: "Inspection" [OPEN]

User closes Work Order 2 → Still 1 open (Work Order 3)

User closes Work Order 3 → All closed! 
→ Maintenance Plan automatically completed!
→ lastPerformedDate = today
→ nextDueDate = today + 30 days
```

## Database Schema

### MaintenanceTask (NEW)
- `id` - Primary Key
- `maintenance_plan_id` - Foreign Key to MaintenancePlan
- `task_description` - Individual task description
- `sequence` - Order of task (1, 2, 3...)
- `work_order_id` - Optional link to created WorkOrder

### MaintenancePlan (UPDATED)
- `id` - Primary Key
- `asset_id` - Foreign Key to Asset
- `frequencyDays` - Maintenance frequency
- `description` - Overall plan description
- `lastPerformedDate` - Last completion date
- `nextDueDate` - Next due date
- **NEW:** Has collection of `MaintenanceTask` entities

### WorkOrder (UPDATED)
- `id` - Primary Key
- `asset_id` - Foreign Key to Asset
- `description` - Work order description
- `status` - OPEN | IN_PROGRESS | CLOSED
- `maintenance_plan_id` - Optional Foreign Key to MaintenancePlan
- `maintenance_task_id` - Optional Foreign Key to MaintenanceTask

## API Endpoints

### Maintenance Plans
- `GET /api/maintenance/plans` - Get all plans (includes tasks)
- `POST /api/maintenance/plans` - Create plan (auto-creates tasks from description)
- `PUT /api/maintenance/plans/{id}` - Update plan
- `DELETE /api/maintenance/plans/{id}` - Delete plan
- `PATCH /api/maintenance/plans/{id}/complete` - Manually mark as completed

### Maintenance Tasks (NEW)
- `GET /api/maintenance/plans/{id}/tasks` - Get all tasks for a plan

### Work Orders from Tasks (NEW)
- `POST /api/maintenance/plans/{id}/create-workorders` - Create work orders for all tasks

## Frontend Features

1. **Task Display**
   - Expandable rows to show/hide tasks
   - Task count shown in description column
   - Tasks displayed with sequence numbers

2. **Create Work Orders**
   - "Create WOs" button for overdue plans with tasks
   - Creates one work order per task automatically
   - All work orders linked to the maintenance plan

3. **Auto-Completion**
   - When all work orders are closed, plan automatically completes
   - No manual action needed
   - Due dates update automatically

## Benefits

✅ **Granular Tracking** - Each task can be tracked separately  
✅ **Better Organization** - Multiple work orders per maintenance cycle  
✅ **Automated Workflow** - Auto-completion when all work is done  
✅ **Flexible** - Can create plan first, tasks later, work orders when needed  
✅ **Clear Relationships** - Know which work orders belong to which maintenance plan

## Example Workflow

1. **Create Maintenance Plan:**
   - Description: "Oil change, Filter replacement, Inspection"
   - Frequency: 30 days
   - System creates 3 tasks automatically

2. **Maintenance Becomes Overdue:**
   - Plan shows as overdue in Maintenance page
   - "Create WOs" button appears

3. **Create Work Orders:**
   - Click "Create WOs"
   - System creates 3 work orders:
     - WO #1: "Oil change" for Asset TRN-001
     - WO #2: "Filter replacement" for Asset TRN-001
     - WO #3: "Inspection" for Asset TRN-001

4. **Work Execution:**
   - Technicians complete work orders one by one
   - Close each work order when done

5. **Auto-Completion:**
   - When last work order is closed
   - Maintenance plan automatically completes
   - `lastPerformedDate` = today
   - `nextDueDate` = today + 30 days
   - Plan no longer shows as overdue
