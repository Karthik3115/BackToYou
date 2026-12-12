import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PackagePlus } from 'lucide-react';
import ItemForm from '../components/ItemForm';
import { itemApi } from '../api/services';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/axiosClient';

export default function ReportFoundPage() {
  const navigate = useNavigate();
  const toast = useToast();
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (formData, imageFile) => {
    setSubmitting(true);
    try {
      const res = await itemApi.reportFound(formData, imageFile);
      const created = res.data?.data;
      toast.success(`Found item registered! Reference ID: ${created.referenceId}`);
      navigate(`/items/${created.id}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to register found item'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-sky-50 text-sky-600">
          <PackagePlus className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Register a Found Item</h1>
          <p className="text-sm text-slate-500">
            Log found property so its rightful owner can locate and claim it after verification.
          </p>
        </div>
      </div>

      <div className="card p-6 sm:p-8">
        <ItemForm
          mode="FOUND"
          submitLabel="Register Found Item"
          submitting={submitting}
          onSubmit={handleSubmit}
        />
      </div>
    </div>
  );
}
