import { useEffect, useState, useCallback, useRef } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRight,
  Award,
  CheckCircle2,
  ClipboardCheck,
  Clock,
  Flag,
  RotateCcw,
  XCircle,
} from 'lucide-react';
import { apiRequest } from '../api/client';
import { useToast } from '../context/ToastContext';

const LETTERS = ['A', 'B', 'C', 'D', 'E', 'F'];

export default function QuizPage() {
  const { quizId } = useParams();
  const { showToast } = useToast();

  const [quiz, setQuiz] = useState(null);
  const [loading, setLoading] = useState(true);
  const [phase, setPhase] = useState('intro'); // intro | active | results
  const [currentIdx, setCurrentIdx] = useState(0);
  const [answers, setAnswers] = useState({});
  const [flagged, setFlagged] = useState({});
  const [secondsLeft, setSecondsLeft] = useState(0);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState(null);
  const startedAtRef = useRef(null);

  useEffect(() => {
    setLoading(true);
    apiRequest(`/quizzes/${quizId}`)
      .then((data) => {
        setQuiz(data);
        setSecondsLeft(data.timeLimitMinutes * 60);
      })
      .catch((err) => showToast(err.message, 'error'))
      .finally(() => setLoading(false));
  }, [quizId]);

  const submitQuiz = useCallback(async () => {
    if (!quiz || submitting || phase === 'results') return;
    setSubmitting(true);
    const elapsed = startedAtRef.current
      ? Math.max(1, Math.round((Date.now() - startedAtRef.current) / 1000))
      : 0;
    try {
      const payload = {
        durationSeconds: elapsed,
        answers: quiz.questions.map((q) => ({
          questionId: q.id,
          selectedOptionId: answers[q.id] ?? null,
        })),
      };
      const res = await apiRequest(`/quizzes/${quizId}/submit`, {
        method: 'POST',
        body: JSON.stringify(payload),
      });
      setResult(res);
      setPhase('results');
      showToast(res.passed ? 'Assessment passed!' : 'Assessment submitted.', res.passed ? 'success' : 'default');
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSubmitting(false);
    }
  }, [quiz, answers, quizId, submitting, phase]);

  // Countdown timer
  useEffect(() => {
    if (phase !== 'active') return undefined;
    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          submitQuiz();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [phase, submitQuiz]);

  const startTest = () => {
    setAnswers({});
    setFlagged({});
    setCurrentIdx(0);
    setResult(null);
    setSecondsLeft(quiz.timeLimitMinutes * 60);
    startedAtRef.current = Date.now();
    setPhase('active');
  };

  const formatTime = (s) => {
    const mins = Math.floor(s / 60);
    const secs = s % 60;
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
  };

  if (loading) return <div className="page-loader">Preparing assessment…</div>;
  if (!quiz) return <div className="container section"><div className="empty-state">Assessment not found.</div></div>;

  const answeredCount = Object.keys(answers).length;

  // --- Intro Briefing ---
  if (phase === 'intro') {
    return (
      <div className="quiz-shell">
        <Link to="/tests" className="text-muted row-gap mb-3" style={{ fontSize: 13.5, gap: 5 }}>
          <ArrowLeft size={14} /> Back to Tests Hub
        </Link>
        <div className="panel" style={{ padding: 36 }}>
          <span className="tag tag-accent">{quiz.courseTitle}</span>
          <h1 style={{ fontSize: 34, marginTop: 14, lineHeight: 1.16 }}>{quiz.title}</h1>
          <p className="text-secondary mt-2" style={{ fontSize: 15.5, maxWidth: 600 }}>
            {quiz.description}
          </p>

          <div className="kpi-grid mt-4" style={{ gridTemplateColumns: 'repeat(3, 1fr)', marginBottom: 24 }}>
            <div className="kpi-card" style={{ background: 'var(--bg)' }}>
              <div className="kpi-label">Questions</div>
              <div className="kpi-value">{quiz.questions.length}</div>
            </div>
            <div className="kpi-card" style={{ background: 'var(--bg)' }}>
              <div className="kpi-label">Time Limit</div>
              <div className="kpi-value">{quiz.timeLimitMinutes}m</div>
            </div>
            <div className="kpi-card" style={{ background: 'var(--bg)' }}>
              <div className="kpi-label">Passing Score</div>
              <div className="kpi-value">{quiz.passingScorePercent}%</div>
            </div>
          </div>

          <p className="text-muted mb-3" style={{ fontSize: 13.5 }}>
            Answers are evaluated securely on the Spring Boot backend only after you submit. Flag any
            question to revisit it before finishing.
          </p>

          <button type="button" id="begin-test-btn" className="btn btn-primary btn-lg" onClick={startTest}>
            <ClipboardCheck size={17} /> Begin Assessment
          </button>
        </div>
      </div>
    );
  }

  // --- Results Screen ---
  if (phase === 'results' && result) {
    const ringColor = result.passed ? 'var(--success)' : 'var(--danger)';
    return (
      <div className="quiz-shell">
        <div className="panel" style={{ padding: 36, textAlign: 'center', marginBottom: 24 }}>
          <div
            className="score-ring"
            style={{ background: `conic-gradient(${ringColor} ${result.scorePercent * 3.6}deg, var(--bg-subtle) 0deg)` }}
          >
            <div className="score-ring-inner">
              <strong>{result.scorePercent}%</strong>
              <span>{result.scorePoints}/{result.totalPoints} pts</span>
            </div>
          </div>

          <span className={`tag ${result.passed ? 'tag-success' : 'tag-danger'}`}>
            {result.passed ? 'Passed' : `Did not pass · Need ${result.passingScorePercent}%`}
          </span>
          <h1 style={{ fontSize: 30, marginTop: 12 }}>
            {result.passed ? 'Strong work on this assessment' : 'Review the feedback and try again'}
          </h1>
          <p className="text-secondary mt-1" style={{ fontSize: 14.5 }}>
            Completed in {Math.floor(result.durationSeconds / 60)}m {result.durationSeconds % 60}s.
          </p>

          {result.certificateIssued && (
            <div className="alert alert-success mt-3" style={{ maxWidth: 460, margin: '18px auto 0' }}>
              <Award size={16} style={{ verticalAlign: 'middle', marginRight: 6 }} />
              Certificate unlocked: <span className="mono-code">{result.certificateCode}</span>
            </div>
          )}

          <div className="row-gap mt-4" style={{ justifyContent: 'center' }}>
            <button type="button" className="btn btn-secondary" onClick={startTest}>
              <RotateCcw size={15} /> Retake test
            </button>
            <Link to={`/learn/${result.courseId}`} className="btn btn-primary">
              Return to course
            </Link>
            {result.certificateIssued && (
              <Link to="/certificates" className="btn btn-warm">
                View Certificate
              </Link>
            )}
          </div>
        </div>

        <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 24, marginBottom: 14 }}>
          Question Review &amp; Explanations
        </h2>
        {result.breakdown.map((item, idx) => (
          <div key={item.questionId} className={`review-card ${item.correct ? 'correct' : 'wrong'}`}>
            <div className="row-between">
              <strong style={{ fontSize: 15 }}>
                {idx + 1}. {item.prompt}
              </strong>
              <span className={`tag ${item.correct ? 'tag-success' : 'tag-danger'}`}>
                {item.correct ? <><CheckCircle2 size={12} /> Correct</> : <><XCircle size={12} /> Incorrect</>}
              </span>
            </div>
            <p className="mt-2" style={{ fontSize: 13.5 }}>
              <strong>Your answer:</strong> {item.selectedOptionText}
            </p>
            {!item.correct && (
              <p className="mt-1" style={{ fontSize: 13.5, color: 'var(--success)' }}>
                <strong>Correct answer:</strong> {item.correctOptionText}
              </p>
            )}
            {item.explanation && (
              <p className="text-secondary mt-2" style={{ fontSize: 13.5, background: 'var(--bg)', padding: 10, borderRadius: 8 }}>
                {item.explanation}
              </p>
            )}
          </div>
        ))}
      </div>
    );
  }

  // --- Active Test Screen ---
  const currentQ = quiz.questions[currentIdx];

  return (
    <div className="quiz-shell">
      <div className="quiz-topbar">
        <div className="quiz-topbar-inner">
          <div>
            <strong style={{ fontSize: 15 }}>{quiz.title}</strong>
            <p className="text-muted" style={{ fontSize: 12.5 }}>
              {answeredCount} of {quiz.questions.length} answered
            </p>
          </div>
          <div className="row-gap">
            <span className={`timer-pill ${secondsLeft < 60 ? 'urgent' : ''}`}>
              <Clock size={14} /> {formatTime(secondsLeft)}
            </span>
            <button
              type="button"
              id="submit-quiz-btn"
              className="btn btn-primary btn-sm"
              disabled={submitting}
              onClick={submitQuiz}
            >
              {submitting ? 'Grading…' : 'Submit Test'}
            </button>
          </div>
        </div>
      </div>

      {/* Question Navigator */}
      <div className="question-nav-strip" aria-label="Question navigator">
        {quiz.questions.map((q, i) => (
          <button
            key={q.id}
            type="button"
            className={`q-nav-dot ${i === currentIdx ? 'current' : ''} ${answers[q.id] ? 'answered' : ''} ${flagged[q.id] ? 'flagged' : ''}`}
            onClick={() => setCurrentIdx(i)}
          >
            {i + 1}
          </button>
        ))}
      </div>

      <div className="panel" style={{ padding: 30 }}>
        <div className="row-between mb-2">
          <span className="tag">Question {currentIdx + 1} of {quiz.questions.length}</span>
          <div className="row-gap">
            <span className="text-muted" style={{ fontSize: 13 }}>{currentQ.points} pt{currentQ.points > 1 ? 's' : ''}</span>
            <button
              type="button"
              className={`btn btn-sm ${flagged[currentQ.id] ? 'btn-warm' : 'btn-ghost'}`}
              onClick={() => setFlagged((prev) => ({ ...prev, [currentQ.id]: !prev[currentQ.id] }))}
            >
              <Flag size={13} /> {flagged[currentQ.id] ? 'Flagged' : 'Flag'}
            </button>
          </div>
        </div>

        <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 23, lineHeight: 1.32, marginBottom: 22 }}>
          {currentQ.prompt}
        </h2>

        <div>
          {currentQ.options.map((opt, idx) => {
            const selected = answers[currentQ.id] === opt.id;
            return (
              <button
                key={opt.id}
                type="button"
                className={`option-card ${selected ? 'selected' : ''}`}
                onClick={() => setAnswers((prev) => ({ ...prev, [currentQ.id]: opt.id }))}
              >
                <span className="option-letter">{LETTERS[idx] || idx + 1}</span>
                <span style={{ fontSize: 15 }}>{opt.optionText}</span>
              </button>
            );
          })}
        </div>

        <div className="row-between mt-4">
          <button
            type="button"
            className="btn btn-secondary"
            disabled={currentIdx === 0}
            onClick={() => setCurrentIdx((i) => Math.max(0, i - 1))}
          >
            <ArrowLeft size={15} /> Previous
          </button>

          {currentIdx < quiz.questions.length - 1 ? (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setCurrentIdx((i) => Math.min(quiz.questions.length - 1, i + 1))}
            >
              Next <ArrowRight size={15} />
            </button>
          ) : (
            <button type="button" className="btn btn-primary" disabled={submitting} onClick={submitQuiz}>
              Finish &amp; Grade Test
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
