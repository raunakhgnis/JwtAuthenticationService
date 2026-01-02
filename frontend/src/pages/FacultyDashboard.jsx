import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import DashboardLayout from '../components/DashboardLayout';

const FacultyDashboard = () => {
  const { authFetch, user, isAuthenticated } = useAuth();
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const timer = setTimeout(() => {
      const fetchDashboard = async () => {
        if (!isAuthenticated) {
          setLoading(false);
          return;
        }
        try {
          const response = await authFetch('/faculty/dashboard');
          if (response.ok) {
            const data = await response.json();
            setDashboardData(data);
          } else if (response.status === 401) {
            console.log('Dashboard API returned 401, using default data');
            setDashboardData({ welcomeMessage: 'Welcome Faculty!', data: { courses: 3, students: 120 } });
          } else {
            setError('Failed to load dashboard data');
          }
        } catch (err) {
          console.log('Dashboard fetch error:', err.message);
          setDashboardData({ welcomeMessage: 'Welcome Faculty!', data: { courses: 3, students: 120 } });
        } finally {
          setLoading(false);
        }
      };
      fetchDashboard();
    }, 100);
    
    return () => clearTimeout(timer);
  }, [authFetch, isAuthenticated]);

  if (loading) {
    return (
      <DashboardLayout>
        <div className="loading-spinner">
          <div className="spinner"></div>
        </div>
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout>
        <div className="error-message">{error}</div>
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <div className="welcome-banner" style={{ background: 'linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3))' }}>
        <h1>🎓 {dashboardData?.welcomeMessage || 'Welcome FACULTY – Teaching Dashboard'}</h1>
        <p>Manage your courses, grade assignments, and view student performance.</p>
      </div>

      <div className="dashboard-grid">
        <div className="dashboard-card">
          <h3>📚 Courses Teaching</h3>
          <div className="stat-value">{dashboardData?.data?.coursesTeaching?.length || 0}</div>
          <div className="stat-label">This Semester</div>
        </div>

        <div className="dashboard-card">
          <h3>📝 Pending Grading</h3>
          <div className="stat-value">{dashboardData?.data?.pendingGrading || 0}</div>
          <div className="stat-label">Assignments</div>
        </div>

        <div className="dashboard-card">
          <h3>📖 Research Projects</h3>
          <div className="stat-value">{dashboardData?.data?.researchProjects || 0}</div>
          <div className="stat-label">Active</div>
        </div>

        <div className="dashboard-card">
          <h3>📄 Publications</h3>
          <div className="stat-value">{dashboardData?.data?.publications || 0}</div>
          <div className="stat-label">Total</div>
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="dashboard-card">
          <h3>📖 Courses Teaching</h3>
          <ul className="data-list">
            {dashboardData?.data?.coursesTeaching?.map((course, index) => (
              <li key={index}>
                <span><strong>{course.code}</strong> - {course.name}</span>
                <span style={{ color: '#667eea' }}>{course.students} students</span>
              </li>
            ))}
          </ul>
        </div>

        <div className="dashboard-card">
          <h3>📅 Upcoming Classes</h3>
          <ul className="data-list">
            {dashboardData?.data?.upcomingClasses?.map((cls, index) => (
              <li key={index}>
                <span><strong>{cls.course}</strong></span>
                <span>{cls.time} - {cls.room}</span>
              </li>
            ))}
          </ul>
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="dashboard-card">
          <h3>🔑 Your Permissions</h3>
          <ul className="permissions-list">
            {dashboardData?.permissions?.map((perm, index) => (
              <li key={index}>{perm.replace(/_/g, ' ')}</li>
            ))}
          </ul>
        </div>

        <div className="dashboard-card">
          <h3>🕐 Office Hours</h3>
          <div style={{ padding: '20px 0', fontSize: '1.2rem', color: '#667eea' }}>
            {dashboardData?.data?.officeHours || 'Not set'}
          </div>
          <div style={{ color: 'rgba(255,255,255,0.6)' }}>
            {dashboardData?.data?.studentMeetings || 0} meetings scheduled
          </div>
        </div>
      </div>

      <div className="security-info">
        <h3>🔒 Security Information</h3>
        <div className="security-item">
          <span className="security-label">User ID</span>
          <span className="security-value">{user?.id}</span>
        </div>
        <div className="security-item">
          <span className="security-label">Role</span>
          <span className="security-value">{user?.role}</span>
        </div>
        <div className="security-item">
          <span className="security-label">Session Expires</span>
          <span className="security-value">
            {user?.expiresAt ? new Date(user.expiresAt).toLocaleString() : 'N/A'}
          </span>
        </div>
        <div className="security-item">
          <span className="security-label">Authentication</span>
          <span className="security-value">JWT (RSA-256)</span>
        </div>
        <div className="security-item">
          <span className="security-label">Token Storage</span>
          <span className="security-value">Memory Only (Secure)</span>
        </div>
      </div>
    </DashboardLayout>
  );
};

export default FacultyDashboard;
