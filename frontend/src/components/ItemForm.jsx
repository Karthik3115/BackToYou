import { useState } from 'react';
import { ImagePlus, Upload, X } from 'lucide-react';
import { ITEM_CATEGORIES } from '../utils/constants';
import { getFileUrl } from '../api/axiosClient';

const ALLOWED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
const MAX_SIZE_BYTES = 5 * 1024 * 1024;

export default function ItemForm({
  mode = 'LOST', // 'LOST' | 'FOUND'
  initialValues = null,
  submitLabel = 'Submit Report',
  submitting = false,
  onSubmit,
}) {
  const [form, setForm] = useState({
    itemName: initialValues?.itemName || '',
    category: initialValues?.category || 'Electronics',
    description: initialValues?.description || '',
    eventDate: initialValues?.eventDate || new Date().toISOString().split('T')[0],
    location: initialValues?.location || '',
    color: initialValues?.color || '',
    brand: initialValues?.brand || '',
    sensitiveDetails: initialValues?.sensitiveDetails || '',
    contactInfo: initialValues?.contactInfo || '',
    storageLocation: initialValues?.storageLocation || '',
  });
  const [imageFile, setImageFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState(
    initialValues?.imagePath ? getFileUrl(initialValues.imagePath) : null
  );
  const [fileError, setFileError] = useState('');

  const handleImageChange = (e) => {
    setFileError('');
    const file = e.target.files?.[0];
    if (!file) return;

    if (!ALLOWED_TYPES.includes(file.type)) {
      setFileError('Unsupported file format. Please upload JPG, JPEG, PNG, or WEBP.');
      return;
    }
    if (file.size > MAX_SIZE_BYTES) {
      setFileError('File size must be 5MB or less.');
      return;
    }

    setImageFile(file);
    setPreviewUrl(URL.createObjectURL(file));
  };

  const clearSelectedImage = () => {
    setImageFile(null);
    setPreviewUrl(null);
    setFileError('');
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (fileError) return;
    onSubmit(form, imageFile);
  };

  const isLost = mode === 'LOST';

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
        <div>
          <label className="label-text">Item Name *</label>
          <input
            type="text"
            required
            minLength={2}
            maxLength={160}
            className="input-field"
            placeholder={isLost ? 'e.g., MacBook Pro 14-inch' : 'e.g., Sony Wireless Headphones'}
            value={form.itemName}
            onChange={(e) => setForm({ ...form, itemName: e.target.value })}
          />
        </div>

        <div>
          <label className="label-text">Category *</label>
          <select
            className="input-field"
            value={form.category}
            onChange={(e) => setForm({ ...form, category: e.target.value })}
          >
            {ITEM_CATEGORIES.map((cat) => (
              <option key={cat} value={cat}>
                {cat}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="label-text">{isLost ? 'Date Lost *' : 'Date Found *'}</label>
          <input
            type="date"
            required
            max={new Date().toISOString().split('T')[0]}
            className="input-field"
            value={form.eventDate}
            onChange={(e) => setForm({ ...form, eventDate: e.target.value })}
          />
        </div>

        <div>
          <label className="label-text">{isLost ? 'Location Lost *' : 'Location Found *'}</label>
          <input
            type="text"
            required
            maxLength={180}
            className="input-field"
            placeholder="e.g., Engineering Block B - Room 204"
            value={form.location}
            onChange={(e) => setForm({ ...form, location: e.target.value })}
          />
        </div>

        <div>
          <label className="label-text">Color</label>
          <input
            type="text"
            maxLength={60}
            className="input-field"
            placeholder="e.g., Space Gray, Navy Blue"
            value={form.color}
            onChange={(e) => setForm({ ...form, color: e.target.value })}
          />
        </div>

        <div>
          <label className="label-text">Brand</label>
          <input
            type="text"
            maxLength={80}
            className="input-field"
            placeholder="e.g., Apple, Sony, Fossil"
            value={form.brand}
            onChange={(e) => setForm({ ...form, brand: e.target.value })}
          />
        </div>
      </div>

      <div>
        <label className="label-text">Public Description * (min 10 characters)</label>
        <textarea
          required
          minLength={10}
          maxLength={3000}
          rows={3}
          className="input-field"
          placeholder="Describe general appearance without revealing private serial numbers or verification secrets..."
          value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
        />
      </div>

      <div className="rounded-xl border border-amber-200 bg-amber-50/60 p-4 space-y-4">
        <div>
          <p className="text-sm font-semibold text-amber-900">
            Protected Verification Details (Hidden from Public Listings)
          </p>
          <p className="text-xs text-amber-800 mt-0.5">
            Only visible to you, moderators, and administrators during ownership verification.
          </p>
        </div>

        <div>
          <label className="label-text">
            {isLost ? 'Unique Identifying Details' : 'Private Identifying Marks / Contents'}
          </label>
          <textarea
            rows={2}
            maxLength={2000}
            className="input-field"
            placeholder="Serial number, engraved initials, contents inside bag, sticker locations..."
            value={form.sensitiveDetails}
            onChange={(e) => setForm({ ...form, sensitiveDetails: e.target.value })}
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">Contact Information</label>
            <input
              type="text"
              maxLength={160}
              className="input-field"
              placeholder="Phone number or campus email"
              value={form.contactInfo}
              onChange={(e) => setForm({ ...form, contactInfo: e.target.value })}
            />
          </div>

          {!isLost && (
            <div>
              <label className="label-text">Storage Location / Handover Desk</label>
              <input
                type="text"
                maxLength={180}
                className="input-field"
                placeholder="e.g., Campus Security Desk Locker A-14"
                value={form.storageLocation}
                onChange={(e) => setForm({ ...form, storageLocation: e.target.value })}
              />
            </div>
          )}
        </div>
      </div>

      {/* Image Upload */}
      <div>
        <label className="label-text">Item Photograph (JPG, JPEG, PNG, WEBP up to 5MB)</label>
        <div className="mt-1 flex flex-col sm:flex-row items-start sm:items-center gap-4">
          {previewUrl ? (
            <div className="relative h-32 w-44 overflow-hidden rounded-xl border border-slate-200 bg-slate-100">
              <img src={previewUrl} alt="Preview" className="h-full w-full object-cover" />
              <button
                type="button"
                onClick={clearSelectedImage}
                className="absolute top-1.5 right-1.5 rounded-full bg-slate-900/70 p-1 text-white hover:bg-slate-900"
                title="Remove selected image"
              >
                <X className="h-3.5 w-3.5" />
              </button>
            </div>
          ) : (
            <div className="flex h-32 w-44 items-center justify-center rounded-xl border-2 border-dashed border-slate-300 bg-slate-50 text-slate-400">
              <ImagePlus className="h-8 w-8" />
            </div>
          )}

          <div>
            <label className="btn-secondary cursor-pointer">
              <Upload className="h-4 w-4" />
              {previewUrl ? 'Replace Photo' : 'Upload Photo'}
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                onChange={handleImageChange}
                className="sr-only"
              />
            </label>
            <p className="mt-2 text-xs text-slate-500">
              Clear photos help owners recognize items quickly. Max 5MB.
            </p>
            {fileError && <p className="mt-1 text-xs font-medium text-rose-600">{fileError}</p>}
          </div>
        </div>
      </div>

      <div className="flex justify-end pt-2">
        <button type="submit" disabled={submitting} className="btn-primary px-6">
          {submitting ? 'Saving...' : submitLabel}
        </button>
      </div>
    </form>
  );
}
