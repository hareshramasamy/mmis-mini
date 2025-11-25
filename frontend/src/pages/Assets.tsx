import { useEffect, useState } from 'react';
import { assetsApi } from '../api/client';
import type { Asset, CsvUploadResponse } from '../types';

function Assets() {
  const [assets, setAssets] = useState<Asset[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showModal, setShowModal] = useState(false);
  const [editingAsset, setEditingAsset] = useState<Asset | null>(null);
  const [formData, setFormData] = useState({
    assetCode: '',
    name: '',
    location: '',
    status: 'ACTIVE',
  });
  const [csvFile, setCsvFile] = useState<File | null>(null);
  const [uploadResult, setUploadResult] = useState<CsvUploadResponse | null>(null);

  useEffect(() => {
    loadAssets();
  }, []);

  const loadAssets = async () => {
    try {
      setLoading(true);
      const data = await assetsApi.getAll();
      setAssets(data);
      setError(null);
    } catch (err) {
      setError('Failed to load assets');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleCreate = () => {
    setEditingAsset(null);
    setFormData({
      assetCode: '',
      name: '',
      location: '',
      status: 'ACTIVE',
    });
    setShowModal(true);
  };

  const handleEdit = (asset: Asset) => {
    setEditingAsset(asset);
    setFormData({
      assetCode: asset.assetCode,
      name: asset.name,
      location: asset.location,
      status: asset.status,
    });
    setShowModal(true);
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Are you sure you want to delete this asset?')) {
      return;
    }
    try {
      await assetsApi.delete(id);
      loadAssets();
    } catch (err) {
      alert('Failed to delete asset');
      console.error(err);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      if (editingAsset) {
        await assetsApi.update(editingAsset.id, formData);
      } else {
        await assetsApi.create(formData);
      }
      setShowModal(false);
      loadAssets();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Failed to save asset');
      console.error(err);
    }
  };

  const handleCsvUpload = async () => {
    if (!csvFile) {
      alert('Please select a file');
      return;
    }
    try {
      const result = await assetsApi.uploadCsv(csvFile);
      setUploadResult(result);
      setCsvFile(null);
      loadAssets();
    } catch (err) {
      alert('Failed to upload CSV');
      console.error(err);
    }
  };

  if (loading) {
    return <div>Loading...</div>;
  }

  return (
    <div>
      <div className="page-header">
        <h2>Assets</h2>
      </div>

      {error && <div className="message message-error">{error}</div>}

      <div className="upload-section">
        <h3>Upload Assets from CSV</h3>
        <div className="upload-controls">
          <input
            type="file"
            accept=".csv"
            onChange={(e) => setCsvFile(e.target.files?.[0] || null)}
          />
          <button className="button button-primary" onClick={handleCsvUpload} disabled={!csvFile}>
            Upload CSV
          </button>
        </div>
        {uploadResult && (
          <div className="message message-success">
            <p>Records created: {uploadResult.recordsCreated}</p>
            <p>Records skipped: {uploadResult.recordsSkipped}</p>
            {uploadResult.errors.length > 0 && (
              <ul>
                {uploadResult.errors.map((err, idx) => (
                  <li key={idx}>{err}</li>
                ))}
              </ul>
            )}
          </div>
        )}
      </div>

      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '1rem' }}>
        <button className="button button-primary" onClick={handleCreate}>
          Add Asset
        </button>
      </div>

      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>Asset Code</th>
              <th>Name</th>
              <th>Location</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {assets.length === 0 ? (
              <tr>
                <td colSpan={5} className="empty-state">
                  No assets found
                </td>
              </tr>
            ) : (
              assets.map((asset) => (
                <tr key={asset.id}>
                  <td>{asset.assetCode}</td>
                  <td>{asset.name}</td>
                  <td>{asset.location}</td>
                  <td>
                    <span className={`status-badge status-${asset.status}`}>
                      {asset.status}
                    </span>
                  </td>
                  <td className="actions-cell">
                    <button
                      className="button button-secondary"
                      onClick={() => handleEdit(asset)}
                    >
                      Edit
                    </button>
                    <button
                      className="button button-danger"
                      onClick={() => handleDelete(asset.id)}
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
              <h3>{editingAsset ? 'Edit Asset' : 'Create Asset'}</h3>
              <button className="close-button" onClick={() => setShowModal(false)}>
                ×
              </button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Asset Code *</label>
                <input
                  type="text"
                  value={formData.assetCode}
                  onChange={(e) => setFormData({ ...formData, assetCode: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Name *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label>Location</label>
                <input
                  type="text"
                  value={formData.location}
                  onChange={(e) => setFormData({ ...formData, location: e.target.value })}
                />
              </div>
              <div className="form-group">
                <label>Status</label>
                <select
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                >
                  <option value="ACTIVE">ACTIVE</option>
                  <option value="INACTIVE">INACTIVE</option>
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
                  {editingAsset ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default Assets;
