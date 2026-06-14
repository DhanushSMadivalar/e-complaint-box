import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { DEPARTMENTS } from '../constants/departments';

function StudentDashboard() {
  const [complaints, setComplaints] = useState([]);
  const [myComplaints, setMyComplaints] = useState([]);
  const [showSubmitForm, setShowSubmitForm] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    department: '',
    isAnonymous: false
  });
  const [selectedImages, setSelectedImages] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchComplaints();
    fetchMyComplaints();
  }, []);

  const fetchComplaints = async () => {
    try {
      const response = await api.get('/students/complaints');
      setComplaints(response.data.data);
    } catch (error) {
      console.error('Error fetching complaints:', error);
    }
  };

  const fetchMyComplaints = async () => {
    try {
      const response = await api.get('/students/my-complaints');
      setMyComplaints(response.data.data);
    } catch (error) {
      console.error('Error fetching my complaints:', error);
    }
  };

  const handleSubmitComplaint = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess('');

    try {
      const formDataToSend = new FormData();
      formDataToSend.append('title', formData.title);
      formDataToSend.append('description', formData.description);
      formDataToSend.append('department', formData.department);
      formDataToSend.append('isAnonymous', formData.isAnonymous);
      
      // Append images if any
      selectedImages.forEach((image) => {
        formDataToSend.append('images', image);
      });

      await api.post('/students/complaints', formDataToSend, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      
      setSuccess('Complaint submitted successfully!');
      setFormData({
        title: '',
        description: '',
        department: '',
        isAnonymous: false
      });
      setSelectedImages([]);
      setShowSubmitForm(false);
      fetchComplaints();
      fetchMyComplaints();
    } catch (error) {
      setError(error.response?.data?.message || 'Failed to submit complaint');
    }

    setLoading(false);
  };

  const handleLike = async (complaintId) => {
    try {
      await api.post(`/students/complaints/${complaintId}/like`);
      fetchComplaints();
    } catch (error) {
      console.error('Error liking complaint:', error);
    }
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData({
      ...formData,
      [name]: type === 'checkbox' ? checked : value
    });
  };

  const handleImageChange = (e) => {
    const files = Array.from(e.target.files);
    // Limit to 5 images
    const imagesToAdd = files.slice(0, 5 - selectedImages.length);
    setSelectedImages([...selectedImages, ...imagesToAdd]);
  };

  const removeImage = (index) => {
    setSelectedImages(selectedImages.filter((_, i) => i !== index));
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString();
  };

  return (
    <div className="container">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1>Student Dashboard</h1>
        <div className="d-flex gap-2">
          <Link to="/chatbot" className="btn btn-info">
            💬 Chat with Assistant
          </Link>
          <button 
            className="btn btn-primary"
            onClick={() => setShowSubmitForm(!showSubmitForm)}
          >
            {showSubmitForm ? 'Cancel' : 'Submit New Complaint'}
          </button>
        </div>
      </div>

      {showSubmitForm && (
        <div className="card">
          <h3>Submit New Complaint</h3>
          {error && <div className="alert alert-danger">{error}</div>}
          {success && <div className="alert alert-success">{success}</div>}
          
          <form onSubmit={handleSubmitComplaint}>
            <div className="form-group">
              <label htmlFor="title">Title</label>
              <input
                type="text"
                id="title"
                name="title"
                className="form-control"
                value={formData.title}
                onChange={handleChange}
                required
              />
            </div>
            
            <div className="form-group">
              <label htmlFor="description">Description</label>
              <textarea
                id="description"
                name="description"
                className="form-control"
                rows="4"
                value={formData.description}
                onChange={handleChange}
                required
              />
            </div>
            
            <div className="form-group">
              <label htmlFor="department">Department</label>
              <select
                id="department"
                name="department"
                className="form-control"
                value={formData.department}
                onChange={handleChange}
                required
              >
                <option value="">Select Department</option>
                {DEPARTMENTS.map((dept) => (
                  <option key={dept} value={dept}>
                    {dept}
                  </option>
                ))}
              </select>
            </div>
            
            <div className="form-group">
              <label>
                <input
                  type="checkbox"
                  name="isAnonymous"
                  checked={formData.isAnonymous}
                  onChange={handleChange}
                />
                Submit anonymously
              </label>
            </div>
            
            <div className="form-group">
              <label htmlFor="images">Upload Proof Images (Max 5)</label>
              <input
                type="file"
                id="images"
                name="images"
                className="form-control"
                accept="image/*"
                multiple
                onChange={handleImageChange}
                disabled={selectedImages.length >= 5}
              />
              {selectedImages.length > 0 && (
                <div className="mt-2">
                  <div className="d-flex flex-wrap gap-2">
                    {selectedImages.map((image, index) => (
                      <div key={index} className="position-relative" style={{ width: '100px', height: '100px' }}>
                        <img
                          src={URL.createObjectURL(image)}
                          alt={`Preview ${index + 1}`}
                          className="img-thumbnail"
                          style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                        />
                        <button
                          type="button"
                          className="btn btn-sm btn-danger position-absolute top-0 end-0"
                          style={{ transform: 'translate(50%, -50%)' }}
                          onClick={() => removeImage(index)}
                        >
                          ×
                        </button>
                      </div>
                    ))}
                  </div>
                  <small className="text-muted">
                    {selectedImages.length} / 5 images selected
                  </small>
                </div>
              )}
            </div>
            
            <button 
              type="submit" 
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? 'Submitting...' : 'Submit Complaint'}
            </button>
          </form>
        </div>
      )}

      <div className="row">
        <div className="col-md-8">
          <h3>All Complaints</h3>
          {complaints.map(complaint => (
            <div key={complaint.id} className="card complaint-card">
              <div className="complaint-header">
                <h4 className="complaint-title">{complaint.title}</h4>
                <div className="d-flex gap-2">
                  <span className={`badge ${complaint.status === 'PENDING' ? 'badge-pending' : 'badge-resolved'}`}>
                    {complaint.status}
                  </span>
                  {complaint.isAnonymous && (
                    <span className="badge badge-anonymous">Anonymous</span>
                  )}
                </div>
              </div>
              
              <div className="complaint-meta">
                <strong>Department:</strong> {complaint.department} | 
                <strong> Submitted:</strong> {formatDate(complaint.createdAt)}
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
                  className="like-button"
                  onClick={() => handleLike(complaint.id)}
                >
                  ❤️ <span className="like-count">{complaint.likeCount}</span>
                </button>
              </div>
            </div>
          ))}
        </div>
        
        <div className="col-md-4">
          <h3>My Complaints</h3>
          {myComplaints.map(complaint => (
            <div key={complaint.id} className="card">
              <h5>{complaint.title}</h5>
              <p className="text-muted">{complaint.department}</p>
              <span className={`badge ${complaint.status === 'PENDING' ? 'badge-pending' : 'badge-resolved'}`}>
                {complaint.status}
              </span>
              <p className="mt-2">{complaint.description.substring(0, 100)}...</p>
              {complaint.imageUrls && complaint.imageUrls.length > 0 && (
                <div className="mt-2">
                  <small className="text-muted">📷 {complaint.imageUrls.length} image(s)</small>
                  <div className="d-flex flex-wrap gap-1 mt-1">
                    {complaint.imageUrls.slice(0, 3).map((imageUrl, index) => (
                      <img
                        key={index}
                        src={`http://localhost:8080${imageUrl}`}
                        alt={`Proof ${index + 1}`}
                        className="img-thumbnail"
                        style={{ width: '60px', height: '60px', objectFit: 'cover' }}
                        onClick={() => window.open(`http://localhost:8080${imageUrl}`, '_blank')}
                      />
                    ))}
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default StudentDashboard;





