import { useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useAuth } from '../context/AuthContext';
import CourseCard from '../components/CourseCard';

const CATEGORIES = ['All', 'Backend', 'Security', 'Frontend', 'Database', 'Architecture', 'Testing'];
const LEVELS = ['All', 'Beginner', 'Intermediate', 'Advanced'];

export default function CoursesPage() {
  const { user } = useAuth();
  const [courses, setCourses] = useState([]);
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('All');
  const [level, setLevel] = useState('All');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const params = new URLSearchParams();
    if (search.trim()) params.set('search', search.trim());
    if (category !== 'All') params.set('category', category);
    if (level !== 'All') params.set('level', level);
    const qs = params.toString() ? `?${params.toString()}` : '';

    setLoading(true);
    apiRequest(`/courses${qs}`)
      .then(setCourses)
      .catch(() => setCourses([]))
      .finally(() => setLoading(false));
  }, [search, category, level, user]);

  return (
    <div>
      <section className="page-header">
        <div className="container">
          <h1>Course Catalog</h1>
          <p>Browse structured engineering curricula covering APIs, security, databases, UI craft, and testing.</p>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="filter-bar">
            <div className="search-box">
              <Search size={16} />
              <input
                type="search"
                id="catalog-search-input"
                className="input"
                placeholder="Search courses, topics, or instructors…"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>

            <select
              className="select"
              id="catalog-level-select"
              style={{ width: 170 }}
              value={level}
              onChange={(e) => setLevel(e.target.value)}
            >
              {LEVELS.map((l) => (
                <option key={l} value={l}>
                  {l === 'All' ? 'All levels' : l}
                </option>
              ))}
            </select>
          </div>

          <div className="pill-group mb-3">
            {CATEGORIES.map((cat) => (
              <button
                key={cat}
                type="button"
                className={`filter-pill ${category === cat ? 'active' : ''}`}
                onClick={() => setCategory(cat)}
              >
                {cat}
              </button>
            ))}
          </div>

          {loading ? (
            <div className="page-loader">Loading courses…</div>
          ) : courses.length === 0 ? (
            <div className="empty-state">
              <p>No courses match your current filters.</p>
              <button
                type="button"
                className="btn btn-secondary btn-sm mt-2"
                onClick={() => {
                  setSearch('');
                  setCategory('All');
                  setLevel('All');
                }}
              >
                Reset filters
              </button>
            </div>
          ) : (
            <div className="course-grid">
              {courses.map((c) => (
                <CourseCard key={c.id} course={c} />
              ))}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
