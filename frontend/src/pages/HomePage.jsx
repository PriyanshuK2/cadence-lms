import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Award, PlayCircle, Sparkles } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';
import CourseCard from '../components/CourseCard';

const CATEGORIES = ['All', 'Backend', 'Security', 'Frontend', 'Database', 'Architecture', 'Testing'];

export default function HomePage() {
  const { user } = useAuth();
  const [courses, setCourses] = useState([]);
  const [activeCategory, setActiveCategory] = useState('All');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    apiRequest('/courses')
      .then((data) => {
        if (mounted) setCourses(data);
      })
      .catch(() => {})
      .finally(() => {
        if (mounted) setLoading(false);
      });
    return () => {
      mounted = false;
    };
  }, [user]);

  const filtered =
    activeCategory === 'All'
      ? courses
      : courses.filter((c) => c.category.toLowerCase() === activeCategory.toLowerCase());

  const continueCourses = courses.filter((c) => c.enrolled && c.progressPercent < 100);

  return (
    <div>
      {/* Hero */}
      <section className="hero">
        <div className="container hero-grid">
          <div>
            <p className="hero-eyebrow">Structured Engineering Learning</p>
            <h1 className="hero-title">Master modern software systems with calm focus.</h1>
            <p className="hero-subtitle">
              Cadence pairs concise lessons, runnable code labs, timed assessments, and verifiable
              certificates — backed by Spring Boot 3, JWT Spring Security, and MySQL.
            </p>

            <div className="hero-cta-row">
              {user ? (
                <>
                  <Link to="/dashboard" className="btn btn-primary btn-lg" id="hero-dashboard-btn">
                    Resume learning <ArrowRight size={17} />
                  </Link>
                  <Link to="/tests" className="btn btn-secondary btn-lg" id="hero-tests-btn">
                    Open assessments
                  </Link>
                </>
              ) : (
                <>
                  <Link to="/courses" className="btn btn-primary btn-lg" id="hero-explore-btn">
                    Explore courses <ArrowRight size={17} />
                  </Link>
                  <Link to="/login" className="btn btn-secondary btn-lg" id="hero-signin-btn">
                    Sign in to try demos
                  </Link>
                </>
              )}
            </div>

            <div className="hero-meta-strip">
              <div className="hero-stat">
                <strong>{courses.length || 6}</strong>
                <span>Curated tracks</span>
              </div>
              <div className="hero-stat">
                <strong>JWT + RBAC</strong>
                <span>Spring Security 6</span>
              </div>
              <div className="hero-stat">
                <strong>MySQL 8</strong>
                <span>Persistent progress</span>
              </div>
            </div>
          </div>

          <div className="hero-visual-frame">
            <img
              src="/images/hero-learning-desk.jpg"
              alt="Sunlit wooden study desk prepared for focused software engineering study"
            />
            <div className="hero-caption-bar">
              <div>
                <strong>{user ? `Welcome back, ${user.fullName.split(' ')[0]}` : 'Guided Studio Workspace'}</strong>
                <span>
                  {continueCourses[0]
                    ? `Next up: ${continueCourses[0].title} (${continueCourses[0].progressPercent}%)`
                    : 'Lessons, notes, Q&A, timed tests & certificates'}
                </span>
              </div>
              <Link
                to={continueCourses[0] ? `/learn/${continueCourses[0].id}` : '/courses'}
                className="btn btn-primary btn-sm"
              >
                <PlayCircle size={15} /> {continueCourses[0] ? 'Continue' : 'Browse'}
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Signed-in Continue Learning strip */}
      {user && continueCourses.length > 0 && (
        <section className="section section-alt" style={{ padding: '38px 0' }}>
          <div className="container">
            <div className="section-head" style={{ marginBottom: 20 }}>
              <div>
                <h2>Continue where you left off</h2>
                <p>Pick right back up inside your active learning workspaces.</p>
              </div>
              <Link to="/dashboard" className="btn btn-secondary btn-sm">
                View My Learning
              </Link>
            </div>
            <div className="course-grid">
              {continueCourses.slice(0, 3).map((course) => (
                <CourseCard key={course.id} course={course} />
              ))}
            </div>
          </div>
        </section>
      )}

      {/* Featured Catalog */}
      <section className="section">
        <div className="container">
          <div className="section-head">
            <div>
              <h2>Featured Curriculum</h2>
              <p>Deep-dive courses designed around practical backend, security, database, and UI craft.</p>
            </div>
            <Link to="/courses" className="btn btn-ghost btn-sm">
              Full catalog <ArrowRight size={15} />
            </Link>
          </div>

          <div className="pill-group mb-3" role="tablist" aria-label="Filter courses by category">
            {CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                role="tab"
                aria-selected={activeCategory === cat}
                className={`filter-pill ${activeCategory === cat ? 'active' : ''}`}
                onClick={() => setActiveCategory(cat)}
              >
                {cat}
              </button>
            ))}
          </div>

          {loading ? (
            <div className="page-loader">Loading catalog…</div>
          ) : (
            <div className="course-grid">
              {filtered.map((course) => (
                <CourseCard key={course.id} course={course} />
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Learning Flow Pillars */}
      <section className="section section-alt">
        <div className="container">
          <div className="section-head">
            <div>
              <h2>How Cadence works</h2>
              <p>A deliberate loop from reading and experimentation to verified mastery.</p>
            </div>
          </div>
          <div className="pillars-grid">
            <div className="pillar-card">
              <div className="pillar-num">01 / LEARN</div>
              <h3>Distraction-free Learning Screen</h3>
              <p>
                Move through structured modules with article lessons, video walkthroughs, copyable code
                labs, lesson bookmarks, and persistent personal study notes saved directly to MySQL.
              </p>
            </div>
            <div className="pillar-card">
              <div className="pillar-num">02 / ASSESS</div>
              <h3>Timed Tests &amp; Instant Grading</h3>
              <p>
                Sit proctored-style countdown assessments graded strictly on the Spring Boot server.
                Zero answer leakage prior to submission, plus detailed explanations afterwards.
              </p>
            </div>
            <div className="pillar-card">
              <div className="pillar-num">03 / CERTIFY</div>
              <h3>Verifiable Credentials &amp; Roles</h3>
              <p>
                Earn unique certificate codes upon course completion, join course Q&amp;A discussions,
                author new courses in Instructor Studio, and manage roles in the Admin Console.
              </p>
            </div>
          </div>

          <div
            className="panel mt-4"
            style={{
              display: 'flex',
              flexWrap: 'wrap',
              alignItems: 'center',
              justifyContent: 'space-between',
              gap: 20,
              background: 'var(--surface)',
            }}
          >
            <div style={{ maxWidth: 620 }}>
              <div className="row-gap mb-2">
                <span className="tag tag-accent">
                  <Sparkles size={12} /> Demo Ready
                </span>
                <span className="tag">
                  <Award size={12} /> Certificate Sample: <span className="mono-code">CAD-MYSQL26</span>
                </span>
              </div>
              <h3 style={{ fontFamily: 'var(--font-display)', fontSize: 22 }}>
                Explore Student, Instructor, and Admin perspectives
              </h3>
              <p className="text-secondary mt-1" style={{ fontSize: 14 }}>
                Sign in with one-click demo accounts on the login screen to experience role-based JWT
                authorization across every screen.
              </p>
            </div>
            <div className="row-gap">
              <Link to="/certificates" className="btn btn-secondary">
                Verify a code
              </Link>
              <Link to="/login" className="btn btn-primary">
                Open sign in <ArrowRight size={15} />
              </Link>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
