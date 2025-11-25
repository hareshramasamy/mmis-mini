import { useEffect, useState } from 'react';
import { metricsApi } from '../api/client';
import type { Metrics } from '../types';

function Dashboard() {
  const [metrics, setMetrics] = useState<Metrics | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    loadMetrics();
  }, []);

  const loadMetrics = async () => {
    try {
      setLoading(true);
      const data = await metricsApi.get();
      setMetrics(data);
      setError(null);
    } catch (err) {
      setError('Failed to load metrics');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  if (error) {
    return <div className="message message-error">{error}</div>;
  }

  return (
    <div>
      <div className="page-header">
        <h2>Dashboard</h2>
      </div>
      <div className="dashboard-cards">
        <div className="card">
          <h3>Total Assets</h3>
          <div className="value">{metrics?.totalAssets || 0}</div>
        </div>
        <div className="card">
          <h3>Open Work Orders</h3>
          <div className="value">{metrics?.openWorkOrders || 0}</div>
        </div>
        <div className="card">
          <h3>Overdue Maintenance</h3>
          <div className="value">{metrics?.overdueMaintenance || 0}</div>
        </div>
      </div>
    </div>
  );
}

export default Dashboard;
