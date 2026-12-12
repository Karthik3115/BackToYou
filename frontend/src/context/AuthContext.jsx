import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authApi } from '../api/services';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('slf_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('slf_token'));
  const [loading, setLoading] = useState(Boolean(localStorage.getItem('slf_token')));

  const saveSession = useCallback((jwt, userData) => {
    localStorage.setItem('slf_token', jwt);
    localStorage.setItem('slf_user', JSON.stringify(userData));
    setToken(jwt);
    setUser(userData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('slf_token');
    localStorage.removeItem('slf_user');
    setToken(null);
    setUser(null);
  }, []);

  const refreshProfile = useCallback(async () => {
    if (!localStorage.getItem('slf_token')) {
      setLoading(false);
      return;
    }
    try {
      const res = await authApi.getProfile();
      const profile = res.data?.data;
      if (profile) {
        localStorage.setItem('slf_user', JSON.stringify(profile));
        setUser(profile);
      }
    } catch {
      logout();
    } finally {
      setLoading(false);
    }
  }, [logout]);

  useEffect(() => {
    refreshProfile();
  }, [refreshProfile]);

  const login = async (credentials) => {
    const res = await authApi.login(credentials);
    const { token: jwt, user: userData } = res.data.data;
    saveSession(jwt, userData);
    return userData;
  };

  const register = async (payload) => {
    const res = await authApi.register(payload);
    const { token: jwt, user: userData } = res.data.data;
    saveSession(jwt, userData);
    return userData;
  };

  const updateUserLocal = (updatedUser) => {
    localStorage.setItem('slf_user', JSON.stringify(updatedUser));
    setUser(updatedUser);
  };

  const value = {
    user,
    token,
    loading,
    isAuthenticated: Boolean(token && user),
    isAdmin: user?.role === 'ADMIN',
    isModerator: user?.role === 'MODERATOR' || user?.role === 'ADMIN',
    login,
    register,
    logout,
    refreshProfile,
    updateUserLocal,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
