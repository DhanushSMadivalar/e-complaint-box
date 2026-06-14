import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import api from '../services/api';

function PrincipalDashboard() {
  const { user } = useAuth();
  const [complaints, setComplaints] = useState([]);
  const [statistics, setStatistics] = useState(null);
  const [problemsAnalysis, setProblemsAnalysis] = useState(null);
  const [solutionsAnalysis, setSolutionsAnalysis] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [sortByDays, setSortByDays] = useState(false);

  useEffect(() => {
    fetchStatistics();
    fetchComplaints();
    fetchProblemsAnalysis();
    fetchSolutionsAnalysis();
  }, []);

  useEffect(() => {
    if (sortByDays) {
      fetchComplaintsSortedByDays();
    } else {
      fetchComplaints();
    }
  }, [sortByDays]);

  const fetchComplaints = async () => {
    try {
      const response = await api.get('/principals/complaints');
      setComplaints(response.data.data);
    } catch (error) {
      setError('Failed to fetch complaints');
      console.error('Error fetching complaints:', error);
    }
  };

  const fetchComplaintsSortedByDays = async () => {
    try {
      const response = await api.get('/principals/complaints/sorted-by-days');
      setComplaints(response.data.data);
    } catch (error) {
      setError('Failed to fetch sorted complaints');
      console.error('Error fetching sorted complaints:', error);
    }
  };

  const fetchStatistics = async () => {
    try {
      const response = await api.get('/principals/statistics');
      setStatistics(response.data.data);
    } catch (error) {
      console.error('Error fetching statistics:', error);
    }
  };

  const fetchProblemsAnalysis = async () => {
    try {
      const response = await api.get('/analytics/problems');
      setProblemsAnalysis(response.data.data);
    } catch (error) {
      console.error('Error fetching problems analysis:', error);
    }
  };

  const fetchSolutionsAnalysis = async () => {
    try {
      const response = await api.get('/analytics/solutions');
      setSolutionsAnalysis(response.data.data);
    } catch (error) {
      console.error('Error fetching solutions analysis:', error);
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString();
  };

  const pendingComplaints = complaints.filter(c => c.status === 'PENDING');
  const resolvedComplaints = complaints.filter(c => c.status === 'RESOLVED');

  return (
    <div className="container">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1>Principal Dashboard</h1>
        <Link to="/chatbot" className="btn btn-info">
          💬 Chat with Assistant
        </Link>
      </div>
      
      {error && <div className="alert alert-danger">{error}</div>}

      {/* Statistics Cards */}
      {statistics && (
        <div className="dashboard-stats">
          <div className="stat-card">
            <div className="stat-number">{statistics.totalComplaints}</div>
            <div className="stat-label">Total Complaints</div>
          </div>
          <div className="stat-card">
            <div className="stat-number">{statistics.pendingComplaints}</div>
            <div className="stat-label">Pending</div>
          </div>
          <div className="stat-card">
            <div className="stat-number">{statistics.resolvedComplaints}</div>
            <div className="stat-label">Resolved</div>
          </div>
        </div>
      )}

      {/* Problems Analysis Section */}
      {problemsAnalysis && (
        <div className="card mb-4">
          <h3 className="mb-3">📊 Problems Analysis</h3>
          
          <div className="row mb-3">
            <div className="col-md-3">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="text-muted">Total Complaints</h5>
                  <h3>{problemsAnalysis.totalComplaints}</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="text-muted">Pending</h5>
                  <h3>{problemsAnalysis.pendingComplaints}</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="text-muted">Resolved</h5>
                  <h3>{problemsAnalysis.resolvedComplaints}</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="text-muted">Avg Likes/Complaint</h5>
                  <h3>{problemsAnalysis.averageLikesPerComplaint}</h3>
                </div>
              </div>
            </div>
          </div>

          <div className="row mb-3">
            <div className="col-md-6">
              <h5>Complaints by Department</h5>
              <div className="table-responsive">
                <table className="table table-sm table-striped">
                  <thead>
                    <tr>
                      <th className="text-left" style={{ width: '70%' }}>Department</th>
                      <th className="text-right" style={{ width: '30%' }}>Count</th>
                    </tr>
                  </thead>
                  <tbody>
                    {problemsAnalysis.complaintsByDepartment && Object.entries(problemsAnalysis.complaintsByDepartment)
                      .sort((a, b) => b[1] - a[1])
                      .map(([department, count]) => (
                        <tr key={department}>
                          <td className="text-left" style={{ wordWrap: 'break-word' }}>{department}</td>
                          <td className="text-right"><strong>{count}</strong></td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
            </div>
            <div className="col-md-6">
              <h5>Complaint Distribution</h5>
              <div className="table-responsive">
                <table className="table table-sm table-striped">
                  <thead>
                    <tr>
                      <th className="text-left" style={{ width: '60%' }}>Type</th>
                      <th className="text-right" style={{ width: '40%' }}>Count</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td className="text-left">Anonymous</td>
                      <td className="text-right"><strong>{problemsAnalysis.anonymousComplaints}</strong></td>
                    </tr>
                    <tr>
                      <td className="text-left">Non-Anonymous</td>
                      <td className="text-right"><strong>{problemsAnalysis.nonAnonymousComplaints}</strong></td>
                    </tr>
                    {problemsAnalysis.complaintsByStatus && Object.entries(problemsAnalysis.complaintsByStatus).map(([status, count]) => (
                      <tr key={status}>
                        <td className="text-left">{status}</td>
                        <td className="text-right"><strong>{count}</strong></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>

          {problemsAnalysis.complaintsByMonth && Object.keys(problemsAnalysis.complaintsByMonth).length > 0 && (
            <div className="mb-3">
              <h5>Complaints by Month</h5>
              <div className="table-responsive">
                <table className="table table-sm table-striped">
                  <thead>
                    <tr>
                      <th className="text-left" style={{ width: '50%' }}>Month</th>
                      <th className="text-right" style={{ width: '50%' }}>Complaints</th>
                    </tr>
                  </thead>
                  <tbody>
                    {Object.entries(problemsAnalysis.complaintsByMonth)
                      .sort((a, b) => a[0].localeCompare(b[0]))
                      .map(([month, count]) => (
                        <tr key={month}>
                          <td className="text-left">{month}</td>
                          <td className="text-right"><strong>{count}</strong></td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Solutions Analysis Section */}
      {solutionsAnalysis && (
        <div className="card mb-4">
          <h3 className="mb-3">✅ Solutions Analysis</h3>
          
          <div className="row mb-3">
            <div className="col-md-3">
              <div className="card bg-success text-white">
                <div className="card-body text-center">
                  <h5>Total Resolved</h5>
                  <h3>{solutionsAnalysis.totalResolved}</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-info text-white">
                <div className="card-body text-center">
                  <h5>Avg Resolution Time</h5>
                  <h3>{solutionsAnalysis.averageResolutionTime} days</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-success text-white">
                <div className="card-body text-center">
                  <h5>Fastest Resolution</h5>
                  <h3>{solutionsAnalysis.fastestResolutionTime} days</h3>
                </div>
              </div>
            </div>
            <div className="col-md-3">
              <div className="card bg-warning text-white">
                <div className="card-body text-center">
                  <h5>Resolution Rate</h5>
                  <h3>{solutionsAnalysis.resolutionRate}%</h3>
                </div>
              </div>
            </div>
          </div>

          <div className="mb-3">
            <h5>Department Performance</h5>
            <div className="table-responsive">
              <table className="table table-striped table-bordered">
                <thead>
                  <tr>
                    <th className="text-left" style={{ width: '35%' }}>Department</th>
                    <th className="text-center" style={{ width: '10%' }}>Total</th>
                    <th className="text-center" style={{ width: '10%' }}>Resolved</th>
                    <th className="text-center" style={{ width: '10%' }}>Pending</th>
                    <th className="text-center" style={{ width: '18%' }}>Avg Resolution Time (days)</th>
                    <th className="text-center" style={{ width: '17%' }}>Resolution Rate (%)</th>
                  </tr>
                </thead>
                <tbody>
                  {solutionsAnalysis.departmentPerformance && solutionsAnalysis.departmentPerformance.map((dept) => (
                    <tr key={dept.department}>
                      <td className="text-left" style={{ wordWrap: 'break-word' }}><strong>{dept.department}</strong></td>
                      <td className="text-center">{dept.totalComplaints}</td>
                      <td className="text-center text-success"><strong>{dept.resolved}</strong></td>
                      <td className="text-center text-warning"><strong>{dept.pending}</strong></td>
                      <td className="text-center">{dept.averageResolutionTime > 0 ? dept.averageResolutionTime : 'N/A'}</td>
                      <td className="text-center">
                        <span className={`badge ${dept.resolutionRate >= 80 ? 'badge-success' : dept.resolutionRate >= 50 ? 'badge-warning' : 'badge-danger'}`}>
                          {dept.resolutionRate}%
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="row">
            <div className="col-md-6">
              <h5>Average Resolution Time by Department</h5>
              <div className="table-responsive">
                <table className="table table-sm table-striped">
                  <thead>
                    <tr>
                      <th className="text-left" style={{ width: '70%' }}>Department</th>
                      <th className="text-right" style={{ width: '30%' }}>Avg Days</th>
                    </tr>
                  </thead>
                  <tbody>
                    {solutionsAnalysis.averageResolutionTimeByDepartment && Object.entries(solutionsAnalysis.averageResolutionTimeByDepartment)
                      .filter(([_, time]) => time > 0)
                      .sort((a, b) => a[1] - b[1])
                      .map(([department, time]) => (
                        <tr key={department}>
                          <td className="text-left" style={{ wordWrap: 'break-word' }}>{department}</td>
                          <td className="text-right"><strong>{time} days</strong></td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
            </div>
            <div className="col-md-6">
              <h5>Resolution Summary</h5>
              <div className="table-responsive">
                <table className="table table-sm table-striped">
                  <thead>
                    <tr>
                      <th className="text-left" style={{ width: '50%' }}>Department</th>
                      <th className="text-center" style={{ width: '25%' }}>Resolved</th>
                      <th className="text-center" style={{ width: '25%' }}>Pending</th>
                    </tr>
                  </thead>
                  <tbody>
                    {solutionsAnalysis.resolvedByDepartment && Object.entries(solutionsAnalysis.resolvedByDepartment).map(([department, resolved]) => (
                      <tr key={department}>
                        <td className="text-left" style={{ wordWrap: 'break-word' }}>{department}</td>
                        <td className="text-center text-success"><strong>{resolved}</strong></td>
                        <td className="text-center text-warning"><strong>{solutionsAnalysis.pendingByDepartment[department] || 0}</strong></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Department-wise Complaint Types */}
      {statistics && statistics.complaintsByDepartment && (
        <div className="card mb-4">
          <h3>Complaints by Department</h3>
          <div className="table-responsive">
            <table className="table table-striped">
              <thead>
                <tr>
                  <th className="text-left" style={{ width: '70%' }}>Department</th>
                  <th className="text-right" style={{ width: '30%' }}>Number of Complaints</th>
                </tr>
              </thead>
              <tbody>
                {Object.entries(statistics.complaintsByDepartment)
                  .sort((a, b) => b[1] - a[1])
                  .map(([department, count]) => (
                    <tr key={department}>
                      <td className="text-left" style={{ wordWrap: 'break-word' }}>{department}</td>
                      <td className="text-right"><strong>{count}</strong></td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Sort Toggle */}
      <div className="mb-3">
        <div className="form-check">
          <input
            type="checkbox"
            className="form-check-input"
            id="sortByDays"
            checked={sortByDays}
            onChange={(e) => setSortByDays(e.target.checked)}
          />
          <label className="form-check-label" htmlFor="sortByDays">
            Sort by days to solve (fastest first)
          </label>
        </div>
      </div>

      {/* Complaints List */}
      <div className="row">
        <div className="col-md-6">
          <h3>Pending Complaints ({pendingComplaints.length})</h3>
          {pendingComplaints.length === 0 ? (
            <div className="card">
              <p className="text-center text-muted">No pending complaints</p>
            </div>
          ) : (
            pendingComplaints.map(complaint => (
              <div key={complaint.id} className="card complaint-card mb-3">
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
                  <strong>Department:</strong> {complaint.department} | 
                  <strong> Submitted:</strong> {formatDate(complaint.createdAt)} | 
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
        
        <div className="col-md-6">
          <h3>Resolved Complaints ({resolvedComplaints.length})</h3>
          {resolvedComplaints.length === 0 ? (
            <div className="card">
              <p className="text-center text-muted">No resolved complaints</p>
            </div>
          ) : (
            resolvedComplaints.map(complaint => (
              <div key={complaint.id} className="card complaint-card mb-3">
                <div className="complaint-header">
                  <h4 className="complaint-title">{complaint.title}</h4>
                  <div className="d-flex gap-2">
                    <span className="badge badge-resolved">RESOLVED</span>
                    {complaint.isAnonymous && (
                      <span className="badge badge-anonymous">Anonymous</span>
                    )}
                    {complaint.daysToSolve !== null && (
                      <span className="badge badge-info">
                        Solved in {complaint.daysToSolve} day{complaint.daysToSolve !== 1 ? 's' : ''}
                      </span>
                    )}
                  </div>
                </div>
                
                <div className="complaint-meta">
                  <strong>Department:</strong> {complaint.department} | 
                  <strong> Resolved:</strong> {formatDate(complaint.updatedAt)} | 
                  <strong> Likes:</strong> {complaint.likeCount}
                  {!complaint.isAnonymous && complaint.studentName && (
                    <span> | <strong>By:</strong> {complaint.studentName}</span>
                  )}
                </div>
                
                <div className="complaint-description">
                  {complaint.description}
                </div>
                
                {complaint.resolutionDescription && (
                  <div className="mt-3 p-3 bg-light" style={{ borderLeft: '4px solid #28a745', borderRadius: '4px' }}>
                    <h6 className="text-success"><strong>📝 Resolution Description:</strong></h6>
                    <p className="mb-0" style={{ whiteSpace: 'pre-wrap' }}>{complaint.resolutionDescription}</p>
                  </div>
                )}
                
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
    </div>
  );
}

export default PrincipalDashboard;

