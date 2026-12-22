import { useEffect, useState } from 'react';
import { Award, BookOpen, ClipboardCheck, ShieldCheck, Users } from 'lucide-react';
import { apiRequest } from '../api/client';
import { useToast } from '../context/ToastContext';

export default function AdminPage() {
  const { showToast } = useToast();
  const [overview, setOverview] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = () => {
    Promise.all([apiRequest('/admin/overview'), apiRequest('/admin/users')])
      .then(([ov, us]) => {
        setOverview(ov);
        setUsers(us);
      })
      .catch((err) => showToast(err.message, 'error'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleRoleChange = async (userId, nextRole) => {
    try {
      const updated = await apiRequest(`/admin/users/${userId}/role`, {
        method: 'PATCH',
        body: JSON.stringify({ role: nextRole }),
      });
      setUsers((prev) => prev.map((u) => (u.id === userId ? updated : u)));
      showToast(`Updated ${updated.fullName} to ${nextRole}.`, 'success');
    } catch (err) {
      showToast(err.message, 'error');
    }
  };

  if (loading) return <div className="page-loader">Loading Admin Console…</div>;
  if (!overview) return <div className="container section"><div className="empty-state">Unable to load admin metrics.</div></div>;

  return (
    <div>
      <section className="page-header">
        <div className="container">
          <span className="tag tag-warm mb-2"><ShieldCheck size={12} /> Role Protected: ADMIN ONLY</span>
          <h1>Admin Console</h1>
          <p>Platform-wide analytics, course oversight, and JWT role assignment backed by MySQL.</p>
        </div>
      </section>

      <section className="section">
        <div className="container stack-lg">
          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label"><span>Total Users</span><Users size={15} /></div>
              <div className="kpi-value">{overview.totalUsers}</div>
              <div className="kpi-sub">{overview.totalStudents} students · {overview.totalInstructors} instructors</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label"><span>Courses</span><BookOpen size={15} /></div>
              <div className="kpi-value">{overview.totalCourses}</div>
              <div className="kpi-sub">{overview.publishedCourses} published</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label"><span>Quiz Attempts</span><ClipboardCheck size={15} /></div>
              <div className="kpi-value">{overview.totalQuizAttempts}</div>
              <div className="kpi-sub">{overview.totalEnrollments} active enrollments</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label"><span>Certificates</span><Award size={15} /></div>
              <div className="kpi-value">{overview.totalCertificates}</div>
              <div className="kpi-sub">Issued credentials</div>
            </div>
          </div>

          <div className="panel">
            <div className="panel-header">
              <h2>User &amp; Role Management</h2>
              <span className="tag">{users.length} accounts</span>
            </div>
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Joined</th>
                    <th>Role Authority</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((u) => (
                    <tr key={u.id}>
                      <td style={{ fontWeight: 600, color: 'var(--ink)' }}>{u.fullName}</td>
                      <td>{u.email}</td>
                      <td>{new Date(u.createdAt).toLocaleDateString()}</td>
                      <td>
                        <select
                          className="select"
                          style={{ width: 155, padding: '6px 10px' }}
                          value={u.role}
                          onChange={(e) => handleRoleChange(u.id, e.target.value)}
                        >
                          <option value="STUDENT">STUDENT</option>
                          <option value="INSTRUCTOR">INSTRUCTOR</option>
                          <option value="ADMIN">ADMIN</option>
                        </select>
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
