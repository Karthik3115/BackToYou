import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Flag, Forward, ImageOff, ShieldCheck, Trash2 } from 'lucide-react';
import { moderatorApi } from '../api/services';
import { extractErrorMessage, getFileUrl } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';

export default function ModeratorQueuePage() {
  const toast = useToast();
  const [items, setItems] = useState([]);
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadQueue = useCallback(async () => {
    setLoading(true);
    try {
      const [itemsRes, claimsRes] = await Promise.all([
        moderatorApi.getQueue({ page: 0, size: 20 }),
        moderatorApi.getClaims({ status: 'PENDING', page: 0, size: 20 }),
      ]);
      setItems(itemsRes.data?.data?.content || []);
      setClaims(claimsRes.data?.data?.content || []);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load moderation queue'));
    } finally {
      setLoading(false);
    }
  }, [toast]);

  useEffect(() => {
    loadQueue();
  }, [loadQueue]);

  const handleItemAction = async (id, action) => {
    try {
      if (action === 'verify') {
        await moderatorApi.verifyItem(id, 'Report information verified by moderator');
        toast.success('Report verified');
      } else if (action === 'flag') {
        await moderatorApi.flagItem(id, 'Flagged for suspicious or incomplete details');
        toast.info('Report flagged');
      } else if (action === 'remove') {
        await moderatorApi.removeItem(id, 'Removed due to policy violation');
        toast.info('Report removed from public listings');
      } else if (action === 'removeImage') {
        await moderatorApi.removeImage(id);
        toast.info('Inappropriate image removed');
      }
      loadQueue();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleForwardClaim = async (claimId) => {
    try {
      await moderatorApi.forwardClaim(
        claimId,
        'Initial proof checked by moderator; forwarded to admin for final approval.'
      );
      toast.success('Claim forwarded to administrators');
      loadQueue();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  if (loading) {
    return <div className="card h-72 animate-pulse bg-slate-100" />;
  }

  return (
    <div className="space-y-8">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
          <ShieldCheck className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Moderator Review Queue</h1>
          <p className="text-sm text-slate-500">
            Verify newly submitted reports, flag suspicious content, remove unsafe images, and forward claims.
          </p>
        </div>
      </div>

      {/* Reports Queue */}
      <section className="space-y-4">
        <h2 className="text-lg font-semibold text-slate-900">
          Reports Pending Review ({items.length})
        </h2>
        {items.length > 0 ? (
          <div className="grid grid-cols-1 gap-4">
            {items.map((item) => {
              const imgUrl = getFileUrl(item.imagePath);
              return (
                <div key={item.id} className="card p-5 flex flex-col md:flex-row gap-4 justify-between">
                  <div className="flex gap-4">
                    {imgUrl && (
                      <img
                        src={imgUrl}
                        alt={item.itemName}
                        className="h-24 w-24 rounded-lg object-cover border border-slate-200 shrink-0"
                      />
                    )}
                    <div className="space-y-1">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="font-mono text-xs font-bold text-indigo-700">
                          {item.referenceId}
                        </span>
                        <StatusBadge value={item.itemType} />
                        <StatusBadge value={item.moderationStatus} />
                      </div>
                      <Link
                        to={`/items/${item.id}`}
                        className="text-base font-semibold text-slate-900 hover:text-indigo-700 block"
                      >
                        {item.itemName}
                      </Link>
                      <p className="text-sm text-slate-600">{item.description}</p>
                      <p className="text-xs text-slate-500">
                        Reported by {item.reportedByName} &bull; {item.location} &bull; {item.eventDate}
                      </p>
                    </div>
                  </div>

                  <div className="flex flex-wrap md:flex-col justify-end gap-2 shrink-0">
                    <button
                      type="button"
                      onClick={() => handleItemAction(item.id, 'verify')}
                      className="btn-primary py-1.5 px-3 text-xs"
                    >
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      Verify
                    </button>
                    <button
                      type="button"
                      onClick={() => handleItemAction(item.id, 'flag')}
                      className="btn-secondary py-1.5 px-3 text-xs"
                    >
                      <Flag className="h-3.5 w-3.5 text-amber-600" />
                      Flag
                    </button>
                    {imgUrl && (
                      <button
                        type="button"
                        onClick={() => handleItemAction(item.id, 'removeImage')}
                        className="btn-secondary py-1.5 px-3 text-xs"
                      >
                        <ImageOff className="h-3.5 w-3.5 text-rose-600" />
                        Strip Image
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => handleItemAction(item.id, 'remove')}
                      className="btn-danger py-1.5 px-3 text-xs"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      Hide Report
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          <div className="card p-8 text-center text-sm text-slate-500">
            All submitted reports have been reviewed.
          </div>
        )}
      </section>

      {/* Pending Claims to Forward */}
      <section className="space-y-4">
        <h2 className="text-lg font-semibold text-slate-900">
          Pending Claims to Forward ({claims.length})
        </h2>
        {claims.length > 0 ? (
          <div className="space-y-3">
            {claims.map((claim) => (
              <div key={claim.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs font-bold text-indigo-700">
                      {claim.claimReferenceId}
                    </span>
                    <StatusBadge value={claim.status} />
                  </div>
                  <p className="mt-1 font-semibold text-slate-900">
                    {claim.itemName} ({claim.itemReferenceId})
                  </p>
                  <p className="text-xs text-slate-500">
                    Claimant: {claim.claimantName} &bull; Proof: {claim.identifyingDetails}
                  </p>
                </div>

                <button
                  type="button"
                  onClick={() => handleForwardClaim(claim.id)}
                  className="btn-primary py-2 px-3 text-xs"
                >
                  <Forward className="h-4 w-4" />
                  Forward to Admin
                </button>
              </div>
            ))}
          </div>
        ) : (
          <div className="card p-8 text-center text-sm text-slate-500">
            No new pending claims awaiting moderator screening.
          </div>
        )}
      </section>
    </div>
  );
}
