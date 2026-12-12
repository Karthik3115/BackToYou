import { Link } from 'react-router-dom';
import { Calendar, MapPin, Package, Tag } from 'lucide-react';
import StatusBadge from './StatusBadge';
import { getFileUrl } from '../api/axiosClient';

export default function ItemCard({ item }) {
  const imageUrl = getFileUrl(item.imagePath);

  return (
    <Link
      to={`/items/${item.id}`}
      className="card group flex flex-col overflow-hidden hover:border-indigo-300 hover:shadow-md transition-all"
    >
      <div className="relative h-44 w-full bg-slate-100 overflow-hidden">
        {imageUrl ? (
          <img
            src={imageUrl}
            alt={item.itemName}
            className="h-full w-full object-cover group-hover:scale-[1.02] transition-transform duration-200"
          />
        ) : (
          <div className="flex h-full w-full flex-col items-center justify-center text-slate-400">
            <Package className="h-10 w-10 mb-1.5 opacity-60" />
            <span className="text-xs font-medium">No photo provided</span>
          </div>
        )}
        <div className="absolute top-3 left-3 flex items-center gap-1.5">
          <StatusBadge value={item.itemType} />
        </div>
        <div className="absolute top-3 right-3">
          <StatusBadge value={item.status} />
        </div>
      </div>

      <div className="flex flex-1 flex-col p-4">
        <div className="flex items-center justify-between gap-2 text-xs text-slate-500 mb-1">
          <span className="font-mono font-semibold text-indigo-700">{item.referenceId}</span>
          <span className="inline-flex items-center gap-1">
            <Tag className="h-3 w-3" />
            {item.category}
          </span>
        </div>

        <h3 className="text-base font-semibold text-slate-900 line-clamp-1 group-hover:text-indigo-700">
          {item.itemName}
        </h3>
        <p className="mt-1 text-sm text-slate-600 line-clamp-2 flex-1">{item.description}</p>

        <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between gap-2 text-xs text-slate-500">
          <span className="inline-flex items-center gap-1 truncate">
            <MapPin className="h-3.5 w-3.5 shrink-0 text-slate-400" />
            <span className="truncate">{item.location}</span>
          </span>
          <span className="inline-flex items-center gap-1 shrink-0">
            <Calendar className="h-3.5 w-3.5 text-slate-400" />
            {item.eventDate}
          </span>
        </div>
      </div>
    </Link>
  );
}
