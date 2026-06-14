import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';

function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/student/login');
  };

  return (
    <nav className="navbar">
      <div className="container">
        <div className="d-flex justify-content-between align-items-center">
          <Link to="/" className="navbar-brand">
            E-Complaint Box
          </Link>
          
          {user ? (
            <div className="d-flex align-items-center gap-2">
              <span>Welcome, {user.name}</span>
              <span className="badge badge-secondary">{user.role}</span>
              <button onClick={handleLogout} className="btn btn-secondary">
                Logout
              </button>
            </div>
          ) : (
            <ul className="navbar-nav">
              <li>
                <Link to="/student/login">Student Login</Link>
              </li>
              <li>
                <Link to="/hod/login">HOD Login</Link>
              </li>
              <li>
                <Link to="/principal/login">Principal Login</Link>
              </li>
            </ul>
          )}
        </div>
      </div>
    </nav>
  );
}

export default Navbar;







