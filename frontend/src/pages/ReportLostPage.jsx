import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import ItemForm from '../components/ItemForm';
import { itemApi } from '../api/services';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/axiosClient';

export default function ReportLostPage() {
  const navigate = useNavigate();
  const toast = useToast();
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (formData, imageFile) => {
    setSubmitting(true);
    try {
      const res = await itemApi.reportLost(formData, imageFile);
      const created = res.data?.data;
      toast.success(`Lost report submitted! Reference ID: ${created.referenceId}`);
      navigate(`/items/${created.id}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to submit lost item report'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div className="flex items-center gap-3">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-rose-50 text-rose-600">
          <ShieldAlert className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Report a Lost Item</h1>
          <p className="text-sm text-slate-500">
            Provide accurate details and unique identifying marks to help verify ownership.
          </p>
        </div>
      </div>

      <div className="card p-6 sm:p-8">
        <ItemForm
          mode="LOST"
          submitLabel="Submit Lost Report"
          submitting={submitting}
          onSubmit={handleSubmit}
        />
      </div>
    </div>
  );
}
