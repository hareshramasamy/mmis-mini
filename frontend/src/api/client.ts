import axios from 'axios';
import type { Asset, WorkOrder, MaintenancePlan, MaintenanceTask, Metrics, CsvUploadResponse } from '../types';

const API_BASE_URL = 'http://localhost:8080/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Assets API
export const assetsApi = {
  getAll: () => apiClient.get<Asset[]>('/assets').then(res => res.data),
  getById: (id: number) => apiClient.get<Asset>(`/assets/${id}`).then(res => res.data),
  create: (asset: Omit<Asset, 'id'>) => apiClient.post<Asset>('/assets', asset).then(res => res.data),
  update: (id: number, asset: Partial<Asset>) => apiClient.put<Asset>(`/assets/${id}`, asset).then(res => res.data),
  delete: (id: number) => apiClient.delete(`/assets/${id}`),
  uploadCsv: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return apiClient.post<CsvUploadResponse>('/assets/upload-csv', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    }).then(res => res.data);
  },
};

// Work Orders API
export const workOrdersApi = {
  getAll: (status?: string, assetId?: number) => {
    const params = new URLSearchParams();
    if (status) params.append('status', status);
    if (assetId) params.append('assetId', assetId.toString());
    return apiClient.get<WorkOrder[]>(`/workorders?${params.toString()}`).then(res => res.data);
  },
  getById: (id: number) => apiClient.get<WorkOrder>(`/workorders/${id}`).then(res => res.data),
  create: (workOrder: { assetId: number; description: string; status?: string; severity?: string }) =>
    apiClient.post<WorkOrder>('/workorders', workOrder).then(res => res.data),
  update: (id: number, workOrder: Partial<WorkOrder>) =>
    apiClient.put<WorkOrder>(`/workorders/${id}`, workOrder).then(res => res.data),
  close: (id: number) => apiClient.patch<WorkOrder>(`/workorders/${id}/close`).then(res => res.data),
  delete: (id: number) => apiClient.delete(`/workorders/${id}`),
};

// Maintenance Plans API
export const maintenanceApi = {
  getAll: () => apiClient.get<MaintenancePlan[]>('/maintenance/plans').then(res => res.data),
  getOverdue: () => apiClient.get<MaintenancePlan[]>('/maintenance/overdue').then(res => res.data),
  create: (plan: { assetId: number; frequencyDays: number; lastPerformedDate?: string; nextDueDate?: string; description?: string; tasks?: Array<{ taskDescription: string; sequence: number }> }) =>
    apiClient.post<MaintenancePlan>('/maintenance/plans', plan).then(res => res.data),
  update: (id: number, plan: { assetId: number; frequencyDays: number; lastPerformedDate?: string; nextDueDate?: string; description?: string; tasks?: Array<{ taskDescription: string; sequence: number }> }) =>
    apiClient.put<MaintenancePlan>(`/maintenance/plans/${id}`, plan).then(res => res.data),
  delete: (id: number) => apiClient.delete(`/maintenance/plans/${id}`),
  markAsCompleted: (id: number) => apiClient.patch<MaintenancePlan>(`/maintenance/plans/${id}/complete`).then(res => res.data),
  getTasks: (id: number) => apiClient.get<MaintenanceTask[]>(`/maintenance/plans/${id}/tasks`).then(res => res.data),
  createWorkOrdersFromTasks: (id: number) => apiClient.post<WorkOrder[]>(`/maintenance/plans/${id}/create-workorders`).then(res => res.data),
};

// Metrics API
export const metricsApi = {
  get: () => apiClient.get<Metrics>('/metrics').then(res => res.data),
};
