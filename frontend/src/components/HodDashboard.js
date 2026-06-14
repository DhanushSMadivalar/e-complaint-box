import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import api from '../services/api';

function HodDashboard() {
  const { user } = useAuth();
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [showResolveModal, setShowResolveModal] = useState(false);
  const [selectedComplaintId, setSelectedComplaintId] = useState(null);
  const [resolutionDescription, setResolutionDescription] = useState('');

  useEffect(() => {
    fetchComplaints();
  }, []);

  const fetchComplaints = async () => {
    try {
      const response = await api.get('/hods/complaints');
      setComplaints(response.data.data);
    } catch (error) {
      setError('Failed to fetch complaints');
      console.error('Error fetching complaints:', error);
    }
  };

  const handleResolveClick = (complaintId) => {
    setSelectedComplaintId(complaintId);
    setResolutionDescription('');
    setShowResolveModal(true);
    setError('');
  };

  const handleResolveComplaint = async () => {
    if (!resolutionDescription.trim()) {
      setError('Please provide a resolution description');
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    try {
      await api.post(`/hods/complaints/${selectedComplaintId}/resolve`, {
        resolutionDescription: resolutionDescription
      });
      setSuccess('Complaint resolved successfully!');
      setShowResolveModal(false);
      setResolutionDescription('');
      setSelectedComplaintId(null);
      fetchComplaints();
    } catch (error) {
      setError(error.response?.data?.message || 'Failed to resolve complaint');
    }

    setLoading(false);
  };

  const handleCloseModal = () => {
    setShowResolveModal(false);
    setResolutionDescription('');
    setSelectedComplaintId(null);
    setError('');
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString();
  };

  const pendingComplaints = complaints.filter(c => c.status === 'PENDING');
  const resolvedComplaints = complaints.filter(c => c.status === 'RESOLVED');

  return (
    <div className="container">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1>HOD Dashboard - {user?.department}</h1>
        <Link to="/chatbot" className="btn btn-info">
          💬 Chat with Assistant
        </Link>
      </div>
      
      {error && <div className="alert alert-danger">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <div className="dashboard-stats">
        <div className="stat-card">
          <div className="stat-number">{complaints.length}</div>
          <div className="stat-label">Total Complaints</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">{pendingComplaints.length}</div>
          <div className="stat-label">Pending</div>
        </div>
        <div className="stat-card">
          <div className="stat-number">{resolvedComplaints.length}</div>
          <div className="stat-label">Resolved</div>
        </div>
      </div>

      <div className="row">
        <div className="col-md-6">
          <h3>Pending Complaints</h3>
          {pendingComplaints.length === 0 ? (
            <div className="card">
              <p className="text-center text-muted">No pending complaints</p>
            </div>
          ) : (
            pendingComplaints.map(complaint => (
              <div key={complaint.id} className="card complaint-card">
                <div className="complaint-header">
                  <h4 className="complaint-title">{complaint.title}</h4>
                  <div className="d-flex gap-2">
                    <span className="badge badge-pending">PENDING</span>
                    {complaint.isAnonymous && (
                      <span className="badge badge-anonymous">Anonymous</span>
                    )}
                  </div>
                </div>
                
                <div className="complaint-meta">
                  <strong>Submitted:</strong> {formatDate(complaint.createdAt)} | 
                  <strong> Likes:</strong> {complaint.likeCount}
                  {!complaint.isAnonymous && complaint.studentName && (
                    <span> | <strong>By:</strong> {complaint.studentName}</span>
                  )}
                </div>
                
                <div className="complaint-description">
                  {complaint.description}
                </div>
                
                {complaint.imageUrls && complaint.imageUrls.length > 0 && (
                  <div className="complaint-images mt-3">
                    <div className="d-flex flex-wrap gap-2">
                      {complaint.imageUrls.map((imageUrl, index) => (
                        <img
                          key={index}
                          src={`http://localhost:8080${imageUrl}`}
                          alt={`Proof ${index + 1}`}
                          className="img-thumbnail"
                          style={{ maxWidth: '200px', maxHeight: '200px', cursor: 'pointer' }}
                          onClick={() => window.open(`http://localhost:8080${imageUrl}`, '_blank')}
                        />
                      ))}
                    </div>
                  </div>
                )}
                
                <div className="complaint-actions">
                  <button 
                    className="btn btn-success"
                    onClick={() => handleResolveClick(complaint.id)}
                    disabled={loading}
                  >
                    Mark as Resolved
                  </button>
                </div>
              </div>
            ))
          )}
        </div>
        
        <div className="col-md-6">
          <h3>Resolved Complaints</h3>
          {resolvedComplaints.length === 0 ? (
            <div className="card">
              <p className="text-center text-muted">No resolved complaints</p>
            </div>
          ) : (
            resolvedComplaints.map(complaint => (
              <div key={complaint.id} className="card">
                <div className="complaint-header">
                  <h4 className="complaint-title">{complaint.title}</h4>
                  <div className="d-flex gap-2">
                    <span className="badge badge-resolved">RESOLVED</span>
                    {complaint.isAnonymous && (
                      <span className="badge badge-anonymous">Anonymous</span>
                    )}
                  </div>
                </div>
                
                <div className="complaint-meta">
                  <strong>Resolved:</strong> {formatDate(complaint.updatedAt)} | 
                  <strong> Likes:</strong> {complaint.likeCount}
                  {!complaint.isAnonymous && complaint.studentName && (
                    <span> | <strong>By:</strong> {complaint.studentName}</span>
                  )}
                </div>
                
                <div className="complaint-description">
                  {complaint.description}
                </div>
                
                {complaint.imageUrls && complaint.imageUrls.length > 0 && (
                  <div className="complaint-images mt-3">
                    <div className="d-flex flex-wrap gap-2">
                      {complaint.imageUrls.map((imageUrl, index) => (
                        <img
                          key={index}
                          src={`http://localhost:8080${imageUrl}`}
                          alt={`Proof ${index + 1}`}
                          className="img-thumbnail"
                          style={{ maxWidth: '200px', maxHeight: '200px', cursor: 'pointer' }}
                          onClick={() => window.open(`http://localhost:8080${imageUrl}`, '_blank')}
                        />
                      ))}
                    </div>
                  </div>
                )}
              </div>
            ))
          )}
        </div>
      </div>

      {/* Resolution Modal */}
      {showResolveModal && (
        <div className="modal" style={{ display: 'block', backgroundColor: 'rgba(0,0,0,0.5)' }}>
          <div className="modal-dialog">
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title">Resolve Complaint</h5>
                <button type="button" className="close" onClick={handleCloseModal}>
                  <span>&times;</span>
                </button>
              </div>
              <div className="modal-body">
                {error && <div className="alert alert-danger">{error}</div>}
                <div className="form-group">
                  <label htmlFor="resolutionDescription">
                    <strong>Resolution Description *</strong>
                  </label>
                  <p className="text-muted small">
                    Please describe how you solved this problem. This information will be visible to the principal.
                  </p>
                  <textarea
                    id="resolutionDescription"
                    className="form-control"
                    rows="6"
                    value={resolutionDescription}
                    onChange={(e) => setResolutionDescription(e.target.value)}
                    placeholder="Describe the steps taken to resolve this complaint..."
                    required
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button 
                  type="button" 
                  className="btn btn-secondary" 
                  onClick={handleCloseModal}
                  disabled={loading}
                >
                  Cancel
                </button>
                <button 
                  type="button" 
                  className="btn btn-success" 
                  onClick={handleResolveComplaint}
                  disabled={loading || !resolutionDescription.trim()}
                >
                  {loading ? 'Resolving...' : 'Confirm Resolution'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default HodDashboard;





