import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, ClipboardCheck, Clock, ArrowRight } from 'lucide-react';
import { apiRequest } from '../api/client';

export default function TestsHubPage() {
  const [quizzes, setQuizzes] = useState([]);
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([apiRequest('/quizzes'), apiRequest('/quizzes/attempts')])
      .then(([q, a]) => {
        setQuizzes(q);
        setAttempts(a);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page-loader">Loading assessments…</div>;

  return (
    <div>
      <section className="page-header">
        <div className="container">
          <h1>Tests &amp; Assessments</h1>
          <p>Validate your engineering mastery with timed, server-graded quizzes and full answer explanations.</p>
        </div>
      </section>

      <section className="section">
        <div className="container stack-lg">
          <div className="course-grid">
            {quizzes.map((q) => (
              <div key={q.id} className="panel" style={{ display: 'flex', flexDirection: 'column' }}>
                <div className="row-between mb-2">
                  <span className="tag tag-accent">{q.courseCategory}</span>
                  {q.passed ? (
                    <span className="tag tag-success">
                      <CheckCircle2 size={12} /> Passed ({q.bestScorePercent}%)
                    </span>
                  ) : q.attemptCount > 0 ? (
                    <span className="tag tag-amber">Best: {q.bestScorePercent}%</span>
                  ) : (
                    <span className="tag">Not started</span>
                  )}
                </div>

                <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 20, lineHeight: 1.25 }}>
                  {q.title}
                </h2>
                <p className="text-muted mt-1" style={{ fontSize: 13 }}>{q.courseTitle}</p>
                <p className="text-secondary mt-2" style={{ fontSize: 13.5, flex: 1 }}>
                  {q.description}
                </p>

                <div className="row-gap mt-3 text-muted" style={{ fontSize: 12.5 }}>
                  <span className="row-gap" style={{ gap: 4 }}>
                    <ClipboardCheck size={14} /> {q.questionCount} questions
                  </span>
                  <span className="row-gap" style={{ gap: 4 }}>
                    <Clock size={14} /> {q.timeLimitMinutes} min
                  </span>
                  <span>Pass: {q.passingScorePercent}%</span>
                </div>

                <Link
                  to={`/quizzes/${q.id}`}
                  id={`start-quiz-btn-${q.id}`}
                  className={`btn mt-3 ${q.passed ? 'btn-secondary' : 'btn-primary'}`}
                >
                  {q.attemptCount > 0 ? 'Retake Test' : 'Start Test'} <ArrowRight size={15} />
                </Link>
              </div>
            ))}
          </div>

          <div className="panel">
            <div className="panel-header">
              <h2>Your Attempt History</h2>
              <span className="tag">{attempts.length} total</span>
            </div>
            {attempts.length === 0 ? (
              <p className="text-muted">You have not submitted any tests yet.</p>
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Test</th>
                      <th>Course</th>
                      <th>Score</th>
                      <th>Duration</th>
                      <th>Status</th>
                      <th>Submitted</th>
                    </tr>
                  </thead>
                  <tbody>
                    {attempts.map((a) => (
                      <tr key={a.attemptId}>
                        <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{a.quizTitle}</td>
                        <td>{a.courseTitle}</td>
                        <td>{a.scorePercent}% ({a.scorePoints}/{a.totalPoints})</td>
                        <td>{Math.floor(a.durationSeconds / 60)}m {a.durationSeconds % 60}s</td>
                        <td>
                          <span className={`tag ${a.passed ? 'tag-success' : 'tag-danger'}`}>
                            {a.passed ? 'Passed' : 'Did not pass'}
                          </span>
                        </td>
                        <td>{new Date(a.submittedAt).toLocaleString()}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      </section>
    </div>
  );
}
