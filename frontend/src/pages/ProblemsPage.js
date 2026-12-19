import React, { useState, useEffect, useContext } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { AuthContext } from '../context/AuthContext';

const ProblemsPage = () => {
  const [problems, setProblems] = useState([]);
  const [difficulty, setDifficulty] = useState('');
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const { user } = useContext(AuthContext);

  // New Problem Form State
  const [newProblem, setNewProblem] = useState({
    title: '',
    difficulty: 'EASY',
    description: '',
    constraints: '',
    inputFormat: '',
    outputFormat: '',
    timeLimitMs: 1000,
    memoryLimitKb: 256000,
    sampleInput: '',
    sampleOutput: '',
    sampleExplanation: '',
    hiddenInput: '',
    hiddenOutput: ''
  });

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

  const handleFormChange = (e) => {
    setNewProblem({ ...newProblem, [e.target.name]: e.target.value });
  };

  const handleCreateProblem = async (e) => {
    e.preventDefault();
    try {
      const testCases = [];
      if (newProblem.sampleInput && newProblem.sampleOutput) {
        testCases.push({
          inputData: newProblem.sampleInput,
          expectedOutput: newProblem.sampleOutput,
          isSample: true,
          explanation: newProblem.sampleExplanation || 'Sample test case.'
        });
      }
      if (newProblem.hiddenInput && newProblem.hiddenOutput) {
        testCases.push({
          inputData: newProblem.hiddenInput,
          expectedOutput: newProblem.hiddenOutput,
          isSample: false,
          explanation: 'Hidden evaluation test case.'
        });
      }

      const payload = {
        title: newProblem.title,
        description: newProblem.description,
        difficulty: newProblem.difficulty,
        timeLimitMs: parseInt(newProblem.timeLimitMs),
        memoryLimitKb: parseInt(newProblem.memoryLimitKb),
        constraints: newProblem.constraints,
        inputFormat: newProblem.inputFormat,
        outputFormat: newProblem.outputFormat,
        createdBy: user?.id || 1,
        testCases: testCases
      };

      await api.post('/api/v1/problems', payload);
      alert('Problem created successfully!');
      setShowModal(false);
      fetchProblems();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to create problem.');
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h2>Coding Problem Catalog</h2>
          <p className="page-subtitle">Practice data structures, algorithms, and prepare for hackathons</p>
        </div>

        <div className="header-actions">
          <div className="filter-group">
            <button className={`filter-btn ${difficulty === '' ? 'active' : ''}`} onClick={() => setDifficulty('')}>All</button>
            <button className={`filter-btn ${difficulty === 'EASY' ? 'active' : ''}`} onClick={() => setDifficulty('EASY')}>Easy</button>
            <button className={`filter-btn ${difficulty === 'MEDIUM' ? 'active' : ''}`} onClick={() => setDifficulty('MEDIUM')}>Medium</button>
            <button className={`filter-btn ${difficulty === 'HARD' ? 'active' : ''}`} onClick={() => setDifficulty('HARD')}>Hard</button>
          </div>
          <button onClick={() => setShowModal(true)} className="btn-primary">
            ➕ Add New Question
          </button>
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

      {/* Add Problem Modal */}
      {showModal && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h3>Create New Coding Challenge</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>✕</button>
            </div>
            <form onSubmit={handleCreateProblem} className="modal-form">
              <div className="form-row">
                <div className="form-group">
                  <label>Problem Title *</label>
                  <input type="text" name="title" value={newProblem.title} onChange={handleFormChange} required placeholder="e.g. Valid Palindrome" />
                </div>
                <div className="form-group">
                  <label>Difficulty *</label>
                  <select name="difficulty" value={newProblem.difficulty} onChange={handleFormChange}>
                    <option value="EASY">Easy</option>
                    <option value="MEDIUM">Medium</option>
                    <option value="HARD">Hard</option>
                  </select>
                </div>
              </div>

              <div className="form-group">
                <label>Problem Statement / Description *</label>
                <textarea rows="4" name="description" value={newProblem.description} onChange={handleFormChange} required placeholder="Detailed description of the problem..." />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Input Format</label>
                  <input type="text" name="inputFormat" value={newProblem.inputFormat} onChange={handleFormChange} placeholder="e.g. A single line containing an integer N" />
                </div>
                <div className="form-group">
                  <label>Output Format</label>
                  <input type="text" name="outputFormat" value={newProblem.outputFormat} onChange={handleFormChange} placeholder="e.g. Print true or false" />
                </div>
              </div>

              <div className="form-group">
                <label>Constraints</label>
                <input type="text" name="constraints" value={newProblem.constraints} onChange={handleFormChange} placeholder="e.g. 1 <= s.length <= 2 * 10^5" />
              </div>

              <div className="testcase-section">
                <h4>Sample Test Case (Public to users)</h4>
                <div className="form-row">
                  <div className="form-group">
                    <label>Sample Input</label>
                    <textarea rows="2" name="sampleInput" value={newProblem.sampleInput} onChange={handleFormChange} placeholder="e.g. A man, a plan, a canal: Panama" />
                  </div>
                  <div className="form-group">
                    <label>Sample Output</label>
                    <textarea rows="2" name="sampleOutput" value={newProblem.sampleOutput} onChange={handleFormChange} placeholder="e.g. true" />
                  </div>
                </div>
                <div className="form-group">
                  <label>Sample Explanation</label>
                  <input type="text" name="sampleExplanation" value={newProblem.sampleExplanation} onChange={handleFormChange} placeholder="e.g. Reads same backward and forward." />
                </div>
              </div>

              <div className="testcase-section">
                <h4>Evaluation Test Case (Private / Hidden)</h4>
                <div className="form-row">
                  <div className="form-group">
                    <label>Hidden Input</label>
                    <textarea rows="2" name="hiddenInput" value={newProblem.hiddenInput} onChange={handleFormChange} placeholder="e.g. race a car" />
                  </div>
                  <div className="form-group">
                    <label>Expected Hidden Output</label>
                    <textarea rows="2" name="hiddenOutput" value={newProblem.hiddenOutput} onChange={handleFormChange} placeholder="e.g. false" />
                  </div>
                </div>
              </div>

              <div className="modal-actions">
                <button type="button" className="btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn-primary">Save & Publish Problem</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProblemsPage;
