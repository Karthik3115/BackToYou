import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, PackageCheck } from 'lucide-react';
import { adminApi, recoveryApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import Pagination from '../components/Pagination';
import ConfirmDialog from '../components/ConfirmDialog';

export default function RecoveryTrackingPage() {
  const { isAdmin } = useAuth();
  const toast = useToast();

  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [viewScope, setViewScope] = useState(isAdmin ? 'all' : 'mine');

  const [dialogState, setDialogState] = useState({ open: false, action: null, recovery: null });
  const [detailsNote, setDetailsNote] = useState('');
  const [processing, setProcessing] = useState(false);

  const loadRecoveries = useCallback(async (targetPage, scope) => {
    setLoading(true);
    try {
      const res =
        scope === 'all' && isAdmin
          ? await adminApi.getRecoveries({ page: targetPage, size: 10 })
          : await recoveryApi.getMyRecoveries({ page: targetPage, size: 10 });
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load recovery records'));
    } finally {
      setLoading(false);
    }
  }, [isAdmin, toast]);

  useEffect(() => {
    loadRecoveries(page, viewScope);
  }, [loadRecoveries, page, viewScope]);

  const openActionDialog = (action, recovery) => {
    setDetailsNote('');
    setDialogState({ open: true, action, recovery });
  };

  const handleConfirmAction = async () => {
    const { action, recovery } = dialogState;
    if (!recovery) return;
    setProcessing(true);
    try {
      if (action === 'handover') {
        await adminApi.verifyHandover(
          recovery.itemId,
          detailsNote || 'Handover verified at desk with valid ID.'
        );
        toast.success('Handover verified and item marked as RECOVERED');
      } else if (action === 'ownerConfirm') {
        await recoveryApi.confirmCollection(recovery.itemId, {
          confirmationDetails: detailsNote || 'Item collected successfully in good condition.',
        });
        toast.success('Collection confirmed!');
      } else if (action === 'close') {
        await adminApi.closeRecovery(recovery.itemId);
        toast.success('Recovery case closed');
      }
      setDialogState({ open: false, action: null, recovery: null });
      loadRecoveries(page, viewScope);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Action failed'));
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Item Recovery Tracking</h1>
          <p className="text-sm text-slate-500">
            Monitor handover verification, collection status, and final case closure.
          </p>
        </div>

        {isAdmin && (
          <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
            <button
              type="button"
              onClick={() => {
                setViewScope('all');
                setPage(0);
              }}
              className={`rounded-md px-3 py-1.5 text-xs font-semibold ${
                viewScope === 'all' ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              All Facility Recoveries
            </button>
            <button
              type="button"
              onClick={() => {
                setViewScope('mine');
                setPage(0);
              }}
              className={`rounded-md px-3 py-1.5 text-xs font-semibold ${
                viewScope === 'mine' ? 'bg-indigo-600 text-white' : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              My Recoveries
            </button>
          </div>
        )}
      </div>

      <div className="space-y-4">
        {loading ? (
          <div className="card p-8 text-center text-sm text-slate-500">Loading recovery records...</div>
        ) : data.content?.length > 0 ? (
          data.content.map((rec) => (
            <div key={rec.id} className="card p-5 space-y-4">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-mono text-xs font-bold text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded">
                      {rec.itemReferenceId}
                    </span>
                    <StatusBadge value={rec.itemStatus} />
                    <StatusBadge value={rec.recoveryStatus} />
                  </div>
                  <h3 className="mt-2 text-base font-semibold text-slate-900">
                    <Link to={`/items/${rec.itemId}`} className="hover:text-indigo-700">
                      {rec.itemName}
                    </Link>
                  </h3>
                  <p className="text-xs text-slate-500">
                    Claimant: {rec.claimantName} ({rec.claimantEmail}) &bull; Last Updated:{' '}
                    {new Date(rec.updatedAt).toLocaleString()}
                  </p>
                </div>

                <div className="flex flex-wrap gap-2">
                  {isAdmin && rec.recoveryStatus === 'AWAITING_HANDOVER' && (
                    <button
                      type="button"
                      onClick={() => openActionDialog('handover', rec)}
                      className="btn-primary text-xs py-2 px-3"
                    >
                      Verify Handover (Mark Recovered)
                    </button>
                  )}
                  {!rec.ownerConfirmed &&
                    (rec.recoveryStatus === 'HANDED_OVER' || rec.recoveryStatus === 'AWAITING_HANDOVER') &&
                    viewScope === 'mine' && (
                      <button
                        type="button"
                        onClick={() => openActionDialog('ownerConfirm', rec)}
                        className="btn-primary text-xs py-2 px-3"
                      >
                        <CheckCircle2 className="h-3.5 w-3.5" />
                        Confirm Collection
                      </button>
                    )}
                  {isAdmin && rec.recoveryStatus === 'CONFIRMED_BY_OWNER' && (
                    <button
                      type="button"
                      onClick={() => openActionDialog('close', rec)}
                      className="btn-secondary text-xs py-2 px-3"
                    >
                      Close Case
                    </button>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs bg-slate-50 rounded-lg p-3.5 border border-slate-100">
                <div>
                  <span className="text-slate-500 font-medium">Reported Date</span>
                  <p className="mt-0.5 font-semibold text-slate-800">
                    {rec.itemReportedAt ? new Date(rec.itemReportedAt).toLocaleDateString() : '—'}
                  </p>
                </div>
                <div>
                  <span className="text-slate-500 font-medium">Handover Verified By</span>
                  <p className="mt-0.5 font-semibold text-slate-800">
                    {rec.handedOverByName || 'Pending Desk Handover'}
                  </p>
                </div>
                <div>
                  <span className="text-slate-500 font-medium">Owner Confirmation</span>
                  <p className="mt-0.5 font-semibold text-slate-800">
                    {rec.ownerConfirmed
                      ? `Confirmed (${new Date(rec.ownerConfirmedAt).toLocaleDateString()})`
                      : 'Awaiting Owner Confirmation'}
                  </p>
                </div>
              </div>

              {rec.confirmationDetails && (
                <p className="text-sm text-slate-600">
                  <strong className="text-slate-800">Details:</strong> {rec.confirmationDetails}
                </p>
              )}
            </div>
          ))
        ) : (
          <div className="card p-12 text-center">
            <PackageCheck className="mx-auto h-10 w-10 text-slate-300" />
            <p className="mt-3 text-sm font-semibold text-slate-900">No recovery records yet</p>
            <p className="mt-1 text-xs text-slate-500">
              Approved ownership claims will appear here for handover and collection tracking.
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
        open={dialogState.open}
        variant="primary"
        title={
          dialogState.action === 'handover'
            ? 'Verify Physical Handover'
            : dialogState.action === 'ownerConfirm'
            ? 'Confirm Item Collection'
            : 'Close Recovery Case'
        }
        message={
          dialogState.action === 'handover'
            ? `Mark ${dialogState.recovery?.itemReferenceId} as handed over and RECOVERED?`
            : dialogState.action === 'ownerConfirm'
            ? `Confirm that you have collected ${dialogState.recovery?.itemName}?`
            : `Close recovery case ${dialogState.recovery?.itemReferenceId}?`
        }
        confirmLabel="Confirm"
        loading={processing}
        onConfirm={handleConfirmAction}
        onCancel={() => setDialogState({ open: false, action: null, recovery: null })}
      >
        {dialogState.action !== 'close' && (
          <div>
            <label className="label-text">Confirmation Notes (Optional)</label>
            <textarea
              rows={2}
              className="input-field"
              placeholder="ID checked, serial matched, or collection notes..."
              value={detailsNote}
              onChange={(e) => setDetailsNote(e.target.value)}
            />
          </div>
        )}
      </ConfirmDialog>
    </div>
  );
}
