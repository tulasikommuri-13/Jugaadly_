import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { issueApi } from "../api/issueApi";
import { getApiError } from "../utils/apiError";
import { EmptyState, LoadingState, StatusBadge } from "./common/ApiState";

const input = "w-full rounded-lg border border-brand-border-strong bg-white px-3 py-2.5 text-sm";
const types = ["QUANTITY_MISMATCH", "MATERIAL_QUALITY", "PAYMENT_DISPUTE", "MISLEADING_DESCRIPTION", "OTHER"];

export default function ExchangeIssuePanel({ exchange, userId }) {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);
  const [type, setType] = useState(types[0]);
  const [description, setDescription] = useState("");
  const [evidence, setEvidence] = useState(null);
  const [busy, setBusy] = useState(false);

  const reload = async () => {
    setLoading(true);
    try { setRows(await issueApi.forExchange(exchange.id)); }
    catch (error) { toast.error(getApiError(error)); }
    finally { setLoading(false); }
  };

  useEffect(() => {
    let active = true;
    issueApi.forExchange(exchange.id).then((data) => { if (active) setRows(data); })
      .catch((error) => { if (active) toast.error(getApiError(error)); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [exchange.id]);

  const unresolvedByMe = rows.some((row) => String(row.reporterId) === String(userId)
    && ["PENDING", "UNDER_REVIEW"].includes(row.status));

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    try {
      await issueApi.create(exchange.id, { issueType: type, description: description.trim() }, evidence);
      toast.success("Issue submitted");
      setOpen(false); setDescription(""); setEvidence(null);
      await reload();
    } catch (error) { toast.error(getApiError(error)); }
    finally { setBusy(false); }
  };

  const viewEvidence = async (issueId) => {
    try {
      const result = await issueApi.evidence(exchange.id, issueId);
      window.open(result.url, "_blank", "noopener,noreferrer");
    } catch (error) { toast.error(getApiError(error)); }
  };

  return <section className="mt-6 rounded-xl border border-brand-border bg-white p-5">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div><h2 className="font-bold">Post-exchange issues</h2><p className="mt-1 text-sm text-brand-muted">Private to the exchange participants and Jugaadly administrators.</p></div>
      {["COMPLETED", "DISPUTED"].includes(exchange.status) && !unresolvedByMe && <button type="button" onClick={() => setOpen((value) => !value)} className="rounded-lg border border-brand-border-strong px-3 py-2 text-sm font-semibold text-brand-action">{open ? "Close form" : "Raise an Issue"}</button>}
    </div>
    {open && <form onSubmit={submit} className="mt-4 grid gap-3 rounded-lg bg-brand-page p-4">
      <label className="block text-sm font-medium">Issue type<select className={`${input} mt-1`} value={type} onChange={(event) => setType(event.target.value)}>{types.map((value) => <option key={value} value={value}>{value.replaceAll("_", " ")}</option>)}</select></label>
      <label className="block text-sm font-medium">Description<textarea required maxLength="5000" rows="4" className={`${input} mt-1`} value={description} onChange={(event) => setDescription(event.target.value)} /></label>
      <label className="block text-sm font-medium">Private evidence (optional)<input type="file" accept="image/jpeg,image/png,image/webp" className={`${input} mt-1`} onChange={(event) => { const file = event.target.files?.[0]; if (!file) return; if (!file.type.match(/^image\/(jpeg|png|webp)$/) || file.size > 5 * 1024 * 1024) { toast.error("Choose a JPEG, PNG or WEBP image up to 5 MB."); event.target.value = ""; return; } setEvidence(file); }} /></label>
      <p className="text-xs text-brand-muted">Evidence is stored privately. Only exchange participants and administrators can request a short-lived download.</p>
      <button disabled={busy} className="w-max rounded-lg bg-brand-action px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50">{busy ? "Submitting…" : "Submit issue"}</button>
    </form>}
    {unresolvedByMe && <p className="mt-3 rounded-lg bg-amber-50 p-3 text-sm text-amber-900">You already have an unresolved issue for this exchange. Track updates in My Issues.</p>}
    {loading ? <LoadingState label="Loading exchange issues" /> : rows.length === 0 ? <EmptyState title="No issues reported" detail="Completed exchange participants can raise an issue if needed." /> : <div className="mt-4 space-y-3">{rows.map((row) => <article key={row.id} className="rounded-lg border border-brand-border p-4"><div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-semibold">Issue #{row.id} · {row.issueType.replaceAll("_", " ")}</h3><StatusBadge value={row.status} /></div><p className="mt-2 whitespace-pre-wrap text-sm">{row.description}</p><p className="mt-2 text-xs text-brand-muted">Reported by {row.reporterName} · {row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}</p>{row.resolutionRemarks && <p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Admin remarks:</strong> {row.resolutionRemarks}</p>}{row.hasEvidence && <button type="button" onClick={() => viewEvidence(row.id)} className="mt-3 text-sm font-semibold text-brand-action underline">View private evidence</button>}</article>)}</div>}
  </section>;
}
