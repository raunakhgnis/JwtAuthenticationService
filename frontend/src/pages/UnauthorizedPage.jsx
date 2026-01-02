import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const UnauthorizedPage = () => {
  const { isAuthenticated, user, logout } = useAuth();

  return (
    <div className="unauthorized-container">
      <div className="unauthorized-card">
        <h1>403</h1>
        <h2>Access Denied</h2>
        <p>
          You don't have permission to access this page.
          {user && (
            <span> Your current role is <strong>{user.role}</strong>.</span>
          )}
        </p>
        
        {isAuthenticated ? (
          <div style={{ display: 'flex', gap: '15px', justifyContent: 'center' }}>
            <Link 
              to={`/${user?.role?.toLowerCase()}/dashboard`} 
              className="back-btn"
            >
              Go to Your Dashboard
            </Link>
            <button 
              onClick={logout} 
              className="back-btn" 
              style={{ background: 'rgba(255,82,82,0.3)', border: '1px solid #ff5252' }}
            >
              Logout
            </button>
          </div>
        ) : (
          <Link to="/login" className="back-btn">
            Go to Login
          </Link>
        )}
      </div>
    </div>
  );
};

export default UnauthorizedPage;
