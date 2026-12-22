import { useState, useRef, useEffect } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import {
  Award,
  BookOpen,
  ChevronDown,
  LayoutDashboard,
  LogOut,
  Menu,
  ShieldCheck,
  Sparkles,
  User,
  X,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const dropdownRef = useRef(null);

  useEffect(() => {
    const onClick = (e) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', onClick);
    return () => document.removeEventListener('mousedown', onClick);
  }, []);

  const handleLogout = () => {
    logout();
    setMenuOpen(false);
    setMobileOpen(false);
    navigate('/');
  };

  const initials = user?.fullName
    ? user.fullName
        .split(' ')
        .map((n) => n[0])
        .slice(0, 2)
        .join('')
        .toUpperCase()
    : 'U';

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand" id="nav-brand">
          <span className="brand-mark">C</span>
          <span>Cadence</span>
        </Link>

        <nav className="nav-links" aria-label="Primary navigation">
          <NavLink to="/" end className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} id="nav-home">
            Home
          </NavLink>
          <NavLink to="/courses" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} id="nav-courses">
            Courses
          </NavLink>
          {user && (
            <>
              <NavLink
                to="/dashboard"
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                id="nav-dashboard"
              >
                My Learning
              </NavLink>
              <NavLink to="/tests" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} id="nav-tests">
                Tests
              </NavLink>
              <NavLink
                to="/certificates"
                className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                id="nav-certificates"
              >
                Certificates
              </NavLink>
            </>
          )}
          {user && (user.role === 'INSTRUCTOR' || user.role === 'ADMIN') && (
            <NavLink
              to="/instructor"
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              id="nav-instructor"
            >
              Studio
            </NavLink>
          )}
          {user?.role === 'ADMIN' && (
            <NavLink to="/admin" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} id="nav-admin">
              Admin
            </NavLink>
          )}
        </nav>

        <div className="nav-actions">
          {!user ? (
            <>
              <Link to="/login" className="btn btn-ghost btn-sm" id="nav-login">
                Sign in
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm" id="nav-register">
                Get started
              </Link>
            </>
          ) : (
            <div className="user-menu-wrap" ref={dropdownRef}>
              <button
                type="button"
                className="user-trigger"
                id="nav-user-menu-btn"
                onClick={() => setMenuOpen((o) => !o)}
              >
                <span className="avatar-circle">{initials}</span>
                <span className="user-trigger-name">{user.fullName.split(' ')[0]}</span>
                <ChevronDown size={14} className="text-muted" />
              </button>

              {menuOpen && (
                <div className="user-dropdown" role="menu">
                  <div className="dropdown-header">
                    <strong>{user.fullName}</strong>
                    <span>{user.email}</span>
                    <div className="mt-1">
                      <span className="tag tag-accent">{user.role}</span>
                    </div>
                  </div>
                  <Link to="/dashboard" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                    <LayoutDashboard size={15} /> My Learning
                  </Link>
                  <Link to="/tests" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                    <BookOpen size={15} /> Assessments &amp; Scores
                  </Link>
                  <Link to="/certificates" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                    <Award size={15} /> Certificates
                  </Link>
                  <Link to="/profile" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                    <User size={15} /> Profile Settings
                  </Link>
                  {(user.role === 'INSTRUCTOR' || user.role === 'ADMIN') && (
                    <Link to="/instructor" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                      <Sparkles size={15} /> Instructor Studio
                    </Link>
                  )}
                  {user.role === 'ADMIN' && (
                    <Link to="/admin" className="dropdown-item" onClick={() => setMenuOpen(false)}>
                      <ShieldCheck size={15} /> Admin Console
                    </Link>
                  )}
                  <button type="button" className="dropdown-item danger" id="nav-logout-btn" onClick={handleLogout}>
                    <LogOut size={15} /> Sign out
                  </button>
                </div>
              )}
            </div>
          )}

          <button
            type="button"
            className="mobile-menu-btn"
            aria-label="Toggle menu"
            onClick={() => setMobileOpen((o) => !o)}
          >
            {mobileOpen ? <X size={18} /> : <Menu size={18} />}
          </button>
        </div>
      </div>

      {mobileOpen && (
        <div className="mobile-nav-panel">
          <NavLink to="/" end className="nav-link" onClick={() => setMobileOpen(false)}>
            Home
          </NavLink>
          <NavLink to="/courses" className="nav-link" onClick={() => setMobileOpen(false)}>
            Courses
          </NavLink>
          {user && (
            <>
              <NavLink to="/dashboard" className="nav-link" onClick={() => setMobileOpen(false)}>
                My Learning
              </NavLink>
              <NavLink to="/tests" className="nav-link" onClick={() => setMobileOpen(false)}>
                Tests
              </NavLink>
              <NavLink to="/certificates" className="nav-link" onClick={() => setMobileOpen(false)}>
                Certificates
              </NavLink>
              <NavLink to="/profile" className="nav-link" onClick={() => setMobileOpen(false)}>
                Profile
              </NavLink>
              {(user.role === 'INSTRUCTOR' || user.role === 'ADMIN') && (
                <NavLink to="/instructor" className="nav-link" onClick={() => setMobileOpen(false)}>
                  Instructor Studio
                </NavLink>
              )}
              {user.role === 'ADMIN' && (
                <NavLink to="/admin" className="nav-link" onClick={() => setMobileOpen(false)}>
                  Admin Console
                </NavLink>
              )}
            </>
          )}
        </div>
      )}
    </header>
  );
}
