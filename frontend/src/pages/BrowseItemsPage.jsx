import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Filter, PackageSearch, RotateCcw, Search } from 'lucide-react';
import { itemApi } from '../api/services';
import ItemCard from '../components/ItemCard';
import Pagination from '../components/Pagination';
import { ITEM_CATEGORIES, ITEM_STATUSES } from '../utils/constants';
import { useAuth } from '../context/AuthContext';

const INITIAL_FILTERS = {
  keyword: '',
  category: '',
  location: '',
  color: '',
  brand: '',
  itemType: '',
  status: '',
  startDate: '',
  endDate: '',
  sortBy: 'createdAt',
  sortDir: 'desc',
};

export default function BrowseItemsPage() {
  const { isAuthenticated } = useAuth();
  const [filters, setFilters] = useState(INITIAL_FILTERS);
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [showAdvanced, setShowAdvanced] = useState(false);

  const fetchItems = useCallback(async (activeFilters, targetPage) => {
    setLoading(true);
    try {
      const params = { page: targetPage, size: 9 };
      Object.entries(activeFilters).forEach(([key, val]) => {
        if (val !== '' && val !== null && val !== undefined) {
          params[key] = val;
        }
      });
      const res = await itemApi.search(params);
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch {
      setData({ content: [], totalPages: 0, totalElements: 0 });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchItems(filters, page);
  }, [fetchItems, page]); // eslint-disable-line react-hooks/exhaustive-deps

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchItems(filters, 0);
  };

  const handleReset = () => {
    setFilters(INITIAL_FILTERS);
    setPage(0);
    fetchItems(INITIAL_FILTERS, 0);
  };

  const content = (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Browse Lost &amp; Found Items</h1>
          <p className="text-sm text-slate-500">
            Search across reported items using keywords, category, location, color, brand, and dates.
          </p>
        </div>
        {isAuthenticated && (
          <div className="flex gap-2">
            <Link to="/report-lost" className="btn-secondary">
              Report Lost
            </Link>
            <Link to="/report-found" className="btn-primary">
              Register Found
            </Link>
          </div>
        )}
      </div>

      {/* Search & Filter Card */}
      <form onSubmit={handleSearch} className="card p-5 space-y-4">
        <div className="flex flex-col md:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
            <input
              type="text"
              className="input-field pl-10"
              placeholder="Search by item name, reference ID (e.g. FND-2026-...), brand, or location..."
              value={filters.keyword}
              onChange={(e) => setFilters({ ...filters, keyword: e.target.value })}
            />
          </div>

          <select
            className="input-field md:w-44"
            value={filters.itemType}
            onChange={(e) => setFilters({ ...filters, itemType: e.target.value })}
          >
            <option value="">All Types</option>
            <option value="LOST">Lost Items</option>
            <option value="FOUND">Found Items</option>
          </select>

          <select
            className="input-field md:w-48"
            value={filters.category}
            onChange={(e) => setFilters({ ...filters, category: e.target.value })}
          >
            <option value="">All Categories</option>
            {ITEM_CATEGORIES.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>

          <button type="submit" className="btn-primary shrink-0">
            <Search className="h-4 w-4" />
            Search
          </button>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
          <button
            type="button"
            onClick={() => setShowAdvanced(!showAdvanced)}
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-indigo-600 hover:text-indigo-700"
          >
            <Filter className="h-3.5 w-3.5" />
            {showAdvanced ? 'Hide Advanced Filters' : 'Show Advanced Filters'}
          </button>

          <div className="flex items-center gap-2">
            <select
              className="rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-xs text-slate-700"
              value={`${filters.sortBy}:${filters.sortDir}`}
              onChange={(e) => {
                const [sortBy, sortDir] = e.target.value.split(':');
                const updated = { ...filters, sortBy, sortDir };
                setFilters(updated);
                setPage(0);
                fetchItems(updated, 0);
              }}
            >
              <option value="createdAt:desc">Newest Reported</option>
              <option value="createdAt:asc">Oldest Reported</option>
              <option value="eventDate:desc">Recent Event Date</option>
              <option value="itemName:asc">Item Name (A-Z)</option>
            </select>
            <button type="button" onClick={handleReset} className="btn-secondary py-1.5 px-3 text-xs">
              <RotateCcw className="h-3.5 w-3.5" />
              Reset
            </button>
          </div>
        </div>

        {showAdvanced && (
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 border-t border-slate-100 pt-4">
            <div>
              <label className="label-text">Location</label>
              <input
                type="text"
                className="input-field"
                placeholder="Building, room, or area"
                value={filters.location}
                onChange={(e) => setFilters({ ...filters, location: e.target.value })}
              />
            </div>
            <div>
              <label className="label-text">Color</label>
              <input
                type="text"
                className="input-field"
                placeholder="e.g., Black, Navy"
                value={filters.color}
                onChange={(e) => setFilters({ ...filters, color: e.target.value })}
              />
            </div>
            <div>
              <label className="label-text">Brand</label>
              <input
                type="text"
                className="input-field"
                placeholder="e.g., Apple, Sony"
                value={filters.brand}
                onChange={(e) => setFilters({ ...filters, brand: e.target.value })}
              />
            </div>
            <div>
              <label className="label-text">Status</label>
              <select
                className="input-field"
                value={filters.status}
                onChange={(e) => setFilters({ ...filters, status: e.target.value })}
              >
                <option value="">All Statuses</option>
                {ITEM_STATUSES.map((st) => (
                  <option key={st} value={st}>
                    {st.replaceAll('_', ' ')}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="label-text">Date From</label>
              <input
                type="date"
                className="input-field"
                value={filters.startDate}
                onChange={(e) => setFilters({ ...filters, startDate: e.target.value })}
              />
            </div>
            <div>
              <label className="label-text">Date To</label>
              <input
                type="date"
                className="input-field"
                value={filters.endDate}
                onChange={(e) => setFilters({ ...filters, endDate: e.target.value })}
              />
            </div>
          </div>
        )}
      </form>

      {/* Results */}
      {loading ? (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {[1, 2, 3, 4, 5, 6].map((n) => (
            <div key={n} className="card h-80 animate-pulse bg-slate-100" />
          ))}
        </div>
      ) : data.content?.length > 0 ? (
        <>
          <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {data.content.map((item) => (
              <ItemCard key={item.id} item={item} />
            ))}
          </div>
          <Pagination
            page={page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onPageChange={(next) => setPage(next)}
          />
        </>
      ) : (
        <div className="card p-12 text-center">
          <PackageSearch className="mx-auto h-12 w-12 text-slate-300" />
          <h3 className="mt-4 text-base font-semibold text-slate-900">No matching items found</h3>
          <p className="mt-1 text-sm text-slate-500">
            Try broadening your search keywords or resetting some filters.
          </p>
          <button type="button" onClick={handleReset} className="btn-secondary mt-5">
            Clear All Filters
          </button>
        </div>
      )}
    </div>
  );

  // If browsing publicly without login, wrap in clean public shell
  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-slate-50">
        <header className="border-b border-slate-200 bg-white sticky top-0 z-30">
          <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
            <Link to="/" className="flex items-center gap-2.5">
              <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-navy-900 text-sm font-bold text-white">
                LF
              </div>
              <span className="text-base font-bold text-navy-900">Smart Lost &amp; Found</span>
            </Link>
            <div className="flex items-center gap-3">
              <Link to="/login" className="btn-secondary">
                Sign In
              </Link>
              <Link to="/register" className="btn-primary">
                Register
              </Link>
            </div>
          </div>
        </header>
        <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">{content}</div>
      </div>
    );
  }

  return content;
}
