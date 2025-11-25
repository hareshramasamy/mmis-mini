import { useEffect, useState } from 'react';
import { maintenanceApi, assetsApi, workOrdersApi } from '../api/client';
import type { MaintenancePlan, Asset, MaintenanceTask } from '../types';

function Maintenance() {
  const [plans, setPlans] = useState<MaintenancePlan[]>([]);
  const [assets, setAssets] = useState<Asset[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showOverdueOnly, setShowOverdueOnly] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [editingPlan, setEditingPlan] = useState<MaintenancePlan | null>(null);
  const [expandedPlans, setExpandedPlans] = useState<Set<number>>(new Set());
  const [formData, setFormData] = useState({
    assetId: 0,
    frequencyDays: 30,
    description: '',
    lastPerformedDate: '',
    nextDueDate: '',
  });

  useEffect(() => {
    loadAssets();
    loadPlans();
  }, [showOverdueOnly]);

  const loadAssets = async () => {
    try {
      const data = await assetsApi.getAll();
      setAssets(data);
    } catch (err) {
      console.error('Failed to load assets', err);
    }
  };

  const loadPlans = async () => {
    try {
      setLoading(true);
      const data = showOverdueOnly
        ? await maintenanceApi.getOverdue()
        : await maintenanceApi.getAll();
      setPlans(data);
      setError(null);
      
      // Load tasks lazily - only when user expands a plan
      // Don't pre-load to avoid unnecessary API calls
    } catch (err) {
      setError('Failed to load maintenance plans');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = () => {
    setEditingPlan(null);
    setFormData({
      assetId: assets[0]?.id || 0,
      frequencyDays: 30,
      description: '',
      lastPerformedDate: '',
      nextDueDate: '',
    });
    setShowModal(true);
  };

  const handleEdit = (plan: MaintenancePlan) => {
    setEditingPlan(plan);
    setFormData({
      assetId: plan.asset.id,
      frequencyDays: plan.frequencyDays,
      description: plan.description || '',
      lastPerformedDate: plan.lastPerformedDate || '',
      nextDueDate: plan.nextDueDate || '',
    });
    setShowModal(true);
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this maintenance plan?')) {
      return;
    }
    try {
      await maintenanceApi.delete(id);
      loadPlans();
    } catch (err) {
      alert('Failed to delete maintenance plan');
      console.error(err);
    }
  };

  const handleMarkAsCompleted = async (id: number) => {
    if (!confirm('Mark this maintenance as completed? This will update the last performed date and calculate the next due date.')) {
      return;
    }
    try {
      await maintenanceApi.markAsCompleted(id);
      loadPlans();
    } catch (err) {
      alert('Failed to mark maintenance as completed');
      console.error(err);
    }
  };

  const handleToggleTasks = (planId: number) => {
    if (!planId) {
      return;
    }
    
    const newExpanded = new Set(expandedPlans);
    if (newExpanded.has(planId)) {
      newExpanded.delete(planId);
    } else {
      newExpanded.add(planId);
    }
    setExpandedPlans(newExpanded);
  };

  const handleCreateWorkOrdersFromTasks = async (plan: MaintenancePlan) => {
    if (!plan || !plan.id) {
      alert('Invalid maintenance plan');
      return;
    }
    
    if (!confirm(`Create work orders for all maintenance tasks for ${plan.asset.name}? This will create one work order per task.`)) {
      return;
    }
    try {
      const workOrders = await maintenanceApi.createWorkOrdersFromTasks(plan.id);
      alert(`Successfully created ${workOrders.length} work order(s)!`);
      loadPlans(); // Refresh to show updated status
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to create work orders');
      console.error(err);
    }
  };

  const handleCreateWorkOrder = async (plan: MaintenancePlan) => {
    // Fallback: create single work order if no tasks
    if (!confirm(`Create a work order for scheduled maintenance of ${plan.asset.name}?`)) {
      return;
    }
    try {
      const description = plan.description 
        ? `Scheduled maintenance: ${plan.description}`
        : `Scheduled maintenance for ${plan.asset.assetCode} - ${plan.asset.name}`;
      
      await workOrdersApi.create({
        assetId: plan.asset.id,
        description: description,
        status: 'OPEN',
        severity: 'MEDIUM',
      });
      alert('Work order created successfully!');
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to create work order');
      console.error(err);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const submitData: any = {
        assetId: formData.assetId,
        frequencyDays: formData.frequencyDays,
      };
      
      if (formData.description) {
        submitData.description = formData.description;
      }
      if (formData.lastPerformedDate) {
        submitData.lastPerformedDate = formData.lastPerformedDate;
      }
      if (formData.nextDueDate) {
        submitData.nextDueDate = formData.nextDueDate;
      }
      
      if (editingPlan) {
        await maintenanceApi.update(editingPlan.id, submitData);
      } else {
        await maintenanceApi.create(submitData);
      }
      setShowModal(false);
      loadPlans();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to save maintenance plan');
      console.error(err);
    }
  };

  const isOverdue = (plan: MaintenancePlan) => {
    if (!plan.nextDueDate) return false;
    return new Date(plan.nextDueDate) < new Date();
  };

  const getDaysUntilDue = (plan: MaintenancePlan) => {
    if (!plan.nextDueDate) return null;
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const dueDate = new Date(plan.nextDueDate);
    dueDate.setHours(0, 0, 0, 0);
    const diffTime = dueDate.getTime() - today.getTime();
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
  };

  const formatDaysUntilDue = (plan: MaintenancePlan) => {
    const days = getDaysUntilDue(plan);
    if (days === null) return 'N/A';
    if (days < 0) return `Overdue by ${Math.abs(days)} day${Math.abs(days) !== 1 ? 's' : ''}`;
    if (days === 0) return 'Due today';
    if (days === 1) return 'Due tomorrow';
    if (days <= 7) return `Due in ${days} days`;
    return `Due in ${days} days`;
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <h2>Maintenance Plans</h2>
      </div>

      {error && <div className="message message-error">{error}</div>}

      <div className="filter-bar">
        <label>
          <input
            type="checkbox"
            checked={showOverdueOnly}
            onChange={(e) => setShowOverdueOnly(e.target.checked)}
          />
          Show only overdue plans
        </label>
        <button className="button button-primary" onClick={handleCreate}>
          Create Maintenance Plan
        </button>
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>Asset Code</th>
              <th>Asset Name</th>
              <th>Description</th>
              <th>Frequency (days)</th>
              <th>Last Performed</th>
              <th>Next Due Date</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {plans.length === 0 ? (
              <tr>
                <td colSpan={8} className="empty-state">
                  No maintenance plans found
                </td>
              </tr>
            ) : (
              plans.map((plan) => {
                const overdue = isOverdue(plan);
                const daysUntilDue = getDaysUntilDue(plan);
                const isExpanded = expandedPlans.has(plan.id);
                const tasks = plan.tasks || [];
                const hasTasks = tasks.length > 0;
                
                return (
                  <>
                    <tr key={plan.id} className={overdue ? 'overdue' : ''}>
                      <td>
                        {(hasTasks || plan.description) && (
                          <button
                            onClick={() => handleToggleTasks(plan.id)}
                            style={{ background: 'none', border: 'none', cursor: 'pointer', marginRight: '0.5rem', fontSize: '0.8rem' }}
                            title={isExpanded ? 'Hide details' : 'Show details'}
                          >
                            {isExpanded ? '▼' : '▶'}
                          </button>
                        )}
                        {plan.asset.assetCode}
                      </td>
                      <td>{plan.asset.name}</td>
                      <td>
                        {plan.description || '-'}
                        {hasTasks && (
                          <span style={{ marginLeft: '0.5rem', color: '#7f8c8d', fontSize: '0.9rem' }}>
                            ({tasks.length} task{tasks.length !== 1 ? 's' : ''})
                          </span>
                        )}
                      </td>
                      <td>{plan.frequencyDays}</td>
                      <td>{plan.lastPerformedDate || '-'}</td>
                      <td>
                        {plan.nextDueDate || '-'}
                        {overdue && (
                          <span style={{ color: '#e74c3c', marginLeft: '0.5rem', fontWeight: 'bold' }}>
                            (OVERDUE)
                          </span>
                        )}
                      </td>
                      <td>
                        {daysUntilDue !== null && (
                          <span style={{ 
                            color: overdue ? '#e74c3c' : daysUntilDue <= 7 ? '#f39c12' : '#27ae60',
                            fontWeight: overdue || daysUntilDue <= 7 ? 'bold' : 'normal'
                          }}>
                            {formatDaysUntilDue(plan)}
                          </span>
                        )}
                      </td>
                      <td className="actions-cell">
                        <button
                          className="button button-success"
                          onClick={() => handleMarkAsCompleted(plan.id)}
                          title="Mark as completed"
                        >
                          ✓ Complete
                        </button>
                        {overdue && hasTasks && (
                          <button
                            className="button button-primary"
                            onClick={() => handleCreateWorkOrdersFromTasks(plan)}
                            title="Create work orders for all tasks"
                          >
                            Create WOs
                          </button>
                        )}
                        {overdue && !hasTasks && (
                          <button
                            className="button button-primary"
                            onClick={() => handleCreateWorkOrder(plan)}
                            title="Create single work order"
                          >
                            Create WO
                          </button>
                        )}
                        <button
                          className="button button-secondary"
                          onClick={() => handleEdit(plan)}
                          title="Edit plan"
                        >
                          Edit
                        </button>
                        <button
                          className="button button-danger"
                          onClick={() => handleDelete(plan.id)}
                          title="Delete plan"
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                    {isExpanded && hasTasks && (
                      <tr key={`${plan.id}-tasks`}>
                        <td colSpan={8} style={{ padding: '1rem', backgroundColor: '#f9f9f9' }}>
                          <div style={{ marginLeft: '2rem' }}>
                            <strong>Maintenance Tasks:</strong>
                            <ul style={{ marginTop: '0.5rem', paddingLeft: '1.5rem' }}>
                              {tasks
                                .sort((a, b) => (a.sequence || 0) - (b.sequence || 0))
                                .map((task) => (
                                  <li key={task.id} style={{ marginBottom: '0.5rem' }}>
                                    <strong>{task.sequence}.</strong> {task.taskDescription}
                                  </li>
                                ))}
                            </ul>
                          </div>
                        </td>
                      </tr>
                    )}
                  </>
                );
              })
            )}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal" onClick={() => setShowModal(false)}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editingPlan ? 'Edit Maintenance Plan' : 'Create Maintenance Plan'}</h3>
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
                <label>Frequency (days) *</label>
                <input
                  type="number"
                  min="1"
                  value={formData.frequencyDays}
                  onChange={(e) => setFormData({ ...formData, frequencyDays: Number(e.target.value) })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Description</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  placeholder="Maintenance description or task list (separate multiple tasks with commas or semicolons)..."
                  rows={4}
                />
                <small style={{ color: '#7f8c8d', fontSize: '0.8rem' }}>
                  Tasks will be automatically created from description. Example: "Oil change, Filter replacement, Inspection"
                </small>
              </div>
              <div className="form-group">
                <label>Last Performed Date</label>
                <input
                  type="date"
                  value={formData.lastPerformedDate}
                  onChange={(e) => setFormData({ ...formData, lastPerformedDate: e.target.value })}
                />
                <small style={{ color: '#7f8c8d', fontSize: '0.8rem' }}>
                  Leave empty if maintenance hasn't been performed yet
                </small>
              </div>
              <div className="form-group">
                <label>Next Due Date</label>
                <input
                  type="date"
                  value={formData.nextDueDate}
                  onChange={(e) => setFormData({ ...formData, nextDueDate: e.target.value })}
                />
                <small style={{ color: '#7f8c8d', fontSize: '0.8rem' }}>
                  Will be calculated automatically if last performed date is provided
                </small>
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
                  {editingPlan ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default Maintenance;