import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckSquare, FileSearch } from 'lucide-react';
import { claimApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import Pagination from '../components/Pagination';

export default function MyClaimsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const loadClaims = useCallback(async (targetPage) => {
    setLoading(true);
    try {
      const res = await claimApi.getMyClaims({ page: targetPage, size: 10 });
      setData(res.data?.data || { content: [], totalPages: 0, totalElements: 0 });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load your claims'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadClaims(page);
  }, [loadClaims, page]);

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Ownership Claims</h1>
          <p className="text-sm text-slate-500">
            Track verification progress and administrator review remarks for your claims.
          </p>
        </div>
        <Link to="/submit-claim" className="btn-primary">
          <FileSearch className="h-4 w-4" />
          New Claim
        </Link>
      </div>

      <div className="space-y-4">
        {loading ? (
          <div className="card p-8 text-center text-sm text-slate-500">Loading your claims...</div>
        ) : data.content?.length > 0 ? (
          data.content.map((claim) => (
            <div key={claim.id} className="card p-5 space-y-3">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs font-bold text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded">
                      {claim.claimReferenceId}
                    </span>
                    <StatusBadge value={claim.status} />
                  </div>
                  <h3 className="mt-2 text-base font-semibold text-slate-900">
                    <Link to={`/items/${claim.itemId}`} className="hover:text-indigo-700">
                      {claim.itemName} ({claim.itemReferenceId})
                    </Link>
                  </h3>
                  <p className="text-xs text-slate-500">
                    {claim.itemCategory} &bull; {claim.itemLocation} &bull; Submitted{' '}
                    {new Date(claim.createdAt).toLocaleString()}
                  </p>
                </div>

                {claim.status === 'APPROVED' && (
                  <Link to="/recoveries" className="btn-primary text-xs py-2 px-3">
                    Track Recovery &rarr;
                  </Link>
                )}
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm bg-slate-50 rounded-lg p-3.5 border border-slate-100">
                <div>
                  <p className="text-xs font-semibold text-slate-500 uppercase">Ownership Reason</p>
                  <p className="mt-1 text-slate-700">{claim.ownershipReason}</p>
                </div>
                <div>
                  <p className="text-xs font-semibold text-slate-500 uppercase">Identifying Details</p>
                  <p className="mt-1 text-slate-700">{claim.identifyingDetails}</p>
                </div>
              </div>

              {claim.reviewRemarks && (
                <div className="rounded-lg border border-slate-200 bg-white px-3.5 py-2.5 text-sm">
                  <span className="font-semibold text-slate-800">Admin Review Remarks: </span>
                  <span className="text-slate-600">{claim.reviewRemarks}</span>
                  {claim.reviewedByName && (
                    <span className="text-xs text-slate-400 ml-2">
                      (Reviewed by {claim.reviewedByName})
                    </span>
                  )}
                </div>
              )}
            </div>
          ))
        ) : (
          <div className="card p-12 text-center">
            <CheckSquare className="mx-auto h-10 w-10 text-slate-300" />
            <p className="mt-3 text-sm font-semibold text-slate-900">No ownership claims submitted</p>
            <p className="mt-1 text-xs text-slate-500">
              Browse found items to locate your property and submit a verified claim.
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
    </div>
  );
}
