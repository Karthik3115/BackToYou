import { useCallback, useEffect, useState } from 'react';
import { CheckCircle2, Lock, XCircle } from 'lucide-react';
import { adminApi } from '../api/services';
import { extractErrorMessage, getFileUrl } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import Pagination from '../components/Pagination';
import ConfirmDialog from '../components/ConfirmDialog';

export default function AdminClaimsPage() {
  const toast = useToast();
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);

  const [reviewDialog, setReviewDialog] = useState({ open: false, action: null, claim: null });
  const [remarks, setRemarks] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadClaims = useCallback(async (status, targetPage) => {
    setLoading(true);
    try {
      const res = await adminApi.getClaims({
        status: status || undefined,
        page: targetPage,
        size: 10,
      });
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load claims'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadClaims(statusFilter, page);
  }, [loadClaims, statusFilter, page]);

  const openDialog = (action, claim) => {
    setRemarks('');
    setReviewDialog({ open: true, action, claim });
  };

  const handleConfirmReview = async () => {
    const { action, claim } = reviewDialog;
    if (!claim) return;
    setSubmitting(true);
    try {
      if (action === 'approve') {
        await adminApi.approveClaim(claim.id, remarks || 'Ownership verified and approved.');
        toast.success(`Claim ${claim.claimReferenceId} approved!`);
      } else {
        await adminApi.rejectClaim(
          claim.id,
          remarks || 'Ownership details could not be verified.'
        );
        toast.info(`Claim ${claim.claimReferenceId} rejected.`);
      }
      setReviewDialog({ open: false, action: null, claim: null });
      loadClaims(statusFilter, page);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Unable to process claim decision'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Ownership Claim Verification</h1>
          <p className="text-sm text-slate-500">
            Compare claimant proof against protected item verification records before approving.
          </p>
        </div>

        <select
          className="input-field sm:w-48"
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="">All Claim Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="FORWARDED">Forwarded by Mod</option>
          <option value="APPROVED">Approved</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      <div className="space-y-4">
        {loading ? (
          <div className="card p-8 text-center text-sm text-slate-500">Loading claims...</div>
        ) : data.content?.length > 0 ? (
          data.content.map((claim) => {
            const proofUrl = getFileUrl(claim.supportingDocumentPath);
            const canDecide = claim.status === 'PENDING' || claim.status === 'FORWARDED';

            return (
              <div key={claim.id} className="card p-6 space-y-4">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="font-mono text-xs font-bold text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded">
                        {claim.claimReferenceId}
                      </span>
                      <StatusBadge value={claim.status} />
                      <StatusBadge value={claim.itemStatus} />
                    </div>
                    <h3 className="mt-2 text-lg font-semibold text-slate-900">
                      {claim.itemName} ({claim.itemReferenceId})
                    </h3>
                    <p className="text-xs text-slate-500">
                      Claimant: <strong>{claim.claimantName}</strong> ({claim.claimantEmail}) &bull;
                      Contact: {claim.contactDetails}
                    </p>
                  </div>

                  {canDecide && (
                    <div className="flex items-center gap-2">
                      <button
                        type="button"
                        onClick={() => openDialog('approve', claim)}
                        className="btn-primary py-2 px-3 text-xs"
                      >
                        <CheckCircle2 className="h-4 w-4" />
                        Approve Claim
                      </button>
                      <button
                        type="button"
                        onClick={() => openDialog('reject', claim)}
                        className="btn-danger py-2 px-3 text-xs"
                      >
                        <XCircle className="h-4 w-4" />
                        Reject Claim
                      </button>
                    </div>
                  )}
                </div>

                {/* Side-by-side verification */}
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                  <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 space-y-2 text-sm">
                    <p className="text-xs font-bold uppercase tracking-wider text-slate-500">
                      Claimant Submission
                    </p>
                    <p>
                      <strong>Ownership Reason:</strong> {claim.ownershipReason}
                    </p>
                    <p>
                      <strong>Identifying Details:</strong> {claim.identifyingDetails}
                    </p>
                    {claim.approximatePurchaseDate && (
                      <p>
                        <strong>Approx. Purchase Date:</strong> {claim.approximatePurchaseDate}
                      </p>
                    )}
                    {proofUrl && (
                      <div className="pt-2">
                        <p className="text-xs font-semibold text-slate-500 mb-1">Supporting Proof:</p>
                        <a href={proofUrl} target="_blank" rel="noreferrer">
                          <img
                            src={proofUrl}
                            alt="Claim proof"
                            className="h-28 w-40 object-cover rounded-lg border border-slate-200"
                          />
                        </a>
                      </div>
                    )}
                  </div>

                  <div className="rounded-xl border border-amber-200 bg-amber-50/70 p-4 space-y-2 text-sm">
                    <p className="text-xs font-bold uppercase tracking-wider text-amber-900 flex items-center gap-1.5">
                      <Lock className="h-3.5 w-3.5" />
                      Private Item Verification Record
                    </p>
                    <p className="text-amber-950">
                      {claim.itemSensitiveDetails ||
                        'No private identifying details recorded on item report.'}
                    </p>
                    {claim.moderatorRemarks && (
                      <div className="mt-2 border-t border-amber-200 pt-2 text-xs text-amber-900">
                        <strong>Moderator Note ({claim.forwardedByName}):</strong>{' '}
                        {claim.moderatorRemarks}
                      </div>
                    )}
                    {claim.reviewRemarks && (
                      <div className="mt-2 border-t border-amber-200 pt-2 text-xs text-slate-700">
                        <strong>Decision Remarks ({claim.reviewedByName}):</strong>{' '}
                        {claim.reviewRemarks}
                      </div>
                    )}
                  </div>
                </div>
              </div>
            );
          })
        ) : (
          <div className="card p-12 text-center text-sm text-slate-500">
            No claims matched the selected filter.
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
        open={reviewDialog.open}
        variant={reviewDialog.action === 'approve' ? 'primary' : 'danger'}
        title={
          reviewDialog.action === 'approve'
            ? 'Approve Ownership Claim'
            : 'Reject Ownership Claim'
        }
        message={
          reviewDialog.action === 'approve'
            ? `Approve claim ${reviewDialog.claim?.claimReferenceId} for ${reviewDialog.claim?.claimantName}? Competing pending claims will be rejected and recovery handover will be initiated.`
            : `Reject claim ${reviewDialog.claim?.claimReferenceId}? Please provide clear verification remarks.`
        }
        confirmLabel={reviewDialog.action === 'approve' ? 'Approve Claim' : 'Reject Claim'}
        loading={submitting}
        onConfirm={handleConfirmReview}
        onCancel={() => setReviewDialog({ open: false, action: null, claim: null })}
      >
        <div>
          <label className="label-text">Verification Remarks</label>
          <textarea
            rows={3}
            className="input-field"
            placeholder="Record verification findings for the audit log..."
            value={remarks}
            onChange={(e) => setRemarks(e.target.value)}
          />
        </div>
      </ConfirmDialog>
    </div>
  );
}
