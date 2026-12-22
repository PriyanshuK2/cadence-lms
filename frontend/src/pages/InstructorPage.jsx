import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, EyeOff, Plus, Sparkles } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useToast } from '../context/ToastContext';

const THUMBS = [
  '/images/course-spring-boot.jpg',
  '/images/course-security-jwt.jpg',
  '/images/course-react-ui.jpg',
  '/images/course-mysql-data.jpg',
  '/images/course-system-design.jpg',
  '/images/course-testing-devops.jpg',
];

export default function InstructorPage() {
  const { showToast } = useToast();
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);

  const [form, setForm] = useState({
    title: '',
    summary: '',
    description: '',
    category: 'Backend',
    level: 'Intermediate',
    estimatedHours: 8,
    thumbnailUrl: THUMBS[0],
    learningOutcomes: 'Design clean REST APIs|Secure routes with JWT',
    published: true,
  });

  const loadCourses = () => {
    apiRequest('/instructor/courses')
      .then(setCourses)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadCourses();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await apiRequest('/instructor/courses', {
        method: 'POST',
        body: JSON.stringify(form),
      });
      showToast('Course created!', 'success');
      setShowCreate(false);
      setForm({
        ...form,
        title: '',
        summary: '',
        description: '',
      });
      loadCourses();
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  const handleTogglePublish = async (course) => {
    try {
      const updated = await apiRequest(`/instructor/courses/${course.id}/publish`, {
        method: 'PATCH',
        body: JSON.stringify({ published: !course.published }),
      });
      setCourses((prev) => prev.map((c) => (c.id === course.id ? updated : c)));
      showToast(updated.published ? 'Course published.' : 'Course set to draft.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  if (loading) return <div className="page-loader">Loading Instructor Studio…</div>;

  return (
    <div>
      <section className="page-header">
        <div className="container row-between" style={{ flexWrap: 'wrap' }}>
          <div>
            <span className="tag tag-accent mb-2"><Sparkles size={12} /> Role Protected: INSTRUCTOR / ADMIN</span>
            <h1>Instructor Studio</h1>
            <p>Author new courses, control publication visibility, and monitor learner enrollments.</p>
          </div>
          <button
            type="button"
            id="instructor-new-course-btn"
            className="btn btn-primary"
            onClick={() => setShowCreate((v) => !v)}
          >
            <Plus size={16} /> {showCreate ? 'Close form' : 'New Course'}
          </button>
        </div>
      </section>

      <section className="section">
        <div className="container stack-lg">
          {showCreate && (
            <div className="panel">
              <h2 style={{ fontFamily: 'var(--font-display)', fontSize: 22, marginBottom: 16 }}>
                Create a new course
              </h2>
              <form onSubmit={handleCreate} className="stack-sm">
                <div className="split-2">
                  <div className="field" style={{ marginBottom: 0 }}>
                    <label>Course Title</label>
                    <input
                      className="input"
                      required
                      minLength={3}
                      value={form.title}
                      onChange={(e) => setForm({ ...form, title: e.target.value })}
                      placeholder="e.g., Kafka Event-Driven Microservices"
                    />
                  </div>
                  <div className="field" style={{ marginBottom: 0 }}>
                    <label>Category</label>
                    <select
                      className="select"
                      value={form.category}
                      onChange={(e) => setForm({ ...form, category: e.target.value })}
                    >
                      {['Backend', 'Security', 'Frontend', 'Database', 'Architecture', 'Testing'].map((c) => (
                        <option key={c} value={c}>{c}</option>
                      ))}
                    </select>
                  </div>
                </div>

                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Short Summary</label>
                  <input
                    className="input"
                    required
                    minLength={10}
                    value={form.summary}
                    onChange={(e) => setForm({ ...form, summary: e.target.value })}
                    placeholder="Concise one-sentence hook shown on course cards"
                  />
                </div>

                <div className="field" style={{ marginBottom: 0 }}>
                  <label>Full Description</label>
                  <textarea
                    className="textarea"
                    rows={3}
                    required
                    minLength={20}
                    value={form.description}
                    onChange={(e) => setForm({ ...form, description: e.target.value })}
                    placeholder="Explain what learners will build and understand…"
                  />
                </div>

                <div className="split-2">
                  <div className="field" style={{ marginBottom: 0 }}>
                    <label>Level</label>
                    <select
                      className="select"
                      value={form.level}
                      onChange={(e) => setForm({ ...form, level: e.target.value })}
                    >
                      <option value="Beginner">Beginner</option>
                      <option value="Intermediate">Intermediate</option>
                      <option value="Advanced">Advanced</option>
                    </select>
                  </div>
                  <div className="field" style={{ marginBottom: 0 }}>
                    <label>Estimated Hours</label>
                    <input
                      type="number"
                      min={1}
                      max={200}
                      className="input"
                      value={form.estimatedHours}
                      onChange={(e) => setForm({ ...form, estimatedHours: Number(e.target.value) })}
                    />
                  </div>
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: 13, fontWeight: 600, marginBottom: 6 }}>
                    Cover Artwork
                  </label>
                  <div className="row-gap">
                    {THUMBS.map((t) => (
                      <button
                        key={t}
                        type="button"
                        onClick={() => setForm({ ...form, thumbnailUrl: t })}
                        style={{
                          padding: 2,
                          borderRadius: 8,
                          border: form.thumbnailUrl === t ? '2px solid var(--accent)' : '1px solid var(--border)',
                          background: 'transparent',
                          cursor: 'pointer',
                        }}
                      >
                        <img src={t} alt="" style={{ width: 68, height: 42, objectFit: 'cover', borderRadius: 6 }} />
                      </button>
                    ))}
                  </div>
                </div>

                <div className="mt-2">
                  <button type="submit" className="btn btn-primary">
                    Save &amp; Create Course
                  </button>
                </div>
              </form>
            </div>
          )}

          <div className="panel">
            <div className="panel-header">
              <h2>Managed Courses</h2>
              <span className="tag">{courses.length} total</span>
            </div>

            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Course</th>
                    <th>Category</th>
                    <th>Lessons</th>
                    <th>Enrollments</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {courses.map((c) => (
                    <tr key={c.id}>
                      <td>
                        <Link to={`/courses/${c.id}`} style={{ fontWeight: 600, color: 'var(--ink)' }}>
                          {c.title}
                        </Link>
                      </td>
                      <td>{c.category}</td>
                      <td>{c.lessonCount}</td>
                      <td>{c.enrollmentCount}</td>
                      <td>
                        <span className={`tag ${c.published ? 'tag-success' : 'tag-amber'}`}>
                          {c.published ? 'Published' : 'Draft'}
                        </span>
                      </td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleTogglePublish(c)}
                        >
                          {c.published ? <><EyeOff size={13} /> Unpublish</> : <><Eye size={13} /> Publish</>}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
