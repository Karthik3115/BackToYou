import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { notificationsApi } from '../api/services';
import { useAuth } from './AuthContext';

const NotificationContext = createContext(null);

export function NotificationProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [unreadCount, setUnreadCount] = useState(0);

  const fetchUnreadCount = useCallback(async () => {
    if (!isAuthenticated) {
      setUnreadCount(0);
      return;
    }
    try {
      const data = await notificationsApi.list({ page: 0, size: 1 });
      setUnreadCount(data?.unreadCount || 0);
    } catch {
      // Ignore background poll error
    }
  }, [isAuthenticated]);

  useEffect(() => {
    fetchUnreadCount();
    if (!isAuthenticated) return undefined;
    const timer = setInterval(fetchUnreadCount, 30000);
    return () => clearInterval(timer);
  }, [fetchUnreadCount, isAuthenticated]);

  return (
    <NotificationContext.Provider value={{ unreadCount, setUnreadCount, refreshUnreadCount: fetchUnreadCount }}>
      {children}
    </NotificationContext.Provider>
  );
}

export function useNotifications() {
  const ctx = useContext(NotificationContext);
  if (!ctx) throw new Error('useNotifications must be used within NotificationProvider');
  return ctx;
}
