import { useEffect, useState } from "react";
import toast from "react-hot-toast";
import { adminApi } from "../../api/adminApi";
import { getApiError } from "../../utils/apiError";
import { EmptyState, LoadingState, PageTitle, StatusBadge } from "../../components/common/ApiState";

const input = "w-full rounded-lg border border-brand-border-strong bg-white px-3 py-2.5 text-sm";

export default function AdminExchangeIssues({ resolved = false }) {
  const [issues, setIssues] = useState([]);
  const [flags, setFlags] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [decisions, setDecisions] = useState({});
  const [busy, setBusy] = useState(null);

  const reload = async () => {
    setLoading(true); setError("");
    try {
      const statuses = resolved ? ["RESOLVED", "DISMISSED"] : ["PENDING", "UNDER_REVIEW"];
      const results = await Promise.all(statuses.map((status) => adminApi.issues({ status })));
      setIssues(results.flat());
      if (resolved) {
        const reportRows = await adminApi.flags({});
        setFlags(reportRows.filter((row) => ["RESOLVED", "DISMISSED"].includes(row.status)));
      }
    } catch (cause) { setError(getApiError(cause)); }
    finally { setLoading(false); }
  };
  useEffect(() => {
    let active = true;
    const statuses = resolved ? ["RESOLVED", "DISMISSED"] : ["PENDING", "UNDER_REVIEW"];
    Promise.all(statuses.map((status) => adminApi.issues({ status })))
      .then(async (results) => {
        if (!active) return;
        setIssues(results.flat());
        if (resolved) {
          const reportRows = await adminApi.flags({});
          if (active) setFlags(reportRows.filter((row) => ["RESOLVED", "DISMISSED"].includes(row.status)));
        }
      })
      .catch((cause) => { if (active) setError(getApiError(cause)); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [resolved]);

  const update = async (row) => {
    const decision = decisions[row.id] || { status: "UNDER_REVIEW", resolutionRemarks: "" };
    if (!decision.resolutionRemarks?.trim()) { toast.error("Remarks are required"); return; }
    setBusy(row.id);
    try { await adminApi.decideIssue(row.id, { status: decision.status, resolutionRemarks: decision.resolutionRemarks.trim() }); toast.success("Issue updated"); await reload(); }
    catch (cause) { toast.error(getApiError(cause)); }
    finally { setBusy(null); }
  };
  const viewEvidence = async (row) => {
    try { const { url } = await adminApi.issueEvidence(row.id); window.open(url, "_blank", "noopener,noreferrer"); }
    catch (cause) { toast.error(getApiError(cause)); }
  };

  if (loading) return <LoadingState label="Loading exchange issues" />;
  if (error) return <div role="alert" className="rounded-xl bg-red-50 p-4 text-sm text-red-800">{error}<button type="button" className="ml-3 font-semibold underline" onClick={reload}>Retry</button></div>;
  return <section><PageTitle eyebrow="Administration" title={resolved ? "Resolved issues" : "Exchange disputes"} description={resolved ? "Completed post-exchange issue decisions and listing report outcomes." : "Review participant complaints separately from exchange and inventory state."} />
    {issues.length === 0 && (!resolved || flags.length === 0) ? <EmptyState title={resolved ? "No resolved issues" : "No exchange issues"} detail="Participant complaints will appear here after a completed exchange." /> : <div className="space-y-4">{issues.map((row) => {
      const decision = decisions[row.id] || { status: "UNDER_REVIEW", resolutionRemarks: "" };
      return <article key={row.id} className="rounded-xl border border-brand-border bg-white p-5"><div className="flex flex-wrap items-start justify-between gap-3"><div><p className="text-xs font-bold uppercase text-brand-action">Issue #{row.id} · Exchange #{row.exchangeId}</p><h2 className="mt-1 font-bold">{row.issueType.replaceAll("_", " ")} · {row.listingTitle}</h2><p className="mt-1 text-sm text-brand-muted">Buyer {row.buyerName} (#{row.buyerId}) · Supplier {row.supplierName} (#{row.supplierId})</p><p className="mt-1 text-xs text-brand-muted">Reported by {row.reporterName} (#{row.reporterId}) · {row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}</p></div><StatusBadge value={row.status} /></div><p className="mt-3 whitespace-pre-wrap text-sm">{row.description}</p>{row.resolutionRemarks && <p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Admin remarks:</strong> {row.resolutionRemarks}<span className="block mt-1 text-xs text-brand-muted">Admin #{row.reviewedByAdminId} · {row.resolvedAt ? new Date(row.resolvedAt).toLocaleString() : ""}</span></p>}{row.hasEvidence && <button type="button" onClick={() => viewEvidence(row)} className="mt-3 text-sm font-semibold text-brand-action underline">View private evidence</button>}
        {!resolved && <div className="mt-4 grid gap-3 border-t border-brand-border pt-4 sm:grid-cols-[220px_1fr_auto]"><label className="text-sm">Status<select className={`${input} mt-1`} value={decision.status} onChange={(event) => setDecisions((current) => ({ ...current, [row.id]: { ...decision, status: event.target.value } }))}><option value="UNDER_REVIEW">Under review</option><option value="RESOLVED">Resolved</option><option value="DISMISSED">Dismissed</option></select></label><label className="text-sm">Required admin remarks<textarea rows="2" maxLength="2000" className={`${input} mt-1`} value={decision.resolutionRemarks} onChange={(event) => setDecisions((current) => ({ ...current, [row.id]: { ...decision, resolutionRemarks: event.target.value } }))} /></label><button disabled={busy === row.id} onClick={() => void update(row)} className="self-end rounded-lg bg-brand-action px-3 py-2.5 text-sm font-semibold text-white">{busy === row.id ? "Saving…" : "Save decision"}</button></div>}
      </article>;
    })}{flags.map((row) => <article key={`flag-${row.id}`} className="rounded-xl border border-brand-border bg-white p-5"><div className="flex justify-between gap-3"><div><p className="text-xs font-bold uppercase text-brand-action">Listing report #{row.id}</p><h2 className="mt-1 font-bold">{row.listingTitle} · {row.reason.replaceAll("_", " ")}</h2></div><StatusBadge value={row.status} /></div><p className="mt-2 text-sm">{row.details || "No description provided."}</p><p className="mt-2 text-xs text-brand-muted">Reporter {row.reporterName} · {row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}{row.reviewedByAdminId ? ` · Admin #${row.reviewedByAdminId}` : ""}</p>{row.resolutionRemarks && <p className="mt-2 text-sm"><strong>Admin remarks:</strong> {row.resolutionRemarks}</p>}</article>)}</div>}
  </section>;
}
