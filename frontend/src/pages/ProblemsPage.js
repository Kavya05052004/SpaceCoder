import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

const ProblemsPage = () => {
  const [problems, setProblems] = useState([]);
  const [difficulty, setDifficulty] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchProblems();
  }, [difficulty]);

  const fetchProblems = async () => {
    setLoading(true);
    try {
      const url = difficulty ? `/api/v1/problems?difficulty=${difficulty}` : '/api/v1/problems';
      const res = await api.get(url);
      setProblems(res.data);
    } catch (err) {
      console.error('Error fetching problems:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>Coding Problem Catalog</h2>
        <div className="filter-group">
          <button className={`filter-btn ${difficulty === '' ? 'active' : ''}`} onClick={() => setDifficulty('')}>All</button>
          <button className={`filter-btn ${difficulty === 'EASY' ? 'active' : ''}`} onClick={() => setDifficulty('EASY')}>Easy</button>
          <button className={`filter-btn ${difficulty === 'MEDIUM' ? 'active' : ''}`} onClick={() => setDifficulty('MEDIUM')}>Medium</button>
          <button className={`filter-btn ${difficulty === 'HARD' ? 'active' : ''}`} onClick={() => setDifficulty('HARD')}>Hard</button>
        </div>
      </div>

      {loading ? (
        <div className="loading-spinner">Loading challenges...</div>
      ) : (
        <div className="problems-table-container">
          <table className="problems-table">
            <thead>
              <tr>
                <th>Status</th>
                <th>Title</th>
                <th>Difficulty</th>
                <th>Time Limit</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {problems.map((p) => (
                <tr key={p.id}>
                  <td>⚪</td>
                  <td>
                    <Link to={`/editor/${p.id}`} className="problem-link">
                      {p.title}
                    </Link>
                  </td>
                  <td>
                    <span className={`badge-difficulty ${p.difficulty.toLowerCase()}`}>
                      {p.difficulty}
                    </span>
                  </td>
                  <td>{p.timeLimitMs}ms</td>
                  <td>
                    <Link to={`/editor/${p.id}`} className="btn-table">Solve</Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default ProblemsPage;
