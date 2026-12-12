import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  CheckCircle2,
  ClipboardList,
  Lock,
  Search,
  ShieldCheck,
} from 'lucide-react';
import { itemApi } from '../api/services';
import ItemCard from '../components/ItemCard';
import { useAuth } from '../context/AuthContext';

export default function LandingPage() {
  const { isAuthenticated } = useAuth();
  const [recentItems, setRecentItems] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    itemApi
      .getAll({ page: 0, size: 6, sortBy: 'createdAt', sortDir: 'desc' })
      .then((res) => setRecentItems(res.data?.data?.content || []))
      .catch(() => setRecentItems([]))
      .finally(() => setLoading(false));
  }, []);

  const features = [
    {
      icon: ClipboardList,
      title: 'Structured Lost & Found Reporting',
      description:
        'Generate unique reference IDs, attach validated photos, and track every reported item from submission to closure.',
    },
    {
      icon: Search,
      title: 'Smart Search & Multi-Filter Discovery',
      description:
        'Filter items by category, campus location, date range, brand, color, and status without exposing private details.',
    },
    {
      icon: ShieldCheck,
      title: 'Verified Ownership Claims',
      description:
        'Strict administrator review with supporting proof, moderator pre-screening, and complete audit logging before handover.',
    },
    {
      icon: Lock,
      title: 'Privacy-First Architecture',
      description:
        'Unique identifying marks and storage locations remain hidden from public listings until verified by authorized staff.',
    },
  ];

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col">
      {/* Top Navbar */}
      <header className="border-b border-slate-200 bg-white sticky top-0 z-30">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-navy-900 text-sm font-bold text-white">
              LF
            </div>
            <span className="text-base font-bold text-navy-900">
              Smart Lost &amp; Found
            </span>
          </Link>

          <nav className="flex items-center gap-3">
            <Link
              to="/browse"
              className="text-sm font-medium text-slate-600 hover:text-navy-900 px-3 py-2"
            >
              Browse Items
            </Link>
            {isAuthenticated ? (
              <Link to="/dashboard" className="btn-primary">
                Go to Dashboard
              </Link>
            ) : (
              <>
                <Link to="/login" className="btn-secondary">
                  Sign In
                </Link>
                <Link to="/register" className="btn-primary">
                  Create Account
                </Link>
              </>
            )}
          </nav>
        </div>
      </header>

      {/* Hero Section */}
      <section className="bg-navy-900 text-white">
        <div className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8 lg:py-24">
          <div className="max-w-3xl">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-navy-800 border border-navy-700 px-3 py-1 text-xs font-semibold text-indigo-200">
              <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />
              Enterprise Campus &amp; Workplace Recovery Platform
            </span>
            <h1 className="mt-5 text-3xl font-bold tracking-tight sm:text-5xl leading-tight">
              Reuniting lost belongings with their rightful owners, securely.
            </h1>
            <p className="mt-4 text-base sm:text-lg text-slate-300 leading-relaxed">
              Report missing property, register found items, verify ownership claims with audit-logged
              approvals, and track physical handovers in one unified system.
            </p>
            <div className="mt-8 flex flex-wrap items-center gap-4">
              <Link
                to={isAuthenticated ? '/report-lost' : '/register'}
                className="btn-primary px-6 py-3 text-base"
              >
                Report a Lost Item
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/browse"
                className="inline-flex items-center gap-2 rounded-lg border border-slate-500 bg-navy-800 px-6 py-3 text-base font-semibold text-white hover:bg-navy-700 transition-colors"
              >
                Browse Found Items
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Feature Grid */}
      <section className="mx-auto max-w-7xl px-4 py-14 sm:px-6 lg:px-8">
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {features.map((feat) => (
            <div key={feat.title} className="card p-6">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-indigo-50 text-indigo-600">
                <feat.icon className="h-5 w-5" />
              </div>
              <h3 className="mt-4 text-base font-semibold text-slate-900">{feat.title}</h3>
              <p className="mt-2 text-sm text-slate-600 leading-relaxed">{feat.description}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Recently Reported Items */}
      <section className="mx-auto max-w-7xl px-4 pb-16 sm:px-6 lg:px-8 w-full flex-1">
        <div className="flex items-center justify-between mb-6">
          <div>
            <h2 className="text-xl font-bold text-slate-900">Recent Lost &amp; Found Reports</h2>
            <p className="text-sm text-slate-500">
              Latest verified listings across campus and facility checkpoints
            </p>
          </div>
          <Link to="/browse" className="text-sm font-semibold text-indigo-600 hover:text-indigo-700">
            View all listings &rarr;
          </Link>
        </div>

        {loading ? (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div key={n} className="card h-72 animate-pulse bg-slate-100" />
            ))}
          </div>
        ) : recentItems.length > 0 ? (
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {recentItems.map((item) => (
              <ItemCard key={item.id} item={item} />
            ))}
          </div>
        ) : (
          <div className="card p-10 text-center text-sm text-slate-500">
            No items reported yet. Sign in to submit the first lost or found report.
          </div>
        )}
      </section>

      <footer className="border-t border-slate-200 bg-white py-6">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between gap-2 text-xs text-slate-500">
          <p>&copy; {new Date().getFullYear()} Smart Lost &amp; Found Management System.</p>
          <p>Spring Boot &bull; React &bull; MySQL &bull; JWT Role-Based Access Control</p>
        </div>
      </footer>
    </div>
  );
}
