import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ClipboardList, Eye, PackagePlus, ShieldAlert, Trash2 } from 'lucide-react';
import { itemApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import Pagination from '../components/Pagination';
import ConfirmDialog from '../components/ConfirmDialog';

export default function MyReportsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadReports = useCallback(async (targetPage) => {
    setLoading(true);
    try {
      const res = await itemApi.getMyReports({ page: targetPage, size: 10 });
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load your reports'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadReports(page);
  }, [loadReports, page]);

  const handleConfirmDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await itemApi.deleteItem(deleteTarget.id);
      toast.success(`Report ${deleteTarget.referenceId} withdrawn`);
      setDeleteTarget(null);
      loadReports(page);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Unable to withdraw report'));
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Reported Items</h1>
          <p className="text-sm text-slate-500">
            Manage the lost and found item reports you have submitted.
          </p>
        </div>
        <div className="flex gap-2">
          <Link to="/report-lost" className="btn-secondary">
            <ShieldAlert className="h-4 w-4" />
            Report Lost
          </Link>
          <Link to="/report-found" className="btn-primary">
            <PackagePlus className="h-4 w-4" />
            Register Found
          </Link>
        </div>
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <div className="p-8 text-center text-sm text-slate-500">Loading your reports...</div>
        ) : data.content?.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="px-5 py-3.5">Ref ID</th>
                  <th className="px-5 py-3.5">Item</th>
                  <th className="px-5 py-3.5">Type</th>
                  <th className="px-5 py-3.5">Location &amp; Date</th>
                  <th className="px-5 py-3.5">Status</th>
                  <th className="px-5 py-3.5">Moderation</th>
                  <th className="px-5 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {data.content.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/70">
                    <td className="px-5 py-3.5 font-mono text-xs font-bold text-indigo-700">
                      {item.referenceId}
                    </td>
                    <td className="px-5 py-3.5">
                      <p className="font-semibold text-slate-900">{item.itemName}</p>
                      <p className="text-xs text-slate-500">{item.category}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <StatusBadge value={item.itemType} />
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">
                      <p>{item.location}</p>
                      <p className="text-xs text-slate-400">{item.eventDate}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <StatusBadge value={item.status} />
                    </td>
                    <td className="px-5 py-3.5">
                      <StatusBadge value={item.moderationStatus} />
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <div className="inline-flex items-center gap-2">
                        <Link
                          to={`/items/${item.id}`}
                          className="rounded-lg border border-slate-200 px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 inline-flex items-center gap-1"
                        >
                          <Eye className="h-3.5 w-3.5" />
                          View / Edit
                        </Link>
                        <button
                          type="button"
                          onClick={() => setDeleteTarget(item)}
                          className="rounded-lg border border-rose-200 px-2.5 py-1.5 text-xs font-medium text-rose-600 hover:bg-rose-50 inline-flex items-center gap-1"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                          Withdraw
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="p-12 text-center">
            <ClipboardList className="mx-auto h-10 w-10 text-slate-300" />
            <p className="mt-3 text-sm font-semibold text-slate-900">No reports submitted yet</p>
            <p className="mt-1 text-xs text-slate-500">
              Start by reporting a lost item or registering a found item.
            </p>
          </div>
        )}
      </div>

      <Pagination
        page={page}
        totalPages={data.totalPages}
        totalElements={data.totalElements}
        onPageChange={setPage}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Withdraw Item Report"
        message={`Are you sure you want to withdraw ${deleteTarget?.referenceId} (${deleteTarget?.itemName})?`}
        confirmLabel="Withdraw"
        loading={deleting}
        onConfirm={handleConfirmDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
