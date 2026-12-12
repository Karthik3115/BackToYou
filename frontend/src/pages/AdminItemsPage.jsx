import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, Trash2 } from 'lucide-react';
import { adminApi, itemApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import { ITEM_STATUSES } from '../utils/constants';
import StatusBadge from '../components/StatusBadge';
import Pagination from '../components/Pagination';
import ConfirmDialog from '../components/ConfirmDialog';

export default function AdminItemsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadItems = useCallback(async (targetPage) => {
    setLoading(true);
    try {
      const res = await adminApi.getItems({ page: targetPage, size: 15 });
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load items'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadItems(page);
  }, [loadItems, page]);

  const handleStatusChange = async (itemId, newStatus) => {
    try {
      await adminApi.updateItemStatus(itemId, newStatus);
      toast.success('Item status updated');
      loadItems(page);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await itemApi.deleteItem(deleteTarget.id);
      toast.success(`Item ${deleteTarget.referenceId} deleted`);
      setDeleteTarget(null);
      loadItems(page);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Admin Item Management</h1>
        <p className="text-sm text-slate-500">
          View all lost and found reports, update lifecycle statuses, and manage inventory.
        </p>
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <div className="p-8 text-center text-sm text-slate-500">Loading items...</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50 text-left text-xs font-semibold uppercase text-slate-500">
                <tr>
                  <th className="px-4 py-3.5">Ref ID</th>
                  <th className="px-4 py-3.5">Item</th>
                  <th className="px-4 py-3.5">Type</th>
                  <th className="px-4 py-3.5">Reporter</th>
                  <th className="px-4 py-3.5">Status</th>
                  <th className="px-4 py-3.5">Moderation</th>
                  <th className="px-4 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {data.content.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/60">
                    <td className="px-4 py-3 font-mono text-xs font-bold text-indigo-700">
                      {item.referenceId}
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-semibold text-slate-900">{item.itemName}</p>
                      <p className="text-xs text-slate-500">
                        {item.category} &bull; {item.location}
                      </p>
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge value={item.itemType} />
                    </td>
                    <td className="px-4 py-3 text-slate-600">{item.reportedByName}</td>
                    <td className="px-4 py-3">
                      <select
                        value={item.status}
                        onChange={(e) => handleStatusChange(item.id, e.target.value)}
                        className="rounded-lg border border-slate-300 bg-white px-2 py-1 text-xs font-medium"
                      >
                        {ITEM_STATUSES.map((st) => (
                          <option key={st} value={st}>
                            {st}
                          </option>
                        ))}
                      </select>
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge value={item.moderationStatus} />
                    </td>
                    <td className="px-4 py-3 text-right">
                      <div className="inline-flex items-center gap-2">
                        <Link
                          to={`/items/${item.id}`}
                          className="rounded-lg border border-slate-200 px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100 inline-flex items-center gap-1"
                        >
                          <Eye className="h-3.5 w-3.5" />
                          Inspect
                        </Link>
                        <button
                          type="button"
                          onClick={() => setDeleteTarget(item)}
                          className="rounded-lg border border-rose-200 px-2.5 py-1.5 text-xs font-medium text-rose-600 hover:bg-rose-50 inline-flex items-center gap-1"
                        >
                          <Trash2 className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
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
        title="Delete Item Report"
        message={`Permanently delete ${deleteTarget?.referenceId} (${deleteTarget?.itemName})?`}
        confirmLabel="Delete"
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
