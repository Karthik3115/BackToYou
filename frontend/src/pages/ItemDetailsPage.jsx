import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Calendar,
  Edit3,
  FileCheck,
  Lock,
  MapPin,
  Package,
  Palette,
  Tag,
  Trash2,
  User,
} from 'lucide-react';
import { itemApi } from '../api/services';
import { extractErrorMessage, getFileUrl } from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import ItemForm from '../components/ItemForm';
import ConfirmDialog from '../components/ConfirmDialog';

export default function ItemDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated, isAdmin } = useAuth();
  const toast = useToast();

  const [item, setItem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    setLoading(true);
    itemApi
      .getById(id)
      .then((res) => setItem(res.data?.data))
      .catch((err) => {
        toast.error(extractErrorMessage(err, 'Item not found'));
        navigate('/browse');
      })
      .finally(() => setLoading(false));
  }, [id, navigate, toast]);

  if (loading) {
    return <div className="card h-96 animate-pulse bg-slate-100 max-w-4xl mx-auto" />;
  }

  if (!item) return null;

  const isOwner = user && item.reportedById === user.id;
  const canModify = isOwner || isAdmin;
  const canClaim =
    item.itemType === 'FOUND' &&
    !isOwner &&
    ['FOUND', 'CLAIM_PENDING', 'CLAIM_REJECTED'].includes(item.status);
  const imageUrl = getFileUrl(item.imagePath);

  const handleUpdate = async (formData, imageFile) => {
    setSaving(true);
    try {
      const res = await itemApi.updateItem(item.id, formData, imageFile);
      setItem(res.data?.data);
      setEditing(false);
      toast.success('Item report updated successfully');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to update item'));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    setDeleting(true);
    try {
      await itemApi.deleteItem(item.id);
      toast.success('Item report withdrawn successfully');
      navigate('/my-reports');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to delete item'));
    } finally {
      setDeleting(false);
      setConfirmDelete(false);
    }
  };

  const pageBody = (
    <div className="max-w-4xl mx-auto space-y-6">
      <div className="flex items-center justify-between gap-4">
        <button
          type="button"
          onClick={() => navigate(-1)}
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-slate-900"
        >
          <ArrowLeft className="h-4 w-4" />
          Back
        </button>

        {canModify && !editing && (
          <div className="flex items-center gap-2">
            <button type="button" onClick={() => setEditing(true)} className="btn-secondary">
              <Edit3 className="h-4 w-4" />
              Edit Report
            </button>
            <button type="button" onClick={() => setConfirmDelete(true)} className="btn-danger">
              <Trash2 className="h-4 w-4" />
              Withdraw
            </button>
          </div>
        )}
      </div>

      {editing ? (
        <div className="card p-6 sm:p-8">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-xl font-bold text-slate-900">Edit Report ({item.referenceId})</h2>
            <button type="button" onClick={() => setEditing(false)} className="btn-secondary">
              Cancel
            </button>
          </div>
          <ItemForm
            mode={item.itemType}
            initialValues={item}
            submitLabel="Save Changes"
            submitting={saving}
            onSubmit={handleUpdate}
          />
        </div>
      ) : (
        <div className="card overflow-hidden">
          <div className="grid grid-cols-1 md:grid-cols-5">
            <div className="md:col-span-2 bg-slate-100 min-h-64 flex items-center justify-center">
              {imageUrl ? (
                <img src={imageUrl} alt={item.itemName} className="h-full w-full object-cover" />
              ) : (
                <div className="flex flex-col items-center text-slate-400 p-8">
                  <Package className="h-14 w-14 mb-2 opacity-50" />
                  <span className="text-xs font-medium">No photo uploaded</span>
                </div>
              )}
            </div>

            <div className="md:col-span-3 p-6 sm:p-8 space-y-5">
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded-md bg-slate-100 px-2.5 py-1 font-mono text-xs font-bold text-indigo-700">
                  {item.referenceId}
                </span>
                <StatusBadge value={item.itemType} />
                <StatusBadge value={item.status} />
                <StatusBadge value={item.moderationStatus} />
              </div>

              <div>
                <h1 className="text-2xl font-bold text-slate-900">{item.itemName}</h1>
                <p className="mt-2 text-sm text-slate-600 leading-relaxed">{item.description}</p>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm text-slate-700 pt-2">
                <div className="flex items-center gap-2">
                  <Tag className="h-4 w-4 text-slate-400" />
                  <span>
                    <strong className="font-medium">Category:</strong> {item.category}
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <MapPin className="h-4 w-4 text-slate-400" />
                  <span>
                    <strong className="font-medium">Location:</strong> {item.location}
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <Calendar className="h-4 w-4 text-slate-400" />
                  <span>
                    <strong className="font-medium">Date:</strong> {item.eventDate}
                  </span>
                </div>
                <div className="flex items-center gap-2">
                  <User className="h-4 w-4 text-slate-400" />
                  <span>
                    <strong className="font-medium">Reported by:</strong> {item.reportedByName}
                  </span>
                </div>
                {item.brand && (
                  <div className="flex items-center gap-2">
                    <Package className="h-4 w-4 text-slate-400" />
                    <span>
                      <strong className="font-medium">Brand:</strong> {item.brand}
                    </span>
                  </div>
                )}
                {item.color && (
                  <div className="flex items-center gap-2">
                    <Palette className="h-4 w-4 text-slate-400" />
                    <span>
                      <strong className="font-medium">Color:</strong> {item.color}
                    </span>
                  </div>
                )}
              </div>

              {/* Sensitive details only visible to owner/admin/moderator */}
              {(item.sensitiveDetails || item.storageLocation || item.contactInfo) && (
                <div className="rounded-xl border border-amber-200 bg-amber-50 p-4 space-y-1.5 text-sm">
                  <p className="font-semibold text-amber-900 flex items-center gap-1.5">
                    <Lock className="h-4 w-4" />
                    Protected Verification Information
                  </p>
                  {item.sensitiveDetails && (
                    <p className="text-amber-900">
                      <strong>Identifying Details:</strong> {item.sensitiveDetails}
                    </p>
                  )}
                  {item.storageLocation && (
                    <p className="text-amber-900">
                      <strong>Storage / Handover Desk:</strong> {item.storageLocation}
                    </p>
                  )}
                  {item.contactInfo && (
                    <p className="text-amber-900">
                      <strong>Contact:</strong> {item.contactInfo}
                    </p>
                  )}
                </div>
              )}

              {/* Claim CTA */}
              {canClaim && (
                <div className="pt-3 border-t border-slate-100 flex flex-wrap items-center justify-between gap-3">
                  <p className="text-xs text-slate-500">
                    Think this item belongs to you? Submit an ownership verification claim.
                  </p>
                  <Link
                    to={
                      isAuthenticated
                        ? `/submit-claim/${encodeURIComponent(item.referenceId)}`
                        : '/login'
                    }
                    className="btn-primary"
                  >
                    <FileCheck className="h-4 w-4" />
                    {isAuthenticated ? 'Claim This Item' : 'Sign In to Claim'}
                  </Link>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={confirmDelete}
        title="Withdraw Item Report"
        message={`Are you sure you want to withdraw report ${item.referenceId} (${item.itemName})? This action cannot be undone.`}
        confirmLabel="Withdraw Report"
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setConfirmDelete(false)}
      />
    </div>
  );

  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-slate-50">
        <header className="border-b border-slate-200 bg-white">
          <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
            <Link to="/" className="text-base font-bold text-navy-900">
              Smart Lost &amp; Found
            </Link>
            <div className="flex gap-2">
              <Link to="/login" className="btn-secondary">
                Sign In
              </Link>
              <Link to="/register" className="btn-primary">
                Register
              </Link>
            </div>
          </div>
        </header>
        <div className="p-4 sm:p-8">{pageBody}</div>
      </div>
    );
  }

  return pageBody;
}
