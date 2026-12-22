import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  Award,
  BookOpen,
  CheckCircle2,
  ClipboardCheck,
  Clock,
  FileText,
  FlaskConical,
  MessageSquare,
  PlayCircle,
  Star,
  Users,
} from 'lucide-react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function CourseDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [course, setCourse] = useState(null);
  const [discussions, setDiscussions] = useState([]);
  const [postTitle, setPostTitle] = useState('');
  const [postBody, setPostBody] = useState('');
  const [enrolling, setEnrolling] = useState(false);
  const [posting, setPosting] = useState(false);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    try {
      const [c, d] = await Promise.all([
        apiRequest(`/courses/${id}`),
        apiRequest(`/courses/${id}/discussions`),
      ]);
      setCourse(c);
      setDiscussions(d);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [id, user]);

  const handleEnrollOrStart = async () => {
    if (!user) {
      navigate('/login', { state: { from: `/courses/${id}` } });
      return;
    }
    setEnrolling(true);
    try {
      if (!course.enrolled) {
        await apiRequest(`/courses/${id}/enroll`, { method: 'POST' });
        showToast('Enrolled! Opening your learning workspace.', 'success');
      }
      const query = course.resumeLessonId ? `?lessonId=${course.resumeLessonId}` : '';
      navigate(`/learn/${id}${query}`);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setEnrolling(false);
    }
  };

  const handlePostDiscussion = async (e) => {
    e.preventDefault();
    if (!user) {
      navigate('/login', { state: { from: `/courses/${id}` } });
      return;
    }
    setPosting(true);
    try {
      const created = await apiRequest(`/courses/${id}/discussions`, {
        method: 'POST',
        body: JSON.stringify({ title: postTitle, body: postBody }),
      });
      setDiscussions((prev) => [created, ...prev]);
      setPostTitle('');
      setPostBody('');
      showToast('Discussion posted.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setPosting(false);
    }
  };

  const lessonIcon = (type) => {
    if (type === 'VIDEO') return <PlayCircle size={16} style={{ color: 'var(--accent)' }} />;
    if (type === 'LAB') return <FlaskConical size={16} style={{ color: 'var(--warm)' }} />;
    return <FileText size={16} style={{ color: 'var(--ink-muted)' }} />;
  };

  if (loading) return <div className="page-loader">Loading course details…</div>;
  if (!course) return <div className="container section"><div className="empty-state">Course not found.</div></div>;

  return (
    <div>
      <section className="detail-hero">
        <div className="container detail-grid">
          <div>
            <div className="row-gap mb-2">
              <span className="tag tag-accent">{course.category}</span>
              <span className="tag">{course.level}</span>
              {course.enrolled && (
                <span className="tag tag-success">Enrolled · {course.progressPercent}%</span>
              )}
            </div>
            <h1 style={{ fontSize: 'clamp(30px, 4vw, 42px)', lineHeight: 1.14 }}>{course.title}</h1>
            <p className="text-secondary mt-2" style={{ fontSize: 16.5, maxWidth: 640 }}>
              {course.summary}
            </p>
            <div className="row-gap mt-3 text-muted" style={{ fontSize: 13.5 }}>
              <span className="row-gap" style={{ gap: 5 }}><Star size={15} /> {course.rating.toFixed(1)} rating</span>
              <span className="row-gap" style={{ gap: 5 }}><Clock size={15} /> {course.estimatedHours} hours</span>
              <span className="row-gap" style={{ gap: 5 }}><BookOpen size={15} /> {course.totalLessons} lessons</span>
              <span className="row-gap" style={{ gap: 5 }}><Users size={15} /> {course.enrollmentCount} learners</span>
            </div>
            <p className="text-secondary mt-3" style={{ fontSize: 14 }}>
              Taught by <strong>{course.instructorName}</strong> — {course.instructorHeadline}
            </p>
          </div>

          <div className="panel" style={{ padding: 20 }}>
            <div className="detail-cover">
              <img src={course.thumbnailUrl} alt={course.title} />
            </div>

            {course.enrolled && (
              <div className="mb-2">
                <div className="progress-label-row">
                  <span>{course.completedLessons} of {course.totalLessons} lessons completed</span>
                  <span>{course.progressPercent}%</span>
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${course.progressPercent}%` }} />
                </div>
              </div>
            )}

            <button
              type="button"
              id="course-primary-cta"
              className="btn btn-primary btn-lg"
              style={{ width: '100%' }}
              disabled={enrolling}
              onClick={handleEnrollOrStart}
            >
              {enrolling
                ? 'Preparing workspace…'
                : course.enrolled
                  ? course.progressPercent > 0
                    ? 'Resume Learning'
                    : 'Start Learning'
                  : 'Enroll & Start Learning'}
            </button>

            {course.quizzes.length > 0 && (
              <Link
                to={user ? `/quizzes/${course.quizzes[0].id}` : '/login'}
                className="btn btn-secondary mt-2"
                style={{ width: '100%' }}
              >
                <ClipboardCheck size={16} /> Take Course Test
              </Link>
            )}

            {course.certificateCode && (
              <Link to="/certificates" className="alert alert-success mt-2" style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 0 }}>
                <Award size={16} /> Certificate earned: <span className="mono-code">{course.certificateCode}</span>
              </Link>
            )}
          </div>
        </div>
      </section>

      <section className="container detail-body-grid">
        <div className="stack-lg">
          <div className="panel">
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 23, marginBottom: 10 }}>Overview</h2>
            <p className="text-secondary" style={{ lineHeight: 1.75 }}>{course.description}</p>
            {course.learningOutcomes.length > 0 && (
              <div className="mt-3">
                <h3 style={{ fontSize: 15, fontWeight: 600 }}>What you will learn</h3>
                <div className="outcome-list">
                  {course.learningOutcomes.map((item, i) => (
                    <div key={i} className="outcome-item">
                      <CheckCircle2 size={16} />
                      <span>{item}</span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          <div>
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 25, marginBottom: 14 }}>Curriculum</h2>
            {course.modules.map((mod) => (
              <div key={mod.id} className="module-block">
                <div className="module-block-head">
                  <div>
                    <h3>{mod.title}</h3>
                    {mod.description && <p className="text-muted" style={{ fontSize: 13 }}>{mod.description}</p>}
                  </div>
                  <span className="tag">{mod.lessons.length} lessons</span>
                </div>
                {mod.lessons.map((lesson) => (
                  <Link
                    key={lesson.id}
                    to={user ? `/learn/${course.id}?lessonId=${lesson.id}` : '/login'}
                    className="lesson-row"
                  >
                    <div className="lesson-row-left">
                      {lesson.completed ? (
                        <CheckCircle2 size={16} style={{ color: 'var(--success)' }} />
                      ) : (
                        lessonIcon(lesson.contentType)
                      )}
                      <span>{lesson.title}</span>
                    </div>
                    <div className="row-gap text-muted" style={{ fontSize: 12.5 }}>
                      <span className="tag">{lesson.contentType}</span>
                      <span>{lesson.durationMinutes} min</span>
                    </div>
                  </Link>
                ))}
              </div>
            ))}
          </div>

          {/* Course Q&A Discussions */}
          <div className="panel" id="discussions">
            <div className="panel-header">
              <h2 className="row-gap">
                <MessageSquare size={20} /> Course Q&amp;A Discussions
              </h2>
              <span className="tag">{discussions.length} posts</span>
            </div>

            <form onSubmit={handlePostDiscussion} className="mb-3 stack-sm">
              <input
                type="text"
                className="input"
                placeholder="Ask a question or share a takeaway…"
                value={postTitle}
                onChange={(e) => setPostTitle(e.target.value)}
                required
                minLength={3}
              />
              <textarea
                className="textarea"
                rows={3}
                placeholder="Add details, error context, or code thoughts…"
                value={postBody}
                onChange={(e) => setPostBody(e.target.value)}
                required
                minLength={5}
              />
              <div>
                <button type="submit" className="btn btn-primary btn-sm" disabled={posting}>
                  {posting ? 'Posting…' : user ? 'Post question' : 'Sign in to post'}
                </button>
              </div>
            </form>

            {discussions.length === 0 ? (
              <p className="text-muted">No discussions yet. Start the first conversation above.</p>
            ) : (
              <div className="stack-sm">
                {discussions.map((post) => (
                  <div
                    key={post.id}
                    style={{
                      padding: 16,
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg)',
                      border: '1px solid var(--border)',
                    }}
                  >
                    <div className="row-between">
                      <strong style={{ fontSize: 14.5 }}>{post.title}</strong>
                      <span className={`tag ${post.authorRole === 'INSTRUCTOR' ? 'tag-accent' : ''}`}>
                        {post.authorRole}
                      </span>
                    </div>
                    <p className="text-secondary mt-1" style={{ fontSize: 14 }}>{post.body}</p>
                    <p className="text-muted mt-1" style={{ fontSize: 12 }}>
                      {post.authorName} · {new Date(post.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <aside className="stack-md">
          <div className="panel">
            <h3 style={{ fontFamily: 'var(--font-display)', fontSize: 20, marginBottom: 12 }}>Assessments</h3>
            {course.quizzes.length === 0 ? (
              <p className="text-muted" style={{ fontSize: 13.5 }}>No assessment attached yet.</p>
            ) : (
              <div className="stack-sm">
                {course.quizzes.map((q) => (
                  <div
                    key={q.id}
                    style={{
                      padding: 14,
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--border)',
                      background: 'var(--bg)',
                    }}
                  >
                    <strong style={{ display: 'block', fontSize: 14 }}>{q.title}</strong>
                    <span className="text-muted" style={{ fontSize: 12.5 }}>
                      {q.questionCount} questions · {q.timeLimitMinutes} min · Pass {q.passingScorePercent}%
                    </span>
                    <div className="row-between mt-2">
                      {q.bestScorePercent != null ? (
                        <span className={`tag ${q.passed ? 'tag-success' : 'tag-danger'}`}>
                          Best: {q.bestScorePercent}%
                        </span>
                      ) : (
                        <span className="tag">Not attempted</span>
                      )}
                      <Link to={user ? `/quizzes/${q.id}` : '/login'} className="btn btn-secondary btn-sm">
                        {q.attemptCount > 0 ? 'Retake' : 'Start Test'}
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="panel">
            <h3 style={{ fontFamily: 'var(--font-display)', fontSize: 20, marginBottom: 8 }}>Instructor</h3>
            <strong style={{ fontSize: 15 }}>{course.instructorName}</strong>
            <p className="text-muted" style={{ fontSize: 13 }}>{course.instructorHeadline}</p>
            <p className="text-secondary mt-2" style={{ fontSize: 13.5, lineHeight: 1.6 }}>
              {course.instructorBio}
            </p>
          </div>
        </aside>
      </section>
    </div>
  );
}
