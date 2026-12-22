import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-inner">
        <div>
          <Link to="/" className="brand" style={{ fontSize: 18 }}>
            <span className="brand-mark" style={{ width: 25, height: 25, fontSize: 14 }}>C</span>
            <span>Cadence LMS</span>
          </Link>
          <p className="text-muted" style={{ fontSize: 13, marginTop: 6 }}>
            Built with Java Spring Boot 3, Spring Security JWT, MySQL 8, and React.
          </p>
        </div>

        <div className="footer-links">
          <Link to="/courses">Catalog</Link>
          <Link to="/tests">Assessments</Link>
          <Link to="/certificates">Verify Certificate</Link>
          <Link to="/login">Sign in</Link>
        </div>
      </div>
    </footer>
  );
}
