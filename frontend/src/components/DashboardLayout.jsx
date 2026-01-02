import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const DashboardLayout = ({ children }) => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getRoleBadgeClass = () => {
    switch (user?.role) {
      case 'ADMIN':
        return 'role-badge admin';
      case 'STUDENT':
        return 'role-badge student';
      case 'FACULTY':
        return 'role-badge faculty';
      default:
        return 'role-badge';
    }
  };

  return (
    <div className="dashboard-container">
      <header className="dashboard-header">
        <div className="header-left">
          <h2>🔐 Auth System</h2>
          <span className={getRoleBadgeClass()}>{user?.role}</span>
        </div>
        
        <div className="user-info">
          <span>{user?.name || user?.email}</span>
          <button onClick={handleLogout} className="logout-btn">
            Logout
          </button>
        </div>
      </header>

      <main className="dashboard-content">
        {children}
      </main>
    </div>
  );
};

export default DashboardLayout;
