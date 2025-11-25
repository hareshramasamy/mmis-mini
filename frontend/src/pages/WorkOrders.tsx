import { useEffect, useState } from 'react';
import { workOrdersApi, assetsApi } from '../api/client';
import type { WorkOrder, Asset } from '../types';

function WorkOrders() {
  const [workOrders, setWorkOrders] = useState<WorkOrder[]>([]);
  const [assets, setAssets] = useState<Asset[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showModal, setShowModal] = useState(false);
  const [editingWorkOrder, setEditingWorkOrder] = useState<WorkOrder | null>(null);
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [formData, setFormData] = useState({
    assetId: 0,
    description: '',
    status: 'OPEN',
    severity: 'MEDIUM',
  });

  useEffect(() => {
    loadAssets();
    loadWorkOrders();
  }, [statusFilter]);

  const loadAssets = async () => {
    try {
      const data = await assetsApi.getAll();
      setAssets(data);
    } catch (err) {
      console.error('Failed to load assets', err);
    }
  };

  const loadWorkOrders = async () => {
    try {
      setLoading(true);
      const data = await workOrdersApi.getAll(statusFilter || undefined);
      setWorkOrders(data);
      setError(null);
    } catch (err) {
      setError('Failed to load work orders');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = () => {
    setEditingWorkOrder(null);
    setFormData({
      assetId: assets[0]?.id || 0,
      description: '',
      status: 'OPEN',
      severity: 'MEDIUM',
    });
    setShowModal(true);
  };

  const handleEdit = (workOrder: WorkOrder) => {
    setEditingWorkOrder(workOrder);
    setFormData({
      assetId: workOrder.asset.id,
      description: workOrder.description,
      status: workOrder.status,
      severity: workOrder.severity || 'MEDIUM',
    });
    setShowModal(true);
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this work order?')) {
      return;
    }
    try {
      await workOrdersApi.delete(id);
      loadWorkOrders();
    } catch (err) {
      alert('Failed to delete work order');
      console.error(err);
    }
  };

  const handleClose = async (id: number) => {
    try {
      await workOrdersApi.close(id);
      loadWorkOrders();
    } catch (err) {
      alert('Failed to close work order');
      console.error(err);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingWorkOrder) {
        await workOrdersApi.update(editingWorkOrder.id, {
          assetId: formData.assetId,
          description: formData.description,
          status: formData.status,
          severity: formData.severity,
        });
      } else {
        await workOrdersApi.create(formData);
      }
      setShowModal(false);
      loadWorkOrders();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to save work order');
      console.error(err);
    }
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <h2>Work Orders</h2>
      </div>

      {error && <div className="message message-error">{error}</div>}

      <div className="filter-bar">
        <label>Filter by Status:</label>
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
        >
          <option value="">All</option>
          <option value="OPEN">OPEN</option>
          <option value="IN_PROGRESS">IN_PROGRESS</option>
          <option value="CLOSED">CLOSED</option>
        </select>
        <button className="button button-primary" onClick={handleCreate}>
          Create Work Order
        </button>
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>Asset Code</th>
              <th>Description</th>
              <th>Status</th>
              <th>Severity</th>
              <th>Opened Date</th>
              <th>Closed Date</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {workOrders.length === 0 ? (
              <tr>
                <td colSpan={7} className="empty-state">
                  No work orders found
                </td>
              </tr>
            ) : (
              workOrders.map((wo) => (
                <tr key={wo.id}>
                  <td>{wo.asset.assetCode}</td>
                  <td>{wo.description}</td>
                  <td>
                    <span className={`status-badge status-${wo.status}`}>
                      {wo.status}
                    </span>
                  </td>
                  <td>{wo.severity || 'N/A'}</td>
                  <td>{wo.openedDate}</td>
                  <td>{wo.closedDate || '-'}</td>
                  <td className="actions-cell">
                    <button
                      className="button button-secondary"
                      onClick={() => handleEdit(wo)}
                    >
                      Edit
                    </button>
                    {wo.status !== 'CLOSED' && (
                      <button
                        className="button button-success"
                        onClick={() => handleClose(wo.id)}
                      >
                        Close
                      </button>
                    )}
                    <button
                      className="button button-danger"
                      onClick={() => handleDelete(wo.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal" onClick={() => setShowModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editingWorkOrder ? 'Edit Work Order' : 'Create Work Order'}</h3>
              <button className="close-button" onClick={() => setShowModal(false)}>
                ×
              </button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Asset *</label>
                <select
                  value={formData.assetId}
                  onChange={(e) => setFormData({ ...formData, assetId: Number(e.target.value) })}
                  required
                >
                  <option value="">Select an asset</option>
                  {assets.map((asset) => (
                    <option key={asset.id} value={asset.id}>
                      {asset.assetCode} - {asset.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Description *</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Status</label>
                <select
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                >
                  <option value="OPEN">OPEN</option>
                  <option value="IN_PROGRESS">IN_PROGRESS</option>
                  <option value="CLOSED">CLOSED</option>
                </select>
              </div>
              <div className="form-group">
                <label>Severity</label>
                <select
                  value={formData.severity}
                  onChange={(e) => setFormData({ ...formData, severity: e.target.value })}
                >
                  <option value="LOW">LOW</option>
                  <option value="MEDIUM">MEDIUM</option>
                  <option value="HIGH">HIGH</option>
                </select>
              </div>
              <div className="form-actions">
                <button
                  type="button"
                  className="button button-secondary"
                  onClick={() => setShowModal(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="button button-primary">
                  {editingWorkOrder ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default WorkOrders;
