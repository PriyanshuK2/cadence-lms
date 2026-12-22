import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function RegisterPage() {
  const { register } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('STUDENT');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const user = await register(fullName, email, password, role);
      showToast(`Welcome to Cadence, ${user.fullName.split(' ')[0]}!`, 'success');
      navigate(user.role === 'INSTRUCTOR' ? '/instructor' : '/dashboard');
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-layout">
      <div className="auth-art-side">
        <div>
          <span className="tag tag-accent">Open Enrollment</span>
          <h2 style={{ fontSize: 34, marginTop: 16, lineHeight: 1.15 }}>
            Build depth across backend, database, security, and UI.
          </h2>
          <p className="text-secondary mt-2" style={{ maxWidth: 440 }}>
            Join as a Learner to track progress and earn certificates, or as an Instructor to author
            courses and timed assessments.
          </p>
        </div>

        <div className="auth-art-img">
          <img src="/images/course-spring-boot.jpg" alt="Backend architecture illustration" />
        </div>

        <p className="text-muted" style={{ fontSize: 12.5 }}>
          Admin privileges are restricted server-side and cannot be self-assigned during signup.
        </p>
      </div>

      <div className="auth-form-side">
        <div className="auth-card">
          <h1>Create account</h1>
          <p className="subtitle">Start learning with a fresh Cadence profile.</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="field">
              <label htmlFor="reg-name">Full name</label>
              <input
                id="reg-name"
                type="text"
                className="input"
                placeholder="Jordan Patel"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
                minLength={2}
              />
            </div>

            <div className="field">
              <label htmlFor="reg-email">Email address</label>
              <input
                id="reg-email"
                type="email"
                className="input"
                placeholder="jordan@example.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="field">
              <label htmlFor="reg-password">Password</label>
              <input
                id="reg-password"
                type="password"
                className="input"
                placeholder="Minimum 6 characters"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                minLength={6}
              />
            </div>

            <div className="field">
              <label htmlFor="reg-role">Account type</label>
              <select
                id="reg-role"
                className="select"
                value={role}
                onChange={(e) => setRole(e.target.value)}
              >
                <option value="STUDENT">Student — Learn courses, take tests, earn certificates</option>
                <option value="INSTRUCTOR">Instructor — Create courses, modules, lessons &amp; quizzes</option>
              </select>
            </div>

            <button
              type="submit"
              id="reg-submit-btn"
              className="btn btn-primary btn-lg"
              style={{ width: '100%' }}
              disabled={submitting}
            >
              {submitting ? 'Creating account…' : 'Create account'}
            </button>
          </form>

          <p className="text-secondary mt-3" style={{ fontSize: 14, textAlign: 'center' }}>
            Already registered?{' '}
            <Link to="/login" style={{ color: 'var(--accent)', fontWeight: 600 }}>
              Sign in
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
