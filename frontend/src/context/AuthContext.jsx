import { createContext, useContext, useState, useEffect, useCallback, useRef } from 'react';

const AuthContext = createContext(null);

// Global auth store that persists across component remounts
const globalAuthStore = {
  token: null,
  user: null,
  isAuthenticated: false,
  initialized: false,
};

// JWT decoder (no external library needed)
const decodeJWT = (token) => {
  try {
    const base64Url = token.split('.')[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(jsonPayload);
  } catch (e) {
    console.error('Failed to decode JWT:', e);
    return null;
  }
};

// Check if token is expired
const isTokenExpired = (token) => {
  const decoded = decodeJWT(token);
  if (!decoded || !decoded.exp) return true;
  return decoded.exp * 1000 < Date.now();
};

export const AuthProvider = ({ children }) => {
  // Use ref to track if this instance has initialized from global store
  const hasInitialized = useRef(false);
  
  // Store token in React state (memory) only - NOT in localStorage
  // Initialize from global store
  const [authState, setAuthState] = useState(() => {
    console.log('AuthProvider initializing, global store:', globalAuthStore);
    return {
      token: globalAuthStore.token,
      user: globalAuthStore.user,
      isAuthenticated: globalAuthStore.isAuthenticated,
      isLoading: false,
    };
  });

  // Sync state to global store whenever it changes
  useEffect(() => {
    globalAuthStore.token = authState.token;
    globalAuthStore.user = authState.user;
    globalAuthStore.isAuthenticated = authState.isAuthenticated;
    globalAuthStore.initialized = true;
    console.log('Global auth store updated:', globalAuthStore);
  }, [authState.token, authState.user, authState.isAuthenticated]);
  
  // On mount, sync from global store if it has newer data
  useEffect(() => {
    if (!hasInitialized.current && globalAuthStore.initialized && globalAuthStore.isAuthenticated) {
      console.log('Restoring auth state from global store');
      setAuthState({
        token: globalAuthStore.token,
        user: globalAuthStore.user,
        isAuthenticated: globalAuthStore.isAuthenticated,
        isLoading: false,
      });
    }
    hasInitialized.current = true;
  }, []);

  // Check token expiry periodically
  useEffect(() => {
    if (authState.token) {
      const checkExpiry = setInterval(() => {
        if (isTokenExpired(authState.token)) {
          console.log('Token expired, logging out...');
          logout();
        }
      }, 30000); // Check every 30 seconds

      return () => clearInterval(checkExpiry);
    }
  }, [authState.token]);

  const login = useCallback(async (email, password) => {
    try {
      const response = await fetch('/auth/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email, password }),
      });

      if (!response.ok) {
        const error = await response.json();
        throw new Error(error.message || 'Login failed');
      }

      const data = await response.json();
      const decoded = decodeJWT(data.token);

      console.log('Login successful, setting auth state for role:', data.role);

      const newState = {
        token: data.token,
        user: {
          id: data.userId,
          email: data.email,
          name: data.name,
          role: data.role,
          expiresAt: decoded?.exp ? new Date(decoded.exp * 1000) : null,
        },
        isAuthenticated: true,
        isLoading: false,
      };

      // Update global store immediately before state update
      globalAuthStore.token = newState.token;
      globalAuthStore.user = newState.user;
      globalAuthStore.isAuthenticated = true;
      globalAuthStore.initialized = true;
      
      console.log('Global store updated before navigation:', globalAuthStore);

      setAuthState(newState);

      return { success: true, role: data.role };
    } catch (error) {
      console.error('Login error:', error);
      return { success: false, error: error.message };
    }
  }, []);

  const logout = useCallback(() => {
    globalAuthStore.token = null;
    globalAuthStore.user = null;
    globalAuthStore.isAuthenticated = false;
    setAuthState({
      token: null,
      user: null,
      isAuthenticated: false,
      isLoading: false,
    });
  }, []);

  // Get auth header for API calls - use global store for immediate access
  const getAuthHeader = useCallback(() => {
    const token = globalAuthStore.token || authState.token;
    if (!token) return {};
    return { Authorization: `Bearer ${token}` };
  }, [authState.token]);

  // Make authenticated API request
  const authFetch = useCallback(async (url, options = {}) => {
    // Use global store for immediate access to token
    const token = globalAuthStore.token || authState.token;
    
    if (!token) {
      console.log('authFetch: No token available');
      throw new Error('Not authenticated');
    }

    if (isTokenExpired(token)) {
      console.log('authFetch: Token expired');
      logout();
      throw new Error('Token expired');
    }

    console.log('authFetch: Making request to', url, 'with token:', token.substring(0, 20) + '...');

    const response = await fetch(url, {
      ...options,
      headers: {
        ...options.headers,
        'Authorization': `Bearer ${token}`,
      },
    });

    console.log('authFetch: Response status:', response.status);

    // Don't logout on 401 - just return the response and let caller handle it
    if (response.status === 403) {
      throw new Error('Forbidden - Insufficient permissions');
    }

    return response;
  }, [authState.token, getAuthHeader, logout]);

  const value = {
    ...authState,
    login,
    logout,
    getAuthHeader,
    authFetch,
    decodeJWT,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export default AuthContext;
