import { useEffect, useState } from 'react';
import { Award, Printer, Search, X } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CertificatesPage() {
  const { user } = useAuth();
  const [certs, setCerts] = useState([]);
  const [loading, setLoading] = useState(Boolean(user));
  const [selected, setSelected] = useState(null);

  const [verifyCode, setVerifyCode] = useState('');
  const [verified, setVerified] = useState(null);
  const [verifyError, setVerifyError] = useState('');

  useEffect(() => {
    if (!user) return;
    apiRequest('/certificates')
      .then(setCerts)
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [user]);

  const handleVerify = async (e) => {
    e.preventDefault();
    setVerifyError('');
    setVerified(null);
    if (!verifyCode.trim()) return;
    try {
      const res = await apiRequest(`/certificates/verify/${encodeURIComponent(verifyCode.trim())}`);
      setVerified(res);
    } catch (err) {
      setVerifyError(err.message);
    }
  };

  return (
    <div>
      <section className="page-header">
        <div className="container">
          <h1>Certificates &amp; Verification</h1>
          <p>View earned diplomas or verify any Cadence credential code publicly.</p>
        </div>
      </section>

      <section className="section">
        <div className="container stack-lg">
          {/* Public Verification */}
          <div className="panel">
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 21, marginBottom: 6 }}>
              Verify a Certificate Code
            </h2>
            <p className="text-muted mb-2" style={{ fontSize: 13.5 }}>
              Try the seeded sample code <span className="mono-code">CAD-MYSQL26</span>.
            </p>
            <form onSubmit={handleVerify} className="row-gap">
              <div className="search-box" style={{ maxWidth: 360 }}>
                <Search size={16} />
                <input
                  type="text"
                  id="verify-cert-input"
                  className="input"
                  placeholder="Enter code (e.g., CAD-MYSQL26)"
                  value={verifyCode}
                  onChange={(e) => setVerifyCode(e.target.value)}
                />
              </div>
              <button type="submit" id="verify-cert-btn" className="btn btn-primary">
                Verify
              </button>
            </form>

            {verifyError && <div className="alert alert-error mt-2">{verifyError}</div>}
            {verified && (
              <div className="alert alert-success mt-2" style={{ marginBottom: 0 }}>
                <strong>Authentic Credential:</strong> Awarded to <strong>{verified.learnerName}</strong> for{' '}
                <strong>{verified.courseTitle}</strong> ({verified.finalQuizScore}% exam score) on{' '}
                {new Date(verified.issuedAt).toLocaleDateString()}.
              </div>
            )}
          </div>

          {user && (
            <div>
              <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 25, marginBottom: 14 }}>
                Your Earned Certificates
              </h2>
              {loading ? (
                <div className="page-loader">Loading certificates…</div>
              ) : certs.length === 0 ? (
                <div className="empty-state">
                  <p>Complete 100% of a course and pass its test to unlock your first certificate.</p>
                </div>
              ) : (
                <div className="split-2">
                  {certs.map((cert) => (
                    <div key={cert.id} className="diploma-frame">
                      <div className="diploma-inner" style={{ padding: '28px 24px' }}>
                        <Award size={28} style={{ color: 'var(--accent)', margin: '0 auto' }} />
                        <p className="text-muted mt-1" style={{ fontSize: 12, textTransform: 'uppercase', letterSpacing: '0.08em' }}>
                          Certificate of Mastery
                        </p>
                        <h3 style={{ fontFamily: 'var(--font-display)', fontSize: 22, marginTop: 8 }}>
                          {cert.courseTitle}
                        </h3>
                        <p className="text-secondary mt-1" style={{ fontSize: 14 }}>
                          Awarded to <strong>{cert.learnerName}</strong> · Score: {cert.finalQuizScore}%
                        </p>
                        <div className="mt-2">
                          <span className="mono-code">{cert.certificateCode}</span>
                        </div>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm mt-3"
                          onClick={() => setSelected(cert)}
                        >
                          Open printable diploma
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      </section>

      {selected && (
        <div className="modal-backdrop" onClick={() => setSelected(null)}>
          <div className="modal-panel" style={{ maxWidth: 740 }} onClick={(e) => e.stopPropagation()}>
            <div className="row-between mb-3 no-print">
              <strong style={{ fontSize: 15 }}>Certificate Preview</strong>
              <div className="row-gap">
                <button type="button" className="btn btn-primary btn-sm" onClick={() => window.print()}>
                  <Printer size={14} /> Print / Save PDF
                </button>
                <button type="button" className="btn btn-ghost btn-sm" onClick={() => setSelected(null)}>
                  <X size={16} />
                </button>
              </div>
            </div>

            <div className="diploma-frame">
              <div className="diploma-inner">
                <Award size={38} style={{ color: 'var(--accent)', margin: '0 auto' }} />
                <p className="text-muted mt-2" style={{ fontSize: 12, textTransform: 'uppercase', letterSpacing: '0.14em' }}>
                  Cadence Learning Management System
                </p>
                <h2>Certificate of Completion</h2>
                <p className="text-secondary">This certifies that</p>
                <p style={{ fontFamily: 'var(--font-display)', fontSize: 28, color: 'var(--accent-ink)', margin: '10px 0' }}>
                  {selected.learnerName}
                </p>
                <p className="text-secondary">
                  has successfully completed all curriculum lessons and passed the final assessment for
                </p>
                <h3 style={{ fontFamily: 'var(--font-display)', fontSize: 24, margin: '12px 0' }}>
                  {selected.courseTitle}
                </h3>
                <p className="text-muted" style={{ fontSize: 13.5 }}>
                  Instructor: {selected.instructorName} · Final Score: {selected.finalQuizScore}% · Issued{' '}
                  {new Date(selected.issuedAt).toLocaleDateString()}
                </p>
                <div className="mt-3">
                  <span className="mono-code">Verification Code: {selected.certificateCode}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
