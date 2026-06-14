import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import Navbar from './components/Navbar';
import StudentLogin from './components/StudentLogin';
import StudentRegister from './components/StudentRegister';
import HodLogin from './components/HodLogin';
import HodRegister from './components/HodRegister';
import PrincipalLogin from './components/PrincipalLogin';
import PrincipalRegister from './components/PrincipalRegister';
import StudentDashboard from './components/StudentDashboard';
import HodDashboard from './components/HodDashboard';
import PrincipalDashboard from './components/PrincipalDashboard';
import Chatbot from './components/Chatbot';
import './App.css';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="App">
          <Navbar />
          <Routes>
            <Route path="/" element={<Navigate to="/student/login" />} />
            <Route path="/student/login" element={<StudentLogin />} />
            <Route path="/student/register" element={<StudentRegister />} />
            <Route path="/hod/login" element={<HodLogin />} />
            <Route path="/hod/register" element={<HodRegister />} />
            <Route path="/principal/login" element={<PrincipalLogin />} />
            <Route path="/principal/register" element={<PrincipalRegister />} />
            <Route path="/student/dashboard" element={<ProtectedRoute role="STUDENT"><StudentDashboard /></ProtectedRoute>} />
            <Route path="/hod/dashboard" element={<ProtectedRoute role="HOD"><HodDashboard /></ProtectedRoute>} />
            <Route path="/principal/dashboard" element={<ProtectedRoute role="PRINCIPAL"><PrincipalDashboard /></ProtectedRoute>} />
            {/* Chatbot available to any authenticated user (student, HOD, principal) */}
            <Route path="/chatbot" element={<ProtectedRoute><Chatbot /></ProtectedRoute>} />
          </Routes>
        </div>
      </Router>
    </AuthProvider>
  );
}

function ProtectedRoute({ children, role }) {
  const { user, loading } = useAuth();
  
  if (loading) {
    return <div className="text-center">Loading...</div>;
  }
  
  if (!user) {
    return <Navigate to="/student/login" />;
  }
  
  if (role && user.role !== role) {
    return <Navigate to="/student/login" />;
  }
  
  return children;
}

export default App;







