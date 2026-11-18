import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../services/api';

const LeaderboardPage = () => {
  const { hackathonId } = useParams();
  const [leaderboard, setLeaderboard] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchLeaderboard();
  }, [hackathonId]);

  const fetchLeaderboard = async () => {
    try {
      const res = await api.get(`/api/v1/leaderboards/${hackathonId}`);
      setLeaderboard(res.data);
    } catch (err) {
      console.error('Failed to load leaderboard:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <Link to="/hackathons" className="back-link">← Back to Hackathons</Link>
          <h2>{leaderboard?.title || 'Hackathon Standings'}</h2>
        </div>
        {leaderboard?.finalized && <span className="finalized-tag">🔒 Results Finalized</span>}
      </div>

      {loading ? (
        <div className="loading-spinner">Calculating live rankings...</div>
      ) : !leaderboard || leaderboard.rankings.length === 0 ? (
        <div className="empty-state">No competition submissions recorded yet.</div>
      ) : (
        <div className="problems-table-container">
          <table className="problems-table">
            <thead>
              <tr>
                <th>Rank</th>
                <th>Participant</th>
                <th>Type</th>
                <th>Score</th>
                <th>Problems Solved</th>
                <th>Total Time</th>
              </tr>
            </thead>
            <tbody>
              {leaderboard.rankings.map((entry) => (
                <tr key={entry.participantId} className={entry.rank === 1 ? 'rank-gold' : ''}>
                  <td>
                    {entry.rank === 1 ? '🥇 1' : entry.rank === 2 ? '🥈 2' : entry.rank === 3 ? '🥉 3' : `#${entry.rank}`}
                  </td>
                  <td><strong>{entry.participantName}</strong></td>
                  <td>{entry.isTeam ? 'Team' : 'Individual'}</td>
                  <td><span className="score-badge">{entry.totalScore} pts</span></td>
                  <td>{entry.problemsSolved}</td>
                  <td>{entry.totalTimeSpentSeconds}s</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default LeaderboardPage;
