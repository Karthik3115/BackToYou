import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Line,
  LineChart,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { adminApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';

const PIE_COLORS = ['#4f46e5', '#0284c7', '#10b981', '#f59e0b', '#e11d48', '#6366f1'];

export default function AdminAnalyticsPage() {
  const toast = useToast();
  const [analytics, setAnalytics] = useState(null);
  const [auditLogs, setAuditLogs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([adminApi.getAnalytics(), adminApi.getAuditLogs({ page: 0, size: 12 })])
      .then(([anaRes, logRes]) => {
        setAnalytics(anaRes.data?.data);
        setAuditLogs(logRes.data?.data?.content || []);
      })
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load analytics')))
      .finally(() => setLoading(false));
  }, [toast]);

  if (loading) {
    return <div className="card h-96 animate-pulse bg-slate-100" />;
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Analytics &amp; System Reports</h1>
        <p className="text-sm text-slate-500">
          Real-time metrics computed directly from MySQL records and audit trails.
        </p>
      </div>

      {/* KPI Summary */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="card p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Total Reported Items</p>
          <p className="mt-2 text-3xl font-bold text-slate-900">{analytics?.totalItems ?? 0}</p>
        </div>
        <div className="card p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Total Ownership Claims</p>
          <p className="mt-2 text-3xl font-bold text-slate-900">{analytics?.totalClaims ?? 0}</p>
        </div>
        <div className="card p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Recovered Items</p>
          <p className="mt-2 text-3xl font-bold text-emerald-600">{analytics?.totalRecoveries ?? 0}</p>
        </div>
        <div className="card p-5">
          <p className="text-xs font-semibold uppercase text-slate-500">Recovery Rate</p>
          <p className="mt-2 text-3xl font-bold text-indigo-600">
            {analytics?.recoveryRatePercent ?? 0}%
          </p>
        </div>
      </div>

      {/* Charts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <h2 className="text-base font-semibold text-slate-900 mb-4">
            Monthly Reporting Trends (Last 6 Months)
          </h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={analytics?.monthlyTrends || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="lost" name="Lost" stroke="#e11d48" strokeWidth={2} />
                <Line type="monotone" dataKey="found" name="Found" stroke="#0284c7" strokeWidth={2} />
                <Line
                  type="monotone"
                  dataKey="recovered"
                  name="Recovered"
                  stroke="#10b981"
                  strokeWidth={2}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <h2 className="text-base font-semibold text-slate-900 mb-4">Item Category Distribution</h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={analytics?.categoryDistribution || []}
                  dataKey="count"
                  nameKey="category"
                  cx="50%"
                  cy="50%"
                  outerRadius={95}
                  label
                >
                  {(analytics?.categoryDistribution || []).map((entry, idx) => (
                    <Cell key={entry.category} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5 lg:col-span-2">
          <h2 className="text-base font-semibold text-slate-900 mb-4">
            Item Status &amp; Recovery Breakdown
          </h2>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={analytics?.recoveryStatistics || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="status" tick={{ fontSize: 11 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#1e3a6d" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Audit Trail */}
      <div className="card p-5">
        <h2 className="text-base font-semibold text-slate-900 mb-4">Recent Audit Trail</h2>
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50 text-left text-xs font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Timestamp</th>
                <th className="px-4 py-3">Actor</th>
                <th className="px-4 py-3">Action</th>
                <th className="px-4 py-3">Details</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {auditLogs.map((log) => (
                <tr key={log.id} className="hover:bg-slate-50">
                  <td className="px-4 py-2.5 text-xs text-slate-500 whitespace-nowrap">
                    {new Date(log.createdAt).toLocaleString()}
                  </td>
                  <td className="px-4 py-2.5 text-xs font-medium text-slate-700">
                    {log.performedByEmail}
                  </td>
                  <td className="px-4 py-2.5 text-xs font-semibold text-indigo-700">
                    {log.action}
                  </td>
                  <td className="px-4 py-2.5 text-xs text-slate-600">{log.details}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
