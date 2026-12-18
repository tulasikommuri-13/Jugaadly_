import { AlertCircle, LoaderCircle, PackageOpen, RefreshCw } from "lucide-react";

export function LoadingState({ label = "Loading..." }) {
  return <div role="status" className="flex min-h-40 flex-col items-center justify-center gap-3 rounded-xl border border-brand-border bg-white p-8 text-brand-muted"><LoaderCircle className="animate-spin text-brand-action" size={24}/><span>{label}</span></div>;
}

export function ErrorState({ message, onRetry }) {
  return <div role="alert" className="flex min-h-40 flex-col items-center justify-center gap-3 rounded-xl border border-red-200 bg-red-50 p-8 text-center text-red-800"><AlertCircle size={24}/><p className="max-w-xl text-sm">{message}</p>{onRetry&&<button type="button" onClick={onRetry} className="inline-flex items-center gap-2 rounded-lg border border-red-300 bg-white px-4 py-2 text-sm font-semibold"><RefreshCw size={15}/>Try again</button>}</div>;
}

export function EmptyState({ title, detail, action }) {
  return <div className="flex min-h-40 flex-col items-center justify-center gap-3 rounded-xl border border-dashed border-brand-border bg-white p-8 text-center"><PackageOpen size={28} className="text-brand-action"/><h2 className="font-semibold text-brand-ink">{title}</h2><p className="max-w-lg text-sm text-brand-muted">{detail}</p>{action}</div>;
}

export function PageTitle({ eyebrow, title, description, action }) {
  return <div className="mb-7 flex flex-wrap items-end justify-between gap-4"><div>{eyebrow&&<p className="mb-2 text-xs font-bold uppercase tracking-[.16em] text-brand-action">{eyebrow}</p>}<h1 className="text-3xl font-bold text-brand-ink">{title}</h1>{description&&<p className="mt-2 max-w-2xl text-sm leading-relaxed text-brand-muted">{description}</p>}</div>{action}</div>;
}

export function StatusBadge({ value }) {
  const label=String(value||"UNKNOWN").replaceAll("_"," ");
  const tone={ACTIVE:"bg-green-100 text-green-800",PARTIALLY_RESERVED:"bg-amber-100 text-amber-800",UNAVAILABLE:"bg-stone-200 text-stone-700",DEACTIVATED:"bg-stone-200 text-stone-700",PENDING:"bg-amber-100 text-amber-800",COUNTERED:"bg-blue-100 text-blue-800",ACCEPTED:"bg-green-100 text-green-800",REJECTED:"bg-red-100 text-red-800",SCHEDULE_PENDING:"bg-amber-100 text-amber-800",SCHEDULED:"bg-blue-100 text-blue-800",HANDOVER_PENDING:"bg-purple-100 text-purple-800",COMPLETED:"bg-green-100 text-green-800",DISPUTED:"bg-red-100 text-red-800",CANCELLED:"bg-stone-200 text-stone-700"}[value]||"bg-stone-100 text-stone-700";
  return <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ${tone}`}>{label}</span>;
}
