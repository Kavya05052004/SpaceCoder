import React from 'react';
import { Link } from 'react-router-dom';

const HomePage = () => {
  return (
    <div className="home-container">
      <header className="hero-section">
        <h1 className="hero-title">
          Code. Compete. <span className="highlight-text">Ascend.</span>
        </h1>
        <p className="hero-subtitle">
          Next-generation coding practice, team hackathons, AI-powered pedagogical mentoring,
          and verifiable cryptographic achievement certificates.
        </p>
        <div className="hero-cta">
          <Link to="/problems" className="btn-primary-large">Solve Problems</Link>
          <Link to="/hackathons" className="btn-outline-large">Join Hackathons</Link>
        </div>
      </header>

      <section className="features-grid">
        <div className="feature-card">
          <div className="feature-icon">⚡</div>
          <h3>Judge0 Code Execution</h3>
          <p>Execute Java, Python, C++, and JavaScript in a secure sandbox with instant test case evaluation.</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">🏆</div>
          <h3>Real-time Hackathons</h3>
          <p>Compete individually or as a team with automated scoring, dynamic rank calculations, and tie-breakers.</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">🤖</div>
          <h3>AI Coding Mentor</h3>
          <p>Receive progressive hints without spoilers, deep concept explanations, and error root-cause diagnostics.</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">📜</div>
          <h3>Verifiable Certificates</h3>
          <p>Download cryptographic PDF certificates and verify authenticity using unique certificate codes.</p>
        </div>
      </section>
    </div>
  );
};

export default HomePage;
