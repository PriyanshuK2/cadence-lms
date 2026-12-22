import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award, Bookmark, BookOpen, CheckCircle2, ClipboardCheck, ArrowRight } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';
import CourseCard from '../components/CourseCard';

export default function DashboardPage() {
  const { user } = useAuth();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiRequest('/learning/dashboard')
      .then(setData)
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page-loader">Loading your learning hub…</div>;
  if (!data) return <div className="container section"><div className="empty-state">Could not load dashboard.</div></div>;

  return (
    <div>
      <section className="page-header">
        <div className="container row-between" style={{ flexWrap: 'wrap' }}>
          <div>
            <h1>Welcome back, {user.fullName.split(' ')[0]}</h1>
            <p>Track your active courses, saved lessons, test scores, and earned credentials.</p>
          </div>
          <div className="row-gap">
            <Link to="/tests" className="btn btn-secondary">
              <ClipboardCheck size={16} /> Tests Hub
            </Link>
            <Link to="/courses" className="btn btn-primary">
              Browse Catalog <ArrowRight size={15} />
            </Link>
          </div>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label">
                <span>Active Courses</span>
                <BookOpen size={15} />
              </div>
              <div className="kpi-value">{data.enrolledCoursesCount}</div>
              <div className="kpi-sub">{data.completedCoursesCount} completed</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">
                <span>Lessons Completed</span>
                <CheckCircle2 size={15} />
              </div>
              <div className="kpi-value">{data.completedLessonsCount}</div>
              <div className="kpi-sub">Saved to MySQL progress</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">
                <span>Tests Passed</span>
                <ClipboardCheck size={15} />
              </div>
              <div className="kpi-value">{data.quizzesPassedCount}</div>
              <div className="kpi-sub">Average score: {data.averageQuizScore}%</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">
                <span>Certificates</span>
                <Award size={15} />
              </div>
              <div className="kpi-value">{data.certificatesCount}</div>
              <div className="kpi-sub">{data.bookmarksCount} bookmarked lessons</div>
            </div>
          </div>

          <div className="split-dash">
            <div className="stack-lg">
              <div>
                <div className="row-between mb-2">
                  <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 25 }}>My Enrolled Courses</h2>
                  <Link to="/courses" className="text-secondary" style={{ fontSize: 13.5, fontWeight: 600 }}>
                    + Enroll more
                  </Link>
                </div>

                {data.enrolledCourses.length === 0 ? (
                  <div className="empty-state">
                    <p>You have not enrolled in any courses yet.</p>
                    <Link to="/courses" className="btn btn-primary btn-sm mt-2">
                      Explore catalog
                    </Link>
                  </div>
                ) : (
                  <div className="split-2">
                    {data.enrolledCourses.map((course) => (
                      <div key={course.id} style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                        <CourseCard course={course} />
                        <Link
                          to={`/learn/${course.id}`}
                          className="btn btn-secondary btn-sm"
                          style={{ width: '100%' }}
                        >
                          {course.progressPercent >= 100 ? 'Review lessons' : 'Open learning screen'}
                        </Link>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="panel">
                <div className="panel-header">
                  <h2>Recent Test Attempts</h2>
                  <Link to="/tests" className="btn btn-ghost btn-sm">All tests</Link>
                </div>
                {data.recentAttempts.length === 0 ? (
                  <p className="text-muted" style={{ fontSize: 14 }}>No test attempts yet. Take a quiz to track mastery.</p>
                ) : (
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Assessment</th>
                          <th>Course</th>
                          <th>Score</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {data.recentAttempts.map((a) => (
                          <tr key={a.attemptId}>
                            <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{a.quizTitle}</td>
                            <td>{a.courseTitle}</td>
                            <td>{a.scorePercent}% ({a.scorePoints}/{a.totalPoints})</td>
                            <td>
                              <span className={`tag ${a.passed ? 'tag-success' : 'tag-danger'}`}>
                                {a.passed ? 'Passed' : 'Retry'}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>

            <aside className="stack-md">
              <div className="panel">
                <div className="panel-header">
                  <h3 className="row-gap"><Bookmark size={18} /> Saved Lessons</h3>
                </div>
                {data.bookmarks.length === 0 ? (
                  <p className="text-muted" style={{ fontSize: 13.5 }}>Bookmark any lesson inside the learning screen for quick return.</p>
                ) : (
                  <div className="stack-sm">
                    {data.bookmarks.map((b) => (
                      <Link
                        key={b.id}
                        to={`/learn/${b.courseId}?lessonId=${b.lessonId}`}
                        style={{
                          padding: 12,
                          borderRadius: 'var(--radius-sm)',
                          background: 'var(--bg)',
                          border: '1px solid var(--border)',
                        }}
                      >
                        <strong style={{ display: 'block', fontSize: 13.5 }}>{b.lessonTitle}</strong>
                        <span className="text-muted" style={{ fontSize: 12 }}>
                          {b.courseTitle} · {b.durationMinutes} min
                        </span>
                      </Link>
                    ))}
                  </div>
                )}
              </div>

              <div className="panel">
                <div className="panel-header">
                  <h3 className="row-gap"><Award size={18} /> Certificates</h3>
                  <Link to="/certificates" style={{ fontSize: 13, color: 'var(--accent)', fontWeight: 600 }}>
                    View all
                  </Link>
                </div>
                {data.certificates.length === 0 ? (
                  <p className="text-muted" style={{ fontSize: 13.5 }}>
                    Complete 100% of a course and pass its test to unlock a verifiable certificate.
                  </p>
                ) : (
                  <div className="stack-sm">
                    {data.certificates.map((cert) => (
                      <Link
                        key={cert.id}
                        to="/certificates"
                        style={{
                          padding: 12,
                          borderRadius: 'var(--radius-sm)',
                          background: 'var(--accent-soft)',
                          border: '1px solid rgba(20,90,79,0.2)',
                        }}
                      >
                        <strong style={{ display: 'block', fontSize: 13.5, color: 'var(--accent-ink)' }}>
                          {cert.courseTitle}
                        </strong>
                        <span className="mono-code" style={{ display: 'inline-block', marginTop: 6 }}>
                          {cert.certificateCode}
                        </span>
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            </aside>
          </div>
        </div>
      </section>
    </div>
  );
}
