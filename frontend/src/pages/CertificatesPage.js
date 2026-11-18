import React, { useState, useEffect, useContext } from 'react';
import api from '../services/api';
import { AuthContext } from '../context/AuthContext';

const CertificatesPage = () => {
  const { user } = useContext(AuthContext);
  const [certificates, setCertificates] = useState([]);
  const [verifyCode, setVerifyCode] = useState('');
  const [verifyResult, setVerifyResult] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (user) {
      fetchUserCertificates();
    }
  }, [user]);

  const fetchUserCertificates = async () => {
    try {
      const res = await api.get(`/api/v1/certificates/user/${user.id}`);
      setCertificates(res.data);
    } catch (err) {
      console.error('Failed to load certificates:', err);
    }
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    if (!verifyCode) return;
    setLoading(true);
    setVerifyResult(null);
    try {
      const res = await api.get(`/api/v1/certificates/verify/${verifyCode}`);
      setVerifyResult(res.data);
    } catch (err) {
      setVerifyResult({ valid: false, verificationStatus: 'VERIFICATION_ERROR' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>Certificates & Cryptographic Verification</h2>
      </div>

      <div className="cert-verification-box">
        <h3>🔍 Public Certificate Verification</h3>
        <p>Enter any Space Coder certificate code to cryptographically verify its authenticity:</p>
        <form onSubmit={handleVerify} className="verify-form">
          <input
            type="text"
            value={verifyCode}
            onChange={(e) => setVerifyCode(e.target.value)}
            placeholder="e.g. SC-A1B2C3D4E5F6"
            required
          />
          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? 'Verifying...' : 'Verify Authenticity'}
          </button>
        </form>

        {verifyResult && (
          <div className={`verification-badge ${verifyResult.valid ? 'valid' : 'invalid'}`}>
            {verifyResult.valid ? (
              <div>
                <h4>✅ Valid Space Coder Credential</h4>
                <p><strong>Recipient:</strong> {verifyResult.recipientName}</p>
                <p><strong>Hackathon:</strong> {verifyResult.hackathonTitle}</p>
                <p><strong>Recognition:</strong> {verifyResult.certificateType}</p>
                {verifyResult.rankAchieved && <p><strong>Rank:</strong> #{verifyResult.rankAchieved}</p>}
                <p><strong>Issued On:</strong> {verifyResult.issueDate}</p>
              </div>
            ) : (
              <div>
                <h4>❌ Certificate Not Found or Revoked</h4>
                <p>The code <code>{verifyResult.certificateCode}</code> is not registered in the authentic ledger.</p>
              </div>
            )}
          </div>
        )}
      </div>

      {user && (
        <div className="my-certs-section">
          <h3>Your Earned Certificates</h3>
          {certificates.length === 0 ? (
            <p className="empty-state">Complete a hackathon to earn official PDF credentials.</p>
          ) : (
            <div className="hackathons-grid">
              {certificates.map((c) => (
                <div key={c.id} className="hackathon-card">
                  <h3>{c.hackathonTitle}</h3>
                  <span className="type-tag">{c.certificateType}</span>
                  <p><strong>Issued to:</strong> {c.recipientName}</p>
                  <p><strong>Code:</strong> <code>{c.certificateCode}</code></p>
                  <a
                    href={`http://localhost:8080${c.downloadUrl}`}
                    target="_blank"
                    rel="noreferrer"
                    className="btn-primary"
                    download
                  >
                    ⬇ Download Official PDF
                  </a>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default CertificatesPage;
