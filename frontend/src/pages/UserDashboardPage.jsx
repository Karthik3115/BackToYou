import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  CheckSquare,
  PackageCheck,
  PackagePlus,
  Search,
  ShieldAlert,
} from 'lucide-react';
import { dashboardApi } from '../api/services';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/axiosClient';
import StatusBadge from '../components/StatusBadge';

export default function UserDashboardPage() {
  const { user } = useAuth();
  const toast = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardApi
      .getUserDashboard()
      .then((res) => setData(res.data?.data))
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load dashboard')))
      .finally(() => setLoading(false));
  }, [toast]);

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="h-24 card animate-pulse bg-slate-100" />
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {[1, 2, 3, 4].map((n) => (
            <div key={n} className="h-28 card animate-pulse bg-slate-100" />
          ))}
        </div>
      </div>
    );
  }

  const statCards = [
    {
      label: 'Total Lost Reports',
      value: data?.totalLostReports ?? 0,
      icon: ShieldAlert,
      color: 'bg-rose-50 text-rose-600',
    },
    {
      label: 'Total Found Reports',
      value: data?.totalFoundReports ?? 0,
      icon: PackagePlus,
      color: 'bg-sky-50 text-sky-600',
    },
    {
      label: 'Active Claims',
      value: data?.activeClaims ?? 0,
      icon: CheckSquare,
      color: 'bg-amber-50 text-amber-600',
    },
    {
      label: 'Recovered Items',
      value: data?.recoveredItems ?? 0,
      icon: PackageCheck,
      color: 'bg-emerald-50 text-emerald-600',
    },
  ];

  const claimOverview = data?.claimStatusOverview || {};

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Welcome, {user?.fullName}</h1>
          <p className="text-sm text-slate-500">
            Track your lost and found reports, active claims, and item recovery status.
          </p>
        </div>
        <div className="flex flex-wrap gap-2.5">
          <Link to="/report-lost" className="btn-primary">
            <ShieldAlert className="h-4 w-4" />
            Report Lost
          </Link>
          <Link to="/report-found" className="btn-secondary">
            <PackagePlus className="h-4 w-4" />
            Register Found
          </Link>
          <Link to="/browse" className="btn-secondary">
            <Search className="h-4 w-4" />
            Browse
          </Link>
        </div>
      </div>

      {/* Summary Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {statCards.map((card) => (
          <div key={card.label} className="card p-5 flex items-center justify-between">
            <div>
              <p className="text-xs font-medium uppercase tracking-wider text-slate-500">
                {card.label}
              </p>
              <p className="mt-2 text-3xl font-bold text-slate-900">{card.value}</p>
            </div>
            <div className={`flex h-12 w-12 items-center justify-center rounded-xl ${card.color}`}>
              <card.icon className="h-6 w-6" />
            </div>
          </div>
        ))}
      </div>

      {/* Claim Overview Bar */}
      <div className="card p-5">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-semibold text-slate-900">Claim Status Overview</h2>
          <Link to="/my-claims" className="text-xs font-semibold text-indigo-600 hover:underline">
            View all claims &rarr;
          </Link>
        </div>
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
          {['PENDING', 'FORWARDED', 'APPROVED', 'REJECTED'].map((status) => (
            <div key={status} className="rounded-lg border border-slate-200 bg-slate-50 p-3.5">
              <StatusBadge value={status} />
              <p className="mt-2 text-2xl font-bold text-slate-900">{claimOverview[status] ?? 0}</p>
            </div>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Recently Reported Items */}
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900">Recently Reported Items</h2>
            <Link to="/my-reports" className="text-xs font-semibold text-indigo-600 hover:underline">
              Manage reports &rarr;
            </Link>
          </div>
          {data?.recentReports?.length > 0 ? (
            <div className="divide-y divide-slate-100">
              {data.recentReports.map((item) => (
                <Link
                  key={item.id}
                  to={`/items/${item.id}`}
                  className="flex items-center justify-between py-3 hover:bg-slate-50 -mx-2 px-2 rounded-lg transition-colors"
                >
                  <div className="min-w-0 pr-3">
                    <p className="text-sm font-semibold text-slate-900 truncate">{item.itemName}</p>
                    <p className="text-xs text-slate-500">
                      <span className="font-mono">{item.referenceId}</span> &bull; {item.location} &bull;{' '}
                      {item.eventDate}
                    </p>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <StatusBadge value={item.itemType} />
                    <StatusBadge value={item.status} />
                  </div>
                </Link>
              ))}
            </div>
          ) : (
            <p className="text-sm text-slate-500 py-6 text-center">
              You have not submitted any lost or found reports yet.
            </p>
          )}
        </div>

        {/* Recent Activities */}
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900 flex items-center gap-2">
              <Activity className="h-4 w-4 text-indigo-600" />
              Recent Personal Activity
            </h2>
          </div>
          {data?.recentActivities?.length > 0 ? (
            <div className="space-y-3">
              {data.recentActivities.map((act) => (
                <div
                  key={act.id}
                  className="flex items-start justify-between gap-3 rounded-lg border border-slate-100 bg-slate-50/70 p-3"
                >
                  <div>
                    <p className="text-xs font-semibold text-indigo-700">
                      {act.action.replaceAll('_', ' ')}
                    </p>
                    <p className="text-sm text-slate-700 mt-0.5">{act.details}</p>
                  </div>
                  <span className="text-[11px] text-slate-400 shrink-0">
                    {new Date(act.createdAt).toLocaleDateString()}
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-sm text-slate-500 py-6 text-center">No recent activity recorded.</p>
          )}
        </div>
      </div>
    </div>
  );
}
