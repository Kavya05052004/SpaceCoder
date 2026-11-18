import React, { useState, useEffect, useContext } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { AuthContext } from '../context/AuthContext';

const HackathonsPage = () => {
  const [hackathons, setHackathons] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useContext(AuthContext);

  useEffect(() => {
    fetchHackathons();
  }, []);

  const fetchHackathons = async () => {
    try {
      const res = await api.get('/api/v1/hackathons');
      setHackathons(res.data);
    } catch (err) {
      console.error('Failed to fetch hackathons:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (hackathonId) => {
    if (!user) {
      alert('Please log in to register.');
      return;
    }
    try {
      const res = await api.post(`/api/v1/hackathons/${hackathonId}/register`, {
        userId: user.id
      });
      alert(res.data.message || 'Successfully registered!');
    } catch (err) {
      alert(err.response?.data?.message || 'Registration failed.');
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>Active & Upcoming Hackathons</h2>
      </div>

      {loading ? (
        <div className="loading-spinner">Loading hackathons...</div>
      ) : (
        <div className="hackathons-grid">
          {hackathons.map((h) => (
            <div key={h.id} className="hackathon-card">
              <div className="card-header">
                <span className={`status-tag ${h.status.toLowerCase()}`}>{h.status}</span>
                <span className="type-tag">{h.teamBased ? '👥 Team Competition' : '👤 Individual'}</span>
              </div>
              <h3>{h.title}</h3>
              <p className="card-desc">{h.description}</p>
              <div className="meta-info">
                <div>📅 <strong>Starts:</strong> {new Date(h.startTime).toLocaleDateString()}</div>
                <div>⏳ <strong>Deadline:</strong> {new Date(h.registrationDeadline).toLocaleDateString()}</div>
              </div>
              <div className="card-actions">
                <button onClick={() => handleRegister(h.id)} className="btn-primary">Register</button>
                <Link to={`/leaderboard/${h.id}`} className="btn-secondary">View Leaderboard</Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default HackathonsPage;
