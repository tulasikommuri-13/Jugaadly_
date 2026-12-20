import { useEffect, useState } from "react";
import { Star } from "lucide-react";
import { reviewApi } from "../api/reviewApi";

export default function SupplierReviews({ supplierId, averageRating, reviewCount }) {
  const [rows, setRows] = useState([]);
  useEffect(() => {
    let active = true;
    reviewApi.supplier(supplierId).then((items) => { if (active) setRows(items); })
      .catch(() => { if (active) setRows([]); });
    return () => { active = false; };
  }, [supplierId]);

  return <section className="mt-6 border-t border-brand-border pt-5">
    <h2 className="font-bold">Supplier reviews</h2>
    {reviewCount > 0 && <p className="mt-2 flex items-center gap-1 text-sm font-semibold text-amber-700"><Star size={15} fill="currentColor" />{Number(averageRating).toFixed(1)} / 5 · {reviewCount} supplier reviews</p>}
    <p className="mt-1 text-xs text-brand-muted">Ratings and feedback come from completed exchanges with this supplier; they are not ratings for this listing alone.</p>
    {rows.length === 0 ? <p className="mt-4 text-sm text-brand-muted">No reviews yet.</p> : <div className="mt-3 space-y-3">{rows.map((review) => <article key={review.id} className="rounded-lg bg-brand-page p-3"><div className="flex items-center justify-between gap-2"><p className="text-sm font-semibold">{review.reviewerName || "Exchange participant"}</p><span className="flex items-center gap-1 text-sm font-bold text-amber-700"><Star size={14} fill="currentColor" />{review.rating}/5</span></div><p className="mt-1 text-xs text-brand-muted">Exchange #{review.exchangeId} · {review.createdAt ? new Date(review.createdAt).toLocaleDateString() : ""}</p>{review.feedback && <p className="mt-2 whitespace-pre-wrap text-sm">{review.feedback}</p>}</article>)}</div>}
  </section>;
}
