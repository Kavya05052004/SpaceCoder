import React, { useContext } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';

const Navbar = () => {
  const { user, logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="nav-container">
        <Link to="/" className="brand-logo">
          🚀 <span>Space Coder</span>
        </Link>
        <div className="nav-links">
          <Link to="/problems">Problems</Link>
          <Link to="/hackathons">Hackathons</Link>
          <Link to="/ai">AI Mentor</Link>
          <Link to="/certificates">Certificates</Link>
          {user ? (
            <div className="user-section">
              <span className="user-badge">👤 {user.username}</span>
              <button onClick={handleLogout} className="btn-secondary">Logout</button>
            </div>
          ) : (
            <div className="auth-buttons">
              <Link to="/login" className="btn-secondary">Login</Link>
              <Link to="/register" className="btn-primary">Get Started</Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
