const STYLES = {
  LOST: 'bg-rose-50 text-rose-700 border-rose-200',
  FOUND: 'bg-sky-50 text-sky-700 border-sky-200',
  CLAIM_PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
  CLAIM_APPROVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  CLAIM_REJECTED: 'bg-rose-50 text-rose-700 border-rose-200',
  RECOVERED: 'bg-teal-50 text-teal-700 border-teal-200',
  CLOSED: 'bg-slate-100 text-slate-700 border-slate-200',

  PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
  FORWARDED: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  APPROVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REJECTED: 'bg-rose-50 text-rose-700 border-rose-200',

  AWAITING_HANDOVER: 'bg-amber-50 text-amber-700 border-amber-200',
  HANDED_OVER: 'bg-sky-50 text-sky-700 border-sky-200',
  CONFIRMED_BY_OWNER: 'bg-emerald-50 text-emerald-700 border-emerald-200',

  PENDING_REVIEW: 'bg-amber-50 text-amber-700 border-amber-200',
  VERIFIED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  FLAGGED: 'bg-orange-50 text-orange-700 border-orange-200',
  REMOVED: 'bg-rose-50 text-rose-700 border-rose-200',

  USER: 'bg-slate-100 text-slate-700 border-slate-200',
  MODERATOR: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  ADMIN: 'bg-navy-50 text-navy-700 border-navy-200',
};

export default function StatusBadge({ value }) {
  if (!value) return null;
  const style = STYLES[value] || 'bg-slate-100 text-slate-700 border-slate-200';
  const label = String(value).replaceAll('_', ' ');

  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold tracking-tight ${style}`}
    >
      {label}
    </span>
  );
}
