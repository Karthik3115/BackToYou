import { useCallback, useEffect, useState } from 'react';
import { Bell, Check, CheckCheck } from 'lucide-react';
import { notificationApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import Pagination from '../components/Pagination';

export default function NotificationsPage() {
  const toast = useToast();
  const [pageData, setPageData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [unreadCount, setUnreadCount] = useState(0);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const loadNotifications = useCallback(async (targetPage) => {
    setLoading(true);
    try {
      const res = await notificationApi.getAll({ page: targetPage, size: 15 });
      const payload = res.data?.data;
      setPageData(payload?.notifications || { content: [], totalPages: 0, totalElements: 0 });
      setUnreadCount(payload?.unreadCount || 0);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load notifications'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadNotifications(page);
  }, [loadNotifications, page]);

  const handleMarkRead = async (id) => {
    try {
      await notificationApi.markAsRead(id);
      loadNotifications(page);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      toast.success('All notifications marked as read');
      loadNotifications(page);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">
            Notifications
            {unreadCount > 0 && (
              <span className="ml-2.5 rounded-full bg-rose-100 px-2.5 py-0.5 text-xs font-bold text-rose-700">
                {unreadCount} unread
              </span>
            )}
          </h1>
          <p className="text-sm text-slate-500">
            Real-time alerts for reports, claim reviews, status updates, and item recoveries.
          </p>
        </div>

        {unreadCount > 0 && (
          <button type="button" onClick={handleMarkAllRead} className="btn-secondary">
            <CheckCheck className="h-4 w-4" />
            Mark All Read
          </button>
        )}
      </div>

      <div className="card divide-y divide-slate-100 overflow-hidden">
        {loading ? (
          <div className="p-8 text-center text-sm text-slate-500">Loading notifications...</div>
        ) : pageData.content?.length > 0 ? (
          pageData.content.map((notif) => (
            <div
              key={notif.id}
              className={`p-5 flex items-start justify-between gap-4 transition-colors ${
                notif.read ? 'bg-white' : 'bg-indigo-50/40'
              }`}
            >
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  {!notif.read && <span className="h-2 w-2 rounded-full bg-indigo-600" />}
                  <h3 className="text-sm font-semibold text-slate-900">{notif.title}</h3>
                  {notif.referenceId && (
                    <span className="rounded bg-slate-100 px-2 py-0.5 font-mono text-[11px] font-semibold text-slate-700">
                      {notif.referenceId}
                    </span>
                  )}
                </div>
                <p className="text-sm text-slate-600">{notif.message}</p>
                <p className="text-xs text-slate-400">
                  {new Date(notif.createdAt).toLocaleString()}
                </p>
              </div>

              {!notif.read && (
                <button
                  type="button"
                  onClick={() => handleMarkRead(notif.id)}
                  className="btn-secondary py-1.5 px-2.5 text-xs shrink-0"
                >
                  <Check className="h-3.5 w-3.5" />
                  Mark Read
                </button>
              )}
            </div>
          ))
        ) : (
          <div className="p-12 text-center">
            <Bell className="mx-auto h-10 w-10 text-slate-300" />
            <p className="mt-3 text-sm font-semibold text-slate-900">No notifications yet</p>
          </div>
        )}
      </div>

      <Pagination
        page={page}
        totalPages={pageData.totalPages}
        totalElements={pageData.totalElements}
        onPageChange={setPage}
      />
    </div>
  );
}
