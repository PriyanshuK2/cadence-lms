import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRight,
  Award,
  Bookmark,
  Check,
  CheckCircle2,
  ClipboardCheck,
  Copy,
  FileText,
  FlaskConical,
  MessageSquare,
  Play,
  PlayCircle,
  Save,
} from 'lucide-react';
import { apiRequest } from '../api/client';
import { useToast } from '../context/ToastContext';

export default function LearningPage() {
  const { courseId } = useParams();
  const [searchParams, setSearchParams] = useSearchParams();
  const navigate = useNavigate();
  const { showToast } = useToast();

  const requestedLessonId = searchParams.get('lessonId');
  const [workspace, setWorkspace] = useState(null);
  const [loading, setLoading] = useState(true);
  const [noteText, setNoteText] = useState('');
  const [savingNote, setSavingNote] = useState(false);
  const [activeTab, setActiveTab] = useState('notes');
  const [videoPlaying, setVideoPlaying] = useState(false);
  const [copiedCode, setCopiedCode] = useState(false);
  const [discussions, setDiscussions] = useState([]);
  const [postTitle, setPostTitle] = useState('');
  const [postBody, setPostBody] = useState('');

  const loadWorkspace = async (lessonIdParam) => {
    setLoading(true);
    try {
      const qs = lessonIdParam ? `?lessonId=${lessonIdParam}` : '';
      const [ws, disc] = await Promise.all([
        apiRequest(`/learning/courses/${courseId}${qs}`),
        apiRequest(`/courses/${courseId}/discussions`),
      ]);
      setWorkspace(ws);
      setNoteText(ws.currentLesson.note || '');
      setDiscussions(disc);
      setVideoPlaying(false);
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadWorkspace(requestedLessonId);
  }, [courseId, requestedLessonId]);

  const flatLessons = useMemo(() => {
    if (!workspace) return [];
    return workspace.modules.flatMap((m) => m.lessons);
  }, [workspace]);

  const currentIndex = flatLessons.findIndex((l) => l.id === workspace?.currentLessonId);
  const prevLesson = currentIndex > 0 ? flatLessons[currentIndex - 1] : null;
  const nextLesson = currentIndex >= 0 && currentIndex < flatLessons.length - 1 ? flatLessons[currentIndex + 1] : null;

  const selectLesson = (lessonId) => {
    setSearchParams({ lessonId: String(lessonId) });
  };

  const handleToggleComplete = async () => {
    const lesson = workspace.currentLesson;
    const nextDone = !lesson.completed;
    try {
      const res = await apiRequest(`/learning/lessons/${lesson.id}/progress`, {
        method: 'PUT',
        body: JSON.stringify({ completed: nextDone }),
      });
      setWorkspace((prev) => ({
        ...prev,
        progressPercent: res.courseProgressPercent,
        completedLessons: nextDone ? prev.completedLessons + 1 : Math.max(0, prev.completedLessons - 1),
        currentLesson: { ...prev.currentLesson, completed: nextDone },
        modules: prev.modules.map((m) => ({
          ...m,
          lessons: m.lessons.map((l) => (l.id === lesson.id ? { ...l, completed: nextDone } : l)),
        })),
      }));
      showToast(nextDone ? 'Lesson marked complete!' : 'Lesson marked incomplete.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  const handleBookmark = async () => {
    const lessonId = workspace.currentLesson.id;
    try {
      const res = await apiRequest(`/learning/lessons/${lessonId}/bookmark`, { method: 'POST' });
      setWorkspace((prev) => ({
        ...prev,
        currentLesson: { ...prev.currentLesson, bookmarked: res.bookmarked },
      }));
      showToast(res.bookmarked ? 'Saved to bookmarks.' : 'Removed from bookmarks.', 'default');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  const handleSaveNote = async () => {
    setSavingNote(true);
    try {
      await apiRequest(`/learning/lessons/${workspace.currentLesson.id}/note`, {
        method: 'PUT',
        body: JSON.stringify({ content: noteText }),
      });
      showToast('Study note saved.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSavingNote(false);
    }
  };

  const handleCopyCode = () => {
    if (!workspace?.currentLesson?.codeSnippet) return;
    navigator.clipboard?.writeText(workspace.currentLesson.codeSnippet);
    setCopiedCode(true);
    setTimeout(() => setCopiedCode(false), 1800);
  };

  const handlePostDiscussion = async (e) => {
    e.preventDefault();
    try {
      const created = await apiRequest(`/courses/${courseId}/discussions`, {
        method: 'POST',
        body: JSON.stringify({ title: postTitle, body: postBody }),
      });
      setDiscussions((prev) => [created, ...prev]);
      setPostTitle('');
      setPostBody('');
      showToast('Question posted to course discussions.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  const handleClaimCert = async () => {
    try {
      const cert = await apiRequest(`/certificates/issue/${courseId}`, { method: 'POST' });
      setWorkspace((prev) => ({ ...prev, certificateCode: cert.certificateCode }));
      showToast(`Certificate issued: ${cert.certificateCode}`, 'success');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  const lessonIcon = (type) => {
    if (type === 'VIDEO') return <PlayCircle size={15} />;
    if (type === 'LAB') return <FlaskConical size={15} />;
    return <FileText size={15} />;
  };

  if (loading && !workspace) return <div className="page-loader">Opening learning workspace…</div>;
  if (!workspace) return <div className="container section"><div className="empty-state">Unable to load course workspace.</div></div>;

  const lesson = workspace.currentLesson;

  return (
    <div className="learning-shell">
      {/* Curriculum Sidebar */}
      <aside className="learning-sidebar" aria-label="Course curriculum">
        <div className="learning-sidebar-head">
          <Link
            to={`/courses/${courseId}`}
            className="text-muted row-gap"
            style={{ fontSize: 12.5, marginBottom: 8, gap: 5 }}
          >
            <ArrowLeft size={13} /> Back to course overview
          </Link>
          <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 18, lineHeight: 1.25 }}>
            {workspace.courseTitle}
          </h2>
          <div className="mt-2">
            <div className="progress-label-row">
              <span>{workspace.completedLessons}/{workspace.totalLessons} done</span>
              <span>{workspace.progressPercent}%</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${workspace.progressPercent}%` }} />
            </div>
          </div>
        </div>

        <div className="learning-sidebar-scroll">
          {workspace.modules.map((mod) => (
            <div key={mod.id}>
              <div className="sidebar-module-label">{mod.title}</div>
              {mod.lessons.map((l) => (
                <button
                  key={l.id}
                  type="button"
                  id={`sidebar-lesson-${l.id}`}
                  className={`sidebar-lesson-btn ${l.id === lesson.id ? 'active' : ''}`}
                  onClick={() => selectLesson(l.id)}
                >
                  <span style={{ marginTop: 2, color: l.completed ? 'var(--success)' : 'var(--ink-muted)' }}>
                    {l.completed ? <CheckCircle2 size={16} /> : lessonIcon(l.contentType)}
                  </span>
                  <span>
                    <span className="sidebar-lesson-title">{l.title}</span>
                    <span className="sidebar-lesson-meta">
                      <span>{l.contentType}</span>
                      <span>· {l.durationMinutes}m</span>
                    </span>
                  </span>
                </button>
              ))}
            </div>
          ))}

          {workspace.quizzes.length > 0 && (
            <div style={{ marginTop: 14, borderTop: '1px solid var(--border)', paddingTop: 6 }}>
              <div className="sidebar-module-label">Assessments</div>
              {workspace.quizzes.map((q) => (
                <button
                  key={q.id}
                  type="button"
                  className="sidebar-lesson-btn"
                  onClick={() => navigate(`/quizzes/${q.id}`)}
                >
                  <ClipboardCheck size={16} style={{ marginTop: 2, color: q.passed ? 'var(--success)' : 'var(--warm)' }} />
                  <span>
                    <span className="sidebar-lesson-title">{q.title}</span>
                    <span className="sidebar-lesson-meta">
                      <span>{q.questionCount} questions</span>
                      {q.passed && <span style={{ color: 'var(--success)', fontWeight: 600 }}>· Passed</span>}
                    </span>
                  </span>
                </button>
              ))}
            </div>
          )}
        </div>
      </aside>

      {/* Main Learning Stage */}
      <main className="learning-stage">
        <div className="lesson-header-bar">
          <div className="row-gap">
            <span className="tag tag-accent">{lesson.moduleTitle}</span>
            <span className="tag">{lesson.contentType}</span>
            <span className="text-muted" style={{ fontSize: 13 }}>{lesson.durationMinutes} min read</span>
          </div>
          <div className="row-gap">
            <button
              type="button"
              id="lesson-bookmark-btn"
              className={`btn btn-sm ${lesson.bookmarked ? 'btn-warm' : 'btn-secondary'}`}
              onClick={handleBookmark}
            >
              <Bookmark size={14} fill={lesson.bookmarked ? 'currentColor' : 'none'} />
              {lesson.bookmarked ? 'Saved' : 'Bookmark'}
            </button>
            <button
              type="button"
              id="lesson-complete-btn"
              className={`btn btn-sm ${lesson.completed ? 'btn-secondary' : 'btn-primary'}`}
              onClick={handleToggleComplete}
            >
              <CheckCircle2 size={15} />
              {lesson.completed ? 'Completed' : 'Mark complete'}
            </button>
          </div>
        </div>

        <h1 className="lesson-title-main">{lesson.title}</h1>

        {/* Video Lesson Visual Stage */}
        {lesson.contentType === 'VIDEO' && (
          <div className="video-placeholder-frame">
            {!videoPlaying ? (
              <>
                <img
                  src={workspace.courseThumbnail}
                  alt={lesson.title}
                  style={{ width: '100%', height: '100%', objectFit: 'cover', opacity: 0.68 }}
                />
                <div className="video-poster-overlay">
                  <button
                    type="button"
                    className="video-play-btn"
                    aria-label="Play lesson walkthrough"
                    onClick={() => setVideoPlaying(true)}
                  >
                    <Play size={26} fill="currentColor" style={{ marginLeft: 3 }} />
                  </button>
                  <strong style={{ fontSize: 18 }}>Interactive Video Walkthrough</strong>
                  <span style={{ fontSize: 13.5, opacity: 0.88, marginTop: 4 }}>
                    {lesson.durationMinutes} minutes · {workspace.instructorName}
                  </span>
                </div>
              </>
            ) : (
              <div style={{ color: '#fff', textAlign: 'center', padding: 32 }}>
                <PlayCircle size={42} style={{ opacity: 0.85, margin: '0 auto 12px' }} />
                <h3 style={{ color: '#fff', fontFamily: 'var(--font-display)', fontSize: 22 }}>
                  Guided Lesson Playback
                </h3>
                <p style={{ color: '#cbd1d8', fontSize: 14, maxWidth: 460, margin: '8px auto 18px' }}>
                  In production, your HLS/Vimeo/YouTube stream mounts here seamlessly. Use the summary,
                  code lab snippet, and study notes below to follow along offline.
                </p>
                <button type="button" className="btn btn-secondary btn-sm" onClick={() => setVideoPlaying(false)}>
                  Close preview
                </button>
              </div>
            )}
          </div>
        )}

        {/* Lesson Reading Content */}
        <div className="prose-body">
          {lesson.content.split('\n\n').map((para, i) => (
            <p key={i}>{para}</p>
          ))}
        </div>

        {/* Code Snippet Lab */}
        {lesson.codeSnippet && (
          <div className="code-block-card">
            <div className="code-block-head">
              <span>{(lesson.codeLanguage || 'code').toUpperCase()} EXAMPLE</span>
              <button
                type="button"
                onClick={handleCopyCode}
                style={{
                  border: 'none',
                  background: 'transparent',
                  color: '#d8dee9',
                  cursor: 'pointer',
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: 5,
                  fontSize: 12,
                }}
              >
                {copiedCode ? <><Check size={13} /> Copied</> : <><Copy size={13} /> Copy</>}
              </button>
            </div>
            <pre><code>{lesson.codeSnippet}</code></pre>
          </div>
        )}

        {/* Key Takeaway */}
        {lesson.keyTakeaway && (
          <div className="takeaway-callout">
            <strong>Key Takeaway</strong>
            <p style={{ color: 'var(--ink)', fontSize: 14.5 }}>{lesson.keyTakeaway}</p>
          </div>
        )}

        {/* Certificate Banner if eligible or earned */}
        {(workspace.certificateCode || workspace.certificateEligible) && (
          <div className="panel" style={{ background: 'var(--accent-soft)', borderColor: 'rgba(20,90,79,0.25)', marginTop: 22 }}>
            <div className="row-between" style={{ flexWrap: 'wrap' }}>
              <div className="row-gap">
                <Award size={22} style={{ color: 'var(--accent-ink)' }} />
                <div>
                  <strong style={{ color: 'var(--accent-ink)' }}>
                    {workspace.certificateCode ? 'Certificate Earned!' : 'You are eligible for a certificate'}
                  </strong>
                  <p style={{ fontSize: 13, color: 'var(--ink-secondary)' }}>
                    {workspace.certificateCode
                      ? `Verification code: ${workspace.certificateCode}`
                      : 'All lessons complete and assessment passed.'}
                  </p>
                </div>
              </div>
              {workspace.certificateCode ? (
                <Link to="/certificates" className="btn btn-primary btn-sm">View certificate</Link>
              ) : (
                <button type="button" className="btn btn-primary btn-sm" onClick={handleClaimCert}>
                  Claim certificate
                </button>
              )}
            </div>
          </div>
        )}

        {/* Interactive Tabs: Study Notes / Discussions */}
        <div className="lesson-tabs" role="tablist">
          <button
            type="button"
            className={`lesson-tab ${activeTab === 'notes' ? 'active' : ''}`}
            onClick={() => setActiveTab('notes')}
          >
            Personal Notes
          </button>
          <button
            type="button"
            className={`lesson-tab ${activeTab === 'discussions' ? 'active' : ''}`}
            onClick={() => setActiveTab('discussions')}
          >
            Course Q&amp;A ({discussions.length})
          </button>
        </div>

        {activeTab === 'notes' ? (
          <div className="panel">
            <label htmlFor="lesson-note-textarea" style={{ display: 'block', fontWeight: 600, fontSize: 14, marginBottom: 8 }}>
              Private notes for “{lesson.title}”
            </label>
            <textarea
              id="lesson-note-textarea"
              className="textarea"
              rows={5}
              placeholder="Write summaries, edge cases, or interview reminders here — saved directly to MySQL…"
              value={noteText}
              onChange={(e) => setNoteText(e.target.value)}
            />
            <div className="row-between mt-2">
              <span className="text-muted" style={{ fontSize: 12.5 }}>Only visible to you.</span>
              <button
                type="button"
                id="save-note-btn"
                className="btn btn-primary btn-sm"
                disabled={savingNote}
                onClick={handleSaveNote}
              >
                <Save size={14} /> {savingNote ? 'Saving…' : 'Save note'}
              </button>
            </div>
          </div>
        ) : (
          <div className="panel stack-md">
            <form onSubmit={handlePostDiscussion} className="stack-sm">
              <input
                type="text"
                className="input"
                placeholder="Ask a question about this course…"
                value={postTitle}
                onChange={(e) => setPostTitle(e.target.value)}
                required
              />
              <textarea
                className="textarea"
                rows={2}
                placeholder="Share context or code…"
                value={postBody}
                onChange={(e) => setPostBody(e.target.value)}
                required
              />
              <div>
                <button type="submit" className="btn btn-primary btn-sm">
                  <MessageSquare size={14} /> Post to Q&amp;A
                </button>
              </div>
            </form>
            {discussions.map((d) => (
              <div
                key={d.id}
                style={{ padding: 14, borderRadius: 'var(--radius-sm)', background: 'var(--bg)', border: '1px solid var(--border)' }}
              >
                <div className="row-between">
                  <strong style={{ fontSize: 14 }}>{d.title}</strong>
                  <span className="tag">{d.authorRole}</span>
                </div>
                <p className="text-secondary mt-1" style={{ fontSize: 13.5 }}>{d.body}</p>
                <p className="text-muted mt-1" style={{ fontSize: 12 }}>{d.authorName}</p>
              </div>
            ))}
          </div>
        )}

        {/* Previous / Next Navigation */}
        <div className="lesson-nav-footer">
          {prevLesson ? (
            <button type="button" className="btn btn-secondary" onClick={() => selectLesson(prevLesson.id)}>
              <ArrowLeft size={15} /> Previous
            </button>
          ) : <div />}

          <div className="row-gap">
            {nextLesson ? (
              <button type="button" className="btn btn-primary" onClick={() => selectLesson(nextLesson.id)}>
                Next lesson <ArrowRight size={15} />
              </button>
            ) : workspace.quizzes.length > 0 ? (
              <Link to={`/quizzes/${workspace.quizzes[0].id}`} className="btn btn-warm">
                <ClipboardCheck size={16} /> Proceed to Course Test
              </Link>
            ) : (
              <Link to="/dashboard" className="btn btn-primary">
                Back to Dashboard
              </Link>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}
