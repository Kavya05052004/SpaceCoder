import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/Navbar';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import ProblemsPage from './pages/ProblemsPage';
import EditorPage from './pages/EditorPage';
import HackathonsPage from './pages/HackathonsPage';
import LeaderboardPage from './pages/LeaderboardPage';
import AiAssistantPage from './pages/AiAssistantPage';
import CertificatesPage from './pages/CertificatesPage';
import './App.css';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="app-layout">
          <Navbar />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route path="/problems" element={<ProblemsPage />} />
              <Route path="/editor/:id" element={<EditorPage />} />
              <Route path="/hackathons" element={<HackathonsPage />} />
              <Route path="/leaderboard/:hackathonId" element={<LeaderboardPage />} />
              <Route path="/ai" element={<AiAssistantPage />} />
              <Route path="/certificates" element={<CertificatesPage />} />
            </Routes>
          </main>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
