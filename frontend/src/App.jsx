import { BrowserRouter, Outlet, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';

import LandingPage from './pages/LandingPage';
import RegisterPage from './pages/RegisterPage';
import LoginPage from './pages/LoginPage';
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import UserDashboardPage from './pages/UserDashboardPage';
import AdminDashboardPage from './pages/AdminDashboardPage';
import ReportLostPage from './pages/ReportLostPage';
import ReportFoundPage from './pages/ReportFoundPage';
import BrowseItemsPage from './pages/BrowseItemsPage';
import ItemDetailsPage from './pages/ItemDetailsPage';
import SubmitClaimPage from './pages/SubmitClaimPage';
import MyReportsPage from './pages/MyReportsPage';
import MyClaimsPage from './pages/MyClaimsPage';
import RecoveryTrackingPage from './pages/RecoveryTrackingPage';
import NotificationsPage from './pages/NotificationsPage';
import ProfilePage from './pages/ProfilePage';
import AdminUsersPage from './pages/AdminUsersPage';
import AdminItemsPage from './pages/AdminItemsPage';
import AdminClaimsPage from './pages/AdminClaimsPage';
import AdminAnalyticsPage from './pages/AdminAnalyticsPage';
import ModeratorQueuePage from './pages/ModeratorQueuePage';
import NotFoundPage from './pages/NotFoundPage';

function ConditionalLayout() {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <Layout /> : <Outlet />;
}

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            {/* Public routes */}
            <Route path="/" element={<LandingPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />

            {/* Dual public/authenticated browse & item details */}
            <Route element={<ConditionalLayout />}>
              <Route path="/browse" element={<BrowseItemsPage />} />
              <Route path="/items/:id" element={<ItemDetailsPage />} />
            </Route>

            {/* Authenticated user workspace */}
            <Route
              element={
                <ProtectedRoute>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route path="/dashboard" element={<UserDashboardPage />} />
              <Route path="/report-lost" element={<ReportLostPage />} />
              <Route path="/report-found" element={<ReportFoundPage />} />
              <Route path="/submit-claim" element={<SubmitClaimPage />} />
              <Route path="/submit-claim/:referenceId" element={<SubmitClaimPage />} />
              <Route path="/my-reports" element={<MyReportsPage />} />
              <Route path="/my-claims" element={<MyClaimsPage />} />
              <Route path="/recoveries" element={<RecoveryTrackingPage />} />
              <Route path="/notifications" element={<NotificationsPage />} />
              <Route path="/profile" element={<ProfilePage />} />
            </Route>

            {/* Moderator + Admin routes */}
            <Route
              element={
                <ProtectedRoute allowedRoles={['MODERATOR', 'ADMIN']}>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route path="/moderator/queue" element={<ModeratorQueuePage />} />
            </Route>

            {/* Admin-only routes */}
            <Route
              element={
                <ProtectedRoute allowedRoles={['ADMIN']}>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route path="/admin" element={<AdminDashboardPage />} />
              <Route path="/admin/users" element={<AdminUsersPage />} />
              <Route path="/admin/items" element={<AdminItemsPage />} />
              <Route path="/admin/claims" element={<AdminClaimsPage />} />
              <Route path="/admin/analytics" element={<AdminAnalyticsPage />} />
            </Route>

            {/* 404 */}
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ToastProvider>
  );
}
