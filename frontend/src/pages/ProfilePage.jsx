import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function ProfilePage() {
  const { user, updateProfile } = useAuth();
  const { showToast } = useToast();

  const [fullName, setFullName] = useState(user?.fullName || '');
  const [headline, setHeadline] = useState(user?.headline || '');
  const [bio, setBio] = useState(user?.bio || '');
  const [saving, setSaving] = useState(false);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await updateProfile({ fullName, headline, bio });
      showToast('Profile updated.', 'success');
    } catch (err) {
      showToast(err.message, 'error');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <section className="page-header">
        <div className="container">
          <h1>Profile Settings</h1>
          <p>Manage how your name and bio appear on discussions and issued certificates.</p>
        </div>
      </section>

      <section className="section">
        <div className="container" style={{ maxWidth: 660 }}>
          <div className="panel">
            <div className="row-between mb-3">
              <div>
                <strong style={{ fontSize: 16 }}>{user.email}</strong>
                <p className="text-muted" style={{ fontSize: 13 }}>
                  Joined {new Date(user.createdAt).toLocaleDateString()}
                </p>
              </div>
              <span className="tag tag-accent">{user.role}</span>
            </div>

            <form onSubmit={handleSave}>
              <div className="field">
                <label htmlFor="profile-name">Full Name</label>
                <input
                  id="profile-name"
                  className="input"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  required
                />
              </div>

              <div className="field">
                <label htmlFor="profile-headline">Headline</label>
                <input
                  id="profile-headline"
                  className="input"
                  value={headline}
                  onChange={(e) => setHeadline(e.target.value)}
                  placeholder="e.g., Java & React Engineer"
                />
              </div>

              <div className="field">
                <label htmlFor="profile-bio">Short Bio</label>
                <textarea
                  id="profile-bio"
                  className="textarea"
                  rows={4}
                  value={bio}
                  onChange={(e) => setBio(e.target.value)}
                />
              </div>

              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Saving…' : 'Save changes'}
              </button>
            </form>
          </div>
        </div>
      </section>
    </div>
  );
}
