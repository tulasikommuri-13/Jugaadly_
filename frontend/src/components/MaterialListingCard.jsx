import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { MapPin, Star } from "lucide-react";
import { imageApi } from "../api/imageApi";
import { StatusBadge } from "./common/ApiState";

const money = (value) => value == null ? "Price not listed" : new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 2 }).format(value);

export default function MaterialListingCard({ item }) {
  const [image, setImage] = useState(null);
  useEffect(() => {
    let active = true;
    imageApi.list(item.id).then((rows) => { if (active) setImage(rows[0] || null); })
      .catch(() => { if (active) setImage(null); });
    return () => { active = false; };
  }, [item.id]);

  return <Link to={`/marketplace/${item.id}`} className="group overflow-hidden rounded-xl border border-brand-border bg-white transition hover:-translate-y-0.5 hover:shadow-md">
    {image ? <img src={image.fileUrl} alt={item.title} className="h-40 w-full object-cover" /> : <div className="flex h-40 items-center justify-center bg-brand-sand text-sm text-brand-muted">Material image unavailable</div>}
    <div className="p-5">
      <div className="mb-2 flex items-start justify-between gap-2"><span className="text-xs font-semibold uppercase tracking-wide text-brand-action">{item.categoryName} · {item.subcategoryName}</span><StatusBadge value={item.status} /></div>
      <h2 className="text-lg font-bold group-hover:text-brand-action">{item.title}</h2><p className="mt-2 line-clamp-2 text-sm text-brand-muted">{item.description}</p>
      <p className="mt-4 text-lg font-bold text-brand-ink">{money(item.pricePerUnit)}{item.pricePerUnit != null && <span className="text-xs font-medium text-brand-muted"> / {item.unit}</span>}</p>
      <div className="mt-3 grid grid-cols-2 gap-2 border-t border-brand-border pt-3 text-sm"><span>Available</span><strong className="text-right">{item.quantityAvailable} {item.unit}</strong><span>Condition</span><strong className="text-right">{item.conditionGrade?.replaceAll("_", " ") || "Not specified"}</strong></div>
      <div className="mt-3 flex items-center justify-between gap-2 text-xs text-brand-muted"><span>Supplier: {item.supplierName}</span><span className="flex items-center gap-1"><MapPin size={13} />{item.location}</span></div>
      <p className="mt-2 flex items-center gap-1 text-xs text-brand-muted">{item.supplierReviewCount > 0 ? <><Star size={13} fill="currentColor" className="text-amber-500" />{Number(item.supplierAverageRating).toFixed(1)} / 5 · {item.supplierReviewCount} supplier reviews</> : "No supplier reviews yet"}</p>
      <p className="mt-2 text-xs text-brand-muted">Available until {item.availableUntil || "not specified"}</p>
    </div>
  </Link>;
}
