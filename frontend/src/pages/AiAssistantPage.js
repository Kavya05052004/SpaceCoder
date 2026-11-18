import React, { useState } from 'react';
import api from '../services/api';

const AiAssistantPage = () => {
  const [activeTab, setActiveTab] = useState('hint');
  const [problemDesc, setProblemDesc] = useState('');
  const [userCode, setUserCode] = useState('');
  const [hintLevel, setHintLevel] = useState(1);
  const [errorMessage, setErrorMessage] = useState('');
  const [topic, setTopic] = useState('');
  const [response, setResponse] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleGetHint = async () => {
    setLoading(true);
    setResponse(null);
    try {
      const res = await api.post('/api/v1/ai/hint', {
        problemDescription: problemDesc,
        userCode,
        hintLevel: parseInt(hintLevel)
      });
      setResponse(res.data);
    } catch (err) {
      alert('AI service request failed.');
    } finally {
      setLoading(false);
    }
  };

  const handleExplain = async () => {
    setLoading(true);
    setResponse(null);
    try {
      const res = await api.post('/api/v1/ai/explain', {
        topicOrCode: topic,
        language: 'Java'
      });
      setResponse(res.data);
    } catch (err) {
      alert('AI service request failed.');
    } finally {
      setLoading(false);
    }
  };

  const handleAnalyzeError = async () => {
    setLoading(true);
    setResponse(null);
    try {
      const res = await api.post('/api/v1/ai/analyze-error', {
        errorMessage,
        sourceCode: userCode,
        language: 'Java'
      });
      setResponse(res.data);
    } catch (err) {
      alert('AI service request failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>AI Coding Assistant & Pedagogical Mentor</h2>
        <div className="filter-group">
          <button className={`filter-btn ${activeTab === 'hint' ? 'active' : ''}`} onClick={() => { setActiveTab('hint'); setResponse(null); }}>Problem Hints</button>
          <button className={`filter-btn ${activeTab === 'explain' ? 'active' : ''}`} onClick={() => { setActiveTab('explain'); setResponse(null); }}>Concept Explanations</button>
          <button className={`filter-btn ${activeTab === 'error' ? 'active' : ''}`} onClick={() => { setActiveTab('error'); setResponse(null); }}>Error Diagnostics</button>
        </div>
      </div>

      <div className="ai-workspace">
        <div className="ai-input-card">
          {activeTab === 'hint' && (
            <div>
              <div className="form-group">
                <label>Problem Description</label>
                <textarea
                  rows="3"
                  value={problemDesc}
                  onChange={(e) => setProblemDesc(e.target.value)}
                  placeholder="Paste the problem statement here..."
                />
              </div>
              <div className="form-group">
                <label>Your Current Code (Optional)</label>
                <textarea
                  rows="4"
                  value={userCode}
                  onChange={(e) => setUserCode(e.target.value)}
                  placeholder="Paste your attempt here..."
                />
              </div>
              <div className="form-group">
                <label>Pedagogical Hint Level</label>
                <select value={hintLevel} onChange={(e) => setHintLevel(e.target.value)}>
                  <option value="1">Level 1: Gentle Conceptual Nudge</option>
                  <option value="2">Level 2: Algorithmic Approach</option>
                  <option value="3">Level 3: Step-by-Step Pseudo-code</option>
                </select>
              </div>
              <button onClick={handleGetHint} disabled={loading || !problemDesc} className="btn-primary full-width">
                {loading ? 'Consulting Mentor...' : 'Generate Guided Hint'}
              </button>
            </div>
          )}

          {activeTab === 'explain' && (
            <div>
              <div className="form-group">
                <label>Code Snippet or Concept to Explain</label>
                <textarea
                  rows="6"
                  value={topic}
                  onChange={(e) => setTopic(e.target.value)}
                  placeholder="e.g. How does HashMap collision resolution work in Java 8+?"
                />
              </div>
              <button onClick={handleExplain} disabled={loading || !topic} className="btn-primary full-width">
                {loading ? 'Explaining...' : 'Explain Pedagogically'}
              </button>
            </div>
          )}

          {activeTab === 'error' && (
            <div>
              <div className="form-group">
                <label>Error Message or Stack Trace</label>
                <textarea
                  rows="3"
                  value={errorMessage}
                  onChange={(e) => setErrorMessage(e.target.value)}
                  placeholder="e.g. java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5"
                />
              </div>
              <div className="form-group">
                <label>Source Code Associated with Error</label>
                <textarea
                  rows="5"
                  value={userCode}
                  onChange={(e) => setUserCode(e.target.value)}
                  placeholder="Paste your code here..."
                />
              </div>
              <button onClick={handleAnalyzeError} disabled={loading || !errorMessage} className="btn-primary full-width">
                {loading ? 'Analyzing Root Cause...' : 'Diagnose Error'}
              </button>
            </div>
          )}
        </div>

        {response && (
          <div className="ai-response-card">
            <h3>🤖 Mentor Insights</h3>
            <div className="ai-markdown-output">
              <pre>{response.response}</pre>
            </div>
            {response.suggestions && response.suggestions.length > 0 && (
              <div className="ai-suggestions">
                <h4>Recommended Next Steps:</h4>
                <ul>
                  {response.suggestions.map((s, idx) => (
                    <li key={idx}>✓ {s}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default AiAssistantPage;
