import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { FileCheck, Search, Upload } from 'lucide-react';
import { claimApi, itemApi } from '../api/services';
import { extractErrorMessage } from '../api/axiosClient';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';

export default function SubmitClaimPage() {
  const { referenceId } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [lookupRef, setLookupRef] = useState(referenceId || '');
  const [matchedItem, setMatchedItem] = useState(null);
  const [lookingUp, setLookingUp] = useState(false);

  const [form, setForm] = useState({
    itemReferenceId: referenceId || '',
    ownershipReason: '',
    approximatePurchaseDate: '',
    identifyingDetails: '',
    contactDetails: '',
  });
  const [documentFile, setDocumentFile] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const lookupItem = async (ref) => {
    if (!ref?.trim()) return;
    setLookingUp(true);
    try {
      const res = await itemApi.getByReferenceId(ref.trim());
      setMatchedItem(res.data?.data);
      setForm((prev) => ({ ...prev, itemReferenceId: res.data?.data?.referenceId || ref.trim() }));
    } catch (err) {
      setMatchedItem(null);
      toast.error(extractErrorMessage(err, 'Item reference ID not found'));
    } finally {
      setLookingUp(false);
    }
  };

  useEffect(() => {
    if (referenceId) {
      lookupItem(referenceId);
    }
  }, [referenceId]); // eslint-disable-line react-hooks/exhaustive-deps

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const payload = {
        ...form,
        approximatePurchaseDate: form.approximatePurchaseDate || null,
      };
      const res = await claimApi.submitClaim(payload, documentFile);
      toast.success(`Claim submitted! Reference: ${res.data?.data?.claimReferenceId}`);
      navigate('/my-claims');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to submit ownership claim'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600">
          <FileCheck className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Submit Ownership Claim</h1>
          <p className="text-sm text-slate-500">
            Provide verifiable ownership details. Claims are reviewed manually by administrators.
          </p>
        </div>
      </div>

      {/* Reference Lookup */}
      <div className="card p-5">
        <label className="label-text">Found Item Reference ID *</label>
        <div className="flex gap-2">
          <input
            type="text"
            className="input-field font-mono uppercase"
            placeholder="e.g., FND-2026-2001"
            value={lookupRef}
            onChange={(e) => {
              setLookupRef(e.target.value);
              setForm((prev) => ({ ...prev, itemReferenceId: e.target.value }));
            }}
          />
          <button
            type="button"
            onClick={() => lookupItem(lookupRef)}
            disabled={lookingUp || !lookupRef.trim()}
            className="btn-secondary shrink-0"
          >
            <Search className="h-4 w-4" />
            {lookingUp ? 'Checking...' : 'Verify Ref ID'}
          </button>
        </div>

        {matchedItem && (
          <div className="mt-4 rounded-xl border border-slate-200 bg-slate-50 p-4 flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="text-sm font-semibold text-slate-900">{matchedItem.itemName}</p>
              <p className="text-xs text-slate-500">
                {matchedItem.category} &bull; {matchedItem.location} &bull; Found on{' '}
                {matchedItem.eventDate}
              </p>
            </div>
            <div className="flex items-center gap-2">
              <StatusBadge value={matchedItem.itemType} />
              <StatusBadge value={matchedItem.status} />
            </div>
          </div>
        )}
      </div>

      {/* Claim Form */}
      <form onSubmit={handleSubmit} className="card p-6 sm:p-8 space-y-5">
        <div>
          <label className="label-text">Why does this item belong to you? * (min 10 chars)</label>
          <textarea
            required
            minLength={10}
            maxLength={2500}
            rows={3}
            className="input-field"
            placeholder="Explain where and when you misplaced the item..."
            value={form.ownershipReason}
            onChange={(e) => setForm({ ...form, ownershipReason: e.target.value })}
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">Approximate Purchase Date</label>
            <input
              type="date"
              max={new Date().toISOString().split('T')[0]}
              className="input-field"
              value={form.approximatePurchaseDate}
              onChange={(e) => setForm({ ...form, approximatePurchaseDate: e.target.value })}
            />
          </div>

          <div>
            <label className="label-text">Contact Details *</label>
            <input
              type="text"
              required
              maxLength={160}
              className="input-field"
              placeholder="Phone number or campus email"
              value={form.contactDetails}
              onChange={(e) => setForm({ ...form, contactDetails: e.target.value })}
            />
          </div>
        </div>

        <div>
          <label className="label-text">
            Unique Identifying Characteristics * (Serial number, contents, hidden marks)
          </label>
          <textarea
            required
            minLength={5}
            maxLength={2500}
            rows={3}
            className="input-field"
            placeholder="Describe hidden marks, stickers, serial numbers, wallpaper, or items inside..."
            value={form.identifyingDetails}
            onChange={(e) => setForm({ ...form, identifyingDetails: e.target.value })}
          />
        </div>

        <div>
          <label className="label-text">
            Supporting Proof Image (Receipt photo, device box, or ownership proof - JPG/PNG/WEBP)
          </label>
          <div className="flex items-center gap-3">
            <label className="btn-secondary cursor-pointer">
              <Upload className="h-4 w-4" />
              {documentFile ? 'Change Proof File' : 'Upload Proof Image'}
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                onChange={(e) => setDocumentFile(e.target.files?.[0] || null)}
                className="sr-only"
              />
            </label>
            {documentFile && (
              <span className="text-xs font-medium text-slate-600">{documentFile.name}</span>
            )}
          </div>
        </div>

        <div className="flex justify-end pt-2">
          <button type="submit" disabled={submitting} className="btn-primary px-6">
            {submitting ? 'Submitting Claim...' : 'Submit Claim for Verification'}
          </button>
        </div>
      </form>
    </div>
  );
}
