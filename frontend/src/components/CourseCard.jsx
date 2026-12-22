import { Link } from 'react-router-dom';
import { BookOpen, Clock, Star } from 'lucide-react';

export default function CourseCard({ course }) {
  return (
    <Link to={`/courses/${course.id}`} className="course-card" id={`course-card-${course.id}`}>
      <div className="course-card-media">
        <img src={course.thumbnailUrl} alt={course.title} loading="lazy" />
      </div>
      <div className="course-card-body">
        <div className="course-card-meta-top">
          <span className="tag tag-accent">{course.category}</span>
          <span className="tag">{course.level}</span>
        </div>

        <h3 className="course-card-title">{course.title}</h3>
        <p className="course-card-summary">{course.summary}</p>

        {course.enrolled && (
          <div style={{ marginBottom: 14 }}>
            <div className="progress-label-row">
              <span>{course.progressPercent >= 100 ? 'Completed' : 'In progress'}</span>
              <span>{course.progressPercent}%</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${course.progressPercent}%` }} />
            </div>
          </div>
        )}

        <div className="course-card-footer">
          <span style={{ fontWeight: 500, color: 'var(--ink-secondary)' }}>{course.instructorName}</span>
          <div className="course-card-stats">
            <span>
              <Clock size={13} /> {course.estimatedHours}h
            </span>
            <span>
              <BookOpen size={13} /> {course.lessonCount}
            </span>
            <span>
              <Star size={13} /> {course.rating.toFixed(1)}
            </span>
          </div>
        </div>
      </div>
    </Link>
  );
}
