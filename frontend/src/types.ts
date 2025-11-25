export interface Asset {
  id: number;
  assetCode: string;
  name: string;
  location: string;
  status: string;
}

export interface WorkOrder {
  id: number;
  asset: Asset;
  description: string;
  status: string;
  openedDate: string;
  closedDate: string | null;
  severity?: string;
}

export interface MaintenanceTask {
  id: number;
  taskDescription: string;
  sequence: number;
  maintenancePlanId?: number;
}

export interface MaintenancePlan {
  id: number;
  asset: Asset;
  frequencyDays: number;
  lastPerformedDate: string | null;
  nextDueDate: string | null;
  description?: string | null;
  tasks?: MaintenanceTask[];
}

export interface Metrics {
  totalAssets: number;
  openWorkOrders: number;
  overdueMaintenance: number;
}

export interface CsvUploadResponse {
  recordsCreated: number;
  recordsSkipped: number;
  errors: string[];
}
