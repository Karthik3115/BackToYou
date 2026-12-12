import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  CheckCircle2,
  Clock,
  FolderKanban,
  PackageCheck,
  ShieldAlert,
  Users,
} from 'lucide-react';
import { adminApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';

export default function AdminDashboardPage() {
  const toast = useToast();
  const [dashboard, setDashboard] = useState(null);
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([adminApi.getDashboard(), adminApi.getAnalytics()])
      .then(([dashRes, anaRes]) => {
        setDashboard(dashRes.data?.data);
        setAnalytics(anaRes.data?.data);
      })
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load admin dashboard')))
      .finally(() => setLoading(false));
  }, [toast]);

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3, 4, 5, 6].map((n) => (
            <div key={n} className="card h-28 animate-pulse bg-slate-100" />
          ))}
        </div>
      </div>
    );
  }

  const metrics = [
    { label: 'Total Users', value: dashboard?.totalUsers ?? 0, icon: Users, color: 'bg-indigo-50 text-indigo-600' },
    { label: 'Total Lost Items', value: dashboard?.totalLostItems ?? 0, icon: ShieldAlert, color: 'bg-rose-50 text-rose-600' },
    { label: 'Total Found Items', value: dashboard?.totalFoundItems ?? 0, icon: FolderKanban, color: 'bg-sky-50 text-sky-600' },
    { label: 'Pending Claims', value: dashboard?.pendingClaims ?? 0, icon: Clock, color: 'bg-amber-50 text-amber-600' },
    { label: 'Approved Claims', value: dashboard?.approvedClaims ?? 0, icon: CheckCircle2, color: 'bg-emerald-50 text-emerald-600' },
    { label: 'Recovered Items', value: dashboard?.recoveredItems ?? 0, icon: PackageCheck, color: 'bg-teal-50 text-teal-600' },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Administrator Dashboard</h1>
          <p className="text-sm text-slate-500">
            Live system overview, claim verification queue, and recovery analytics.
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Link to="/admin/claims" className="btn-primary">
            Review Claims ({dashboard?.pendingClaims ?? 0})
          </Link>
          <Link to="/admin/analytics" className="btn-secondary">
            Full Analytics
          </Link>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {metrics.map((m) => (
          <div key={m.label} className="card p-5 flex items-center justify-between">
            <div>
              <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                {m.label}
              </p>
              <p className="mt-2 text-3xl font-bold text-slate-900">{m.value}</p>
            </div>
            <div className={`flex h-12 w-12 items-center justify-center rounded-xl ${m.color}`}>
              <m.icon className="h-6 w-6" />
            </div>
          </div>
        ))}
      </div>

      {/* Chart + Pending Verifications */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900">Lost vs Found &amp; Recovered</h2>
            <Link to="/admin/analytics" className="text-xs font-semibold text-indigo-600 hover:underline">
              Detailed reports &rarr;
            </Link>
          </div>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={analytics?.lostVsFoundStats || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="name" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#4f46e5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900">Pending Claim Verifications</h2>
            <Link to="/admin/claims" className="text-xs font-semibold text-indigo-600 hover:underline">
              Verify all &rarr;
            </Link>
          </div>
          {dashboard?.pendingVerifications?.length > 0 ? (
            <div className="divide-y divide-slate-100">
              {dashboard.pendingVerifications.map((claim) => (
                <div key={claim.id} className="py-3 flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <p className="text-sm font-semibold text-slate-900 truncate">
                      {claim.itemName} ({claim.claimReferenceId})
                    </p>
                    <p className="text-xs text-slate-500">
                      Claimant: {claim.claimantName} &bull; {new Date(claim.createdAt).toLocaleDateString()}
                    </p>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <StatusBadge value={claim.status} />
                    <Link to="/admin/claims" className="btn-secondary py-1 px-2.5 text-xs">
                      Review
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="py-12 text-center text-sm text-slate-500">No pending claims right now.</p>
          )}
        </div>
      </div>

      {/* Recent Reports */}
      <div className="card p-5">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-semibold text-slate-900">Recent Item Reports</h2>
          <Link to="/admin/items" className="text-xs font-semibold text-indigo-600 hover:underline">
            Manage all items &rarr;
          </Link>
        </div>
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50 text-left text-xs font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Ref ID</th>
                <th className="px-4 py-3">Item</th>
                <th className="px-4 py-3">Reporter</th>
                <th className="px-4 py-3">Type</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Moderation</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {(dashboard?.recentReports || []).map((item) => (
                <tr key={item.id} className="hover:bg-slate-50">
                  <td className="px-4 py-3 font-mono text-xs font-bold text-indigo-700">
                    <Link to={`/items/${item.id}`} className="hover:underline">
                      {item.referenceId}
                    </Link>
                  </td>
                  <td className="px-4 py-3 font-medium text-slate-900">{item.itemName}</td>
                  <td className="px-4 py-3 text-slate-600">{item.reportedByName}</td>
                  <td className="px-4 py-3">
                    <StatusBadge value={item.itemType} />
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge value={item.status} />
                  </td>
                  <td className="px-4 py-3">
                    <StatusBadge value={item.moderationStatus} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
