import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Lock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

const DEMOS = [
  { label: 'Student', email: 'student@cadence.lms', pass: 'Student123!', note: 'Courses, tests, certs' },
  { label: 'Instructor', email: 'instructor@cadence.lms', pass: 'Instructor123!', note: 'Author studio' },
  { label: 'Admin', email: 'admin@cadence.lms', pass: 'Admin123!', note: 'Users & platform' },
];

export default function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const redirectTo = location.state?.from || '/dashboard';

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const user = await login(email, password);
      showToast(`Welcome back, ${user.fullName.split(' ')[0]}!`, 'success');
      if (location.state?.from) {
        navigate(redirectTo, { replace: true });
      } else if (user.role === 'ADMIN') {
        navigate('/admin', { replace: true });
      } else if (user.role === 'INSTRUCTOR') {
        navigate('/instructor', { replace: true });
      } else {
        navigate('/dashboard', { replace: true });
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const applyDemo = (demo) => {
    setEmail(demo.email);
    setPassword(demo.pass);
    setError('');
  };

  return (
    <div className="auth-layout">
      <div className="auth-art-side">
        <div>
          <span className="tag tag-accent">
            <Lock size={12} /> Stateless JWT Security
          </span>
          <h2 style={{ fontSize: 34, marginTop: 16, lineHeight: 1.15 }}>
            Your learning studio, secured by Spring Security 6.
          </h2>
          <p className="text-secondary mt-2" style={{ maxWidth: 440 }}>
            Sign in to receive a signed HMAC-SHA256 Bearer token and unlock role-scoped dashboards,
            saved notes, timed exams, and instructor tools.
          </p>
        </div>

        <div className="auth-art-img">
          <img src="/images/course-security-jwt.jpg" alt="Security and JWT cryptography illustration" />
        </div>

        <p className="text-muted" style={{ fontSize: 12.5 }}>
          Passwords hashed with BCrypt · Role authorities verified server-side on every request.
        </p>
      </div>

      <div className="auth-form-side">
        <div className="auth-card">
          <h1>Sign in</h1>
          <p className="subtitle">Continue to your Cadence LMS workspace.</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="field">
              <label htmlFor="login-email">Email address</label>
              <input
                id="login-email"
                type="email"
                className="input"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="field">
              <label htmlFor="login-password">Password</label>
              <input
                id="login-password"
                type="password"
                className="input"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>

            <button
              type="submit"
              id="login-submit-btn"
              className="btn btn-primary btn-lg"
              style={{ width: '100%' }}
              disabled={submitting}
            >
              {submitting ? 'Authenticating…' : 'Sign in'}
            </button>
          </form>

          <div className="demo-box">
            <div className="demo-box-label">Quick fill demo account</div>
            <div className="demo-btn-grid">
              {DEMOS.map((demo) => (
                <button
                  key={demo.label}
                  type="button"
                  id={`demo-fill-${demo.label.toLowerCase()}`}
                  className="demo-chip"
                  onClick={() => applyDemo(demo)}
                >
                  <strong>{demo.label}</strong>
                  <span>{demo.note}</span>
                </button>
              ))}
            </div>
          </div>

          <p className="text-secondary mt-3" style={{ fontSize: 14, textAlign: 'center' }}>
            New to Cadence?{' '}
            <Link to="/register" style={{ color: 'var(--accent)', fontWeight: 600 }}>
              Create an account
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
