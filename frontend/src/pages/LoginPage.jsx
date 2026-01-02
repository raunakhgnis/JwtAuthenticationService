import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const LoginPage = () => {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setIsLoading(true);

    try {
      const result = await login(email, password);
      
      if (result.success) {
        // Small delay to ensure state is updated before navigation
        setTimeout(() => {
          // Redirect based on role
          switch (result.role) {
            case 'ADMIN':
              navigate('/admin/dashboard', { replace: true });
              break;
            case 'STUDENT':
              navigate('/student/dashboard', { replace: true });
              break;
            case 'FACULTY':
              navigate('/faculty/dashboard', { replace: true });
              break;
            default:
              setError('Unknown role');
          }
        }, 100);
      } else {
        setError(result.error || 'Login failed');
      }
    } catch (err) {
      setError('An error occurred. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  const fillDemoUser = (demoEmail, demoPassword) => {
    setEmail(demoEmail);
    setPassword(demoPassword);
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <div className="login-header">
          <h1>🔐 Secure Login</h1>
          <p>Role-Based Authentication System</p>
        </div>

        {error && (
          <div className="error-message">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="email">Email Address</label>
            <input
              type="email"
              id="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="Enter your email"
              required
              autoComplete="email"
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              type="password"
              id="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Enter your password"
              required
              autoComplete="current-password"
            />
          </div>

          <button 
            type="submit" 
            className="login-btn"
            disabled={isLoading}
          >
            {isLoading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="demo-users">
          <h3>Demo Accounts (Click to fill)</h3>
          <div 
            className="demo-user" 
            onClick={() => fillDemoUser('admin@app.com', 'admin123')}
            style={{ cursor: 'pointer' }}
          >
            <span>admin@app.com</span>
            <span>ADMIN</span>
          </div>
          <div 
            className="demo-user"
            onClick={() => fillDemoUser('student@app.com', 'student123')}
            style={{ cursor: 'pointer' }}
          >
            <span>student@app.com</span>
            <span>STUDENT</span>
          </div>
          <div 
            className="demo-user"
            onClick={() => fillDemoUser('faculty@app.com', 'faculty123')}
            style={{ cursor: 'pointer' }}
          >
            <span>faculty@app.com</span>
            <span>FACULTY</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
