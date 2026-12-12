import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function Pagination({ page, totalPages, totalElements, onPageChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="flex flex-col sm:flex-row items-center justify-between gap-3 border-t border-slate-200 pt-4 mt-6">
      <p className="text-sm text-slate-600">
        Page <span className="font-semibold text-slate-900">{page + 1}</span> of{' '}
        <span className="font-semibold text-slate-900">{totalPages}</span>
        {typeof totalElements === 'number' && (
          <span className="ml-1.5 text-slate-500">({totalElements} total records)</span>
        )}
      </p>
      <div className="flex items-center gap-2">
        <button
          type="button"
          onClick={() => onPageChange(page - 1)}
          disabled={page <= 0}
          className="btn-secondary py-1.5 px-3 text-xs"
        >
          <ChevronLeft className="h-4 w-4" />
          Previous
        </button>
        <button
          type="button"
          onClick={() => onPageChange(page + 1)}
          disabled={page + 1 >= totalPages}
          className="btn-secondary py-1.5 px-3 text-xs"
        >
          Next
          <ChevronRight className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
