import { createContext, useContext, useState, useEffect } from 'react';
import { authAPI } from '../api/auth';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Check if user is logged in
    const storedToken = localStorage.getItem('token');
    const storedUser = localStorage.getItem('user');
    
    if (storedToken && storedUser && storedUser !== 'undefined') {
      try {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      } catch (error) {
        console.error('Failed to parse stored user data:', error);
        // Clear invalid data
        localStorage.removeItem('token');
        localStorage.removeItem('user');
      }
    }
    setLoading(false);
  }, []);

  const login = async (email, password) => {
    const data = await authAPI.login(email, password);
    
    // Backend returns: { id, name, email, phone, roles: Set, token }
    // Extract the primary role from the roles set
    const rolesArray = Array.isArray(data.roles) ? data.roles : Array.from(data.roles || []);
    
    // Prioritize DRIVER over USER (since USER is always present)
    let primaryRole = 'USER';
    if (rolesArray.includes('DRIVER')) {
      primaryRole = 'DRIVER';
    } else if (rolesArray.includes('ADMIN')) {
      primaryRole = 'ADMIN';
    }
    
    const userData = {
      id: data.id,
      name: data.name,
      email: data.email,
      phone: data.phone,
      roles: data.roles,
      role: primaryRole // Add single role for easy access
    };
    
    setToken(data.token);
    setUser(userData);
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(userData));
    return { user: userData, token: data.token };
  };

  const register = async (userData) => {
    const data = await authAPI.register(userData);
    return data;
  };

  const logout = () => {
    setToken(null);
    setUser(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  };

  const value = {
    user,
    token,
    loading,
    login,
    register,
    logout,
    isAuthenticated: !!token,
    isRider: user?.role === 'USER',
    isDriver: user?.role === 'DRIVER'
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
};
