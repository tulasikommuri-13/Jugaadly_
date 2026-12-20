import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import toast from "react-hot-toast";
import { issueApi } from "../../api/issueApi";
import { flagApi } from "../../api/flagApi";
import { complaintApi } from "../../api/complaintApi";
import { getApiError } from "../../utils/apiError";
import { EmptyState, LoadingState, PageTitle, StatusBadge } from "../../components/common/ApiState";

export default function MyIssuesPage() {
  const [issues, setIssues] = useState([]);
  const [flags, setFlags] = useState([]);
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    Promise.all([issueApi.mine(), flagApi.mine(), complaintApi.mine()]).then(([issueRows, flagRows, complaintRows]) => {
      if (active) { setIssues(issueRows); setFlags(flagRows); setComplaints(complaintRows); }
    }).catch((cause) => { if (active) setError(getApiError(cause)); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  const viewIssueEvidence = async (row) => {
    try { const result = await issueApi.evidence(row.exchangeId, row.id); window.open(result.url, "_blank", "noopener,noreferrer"); }
    catch (cause) { toast.error(getApiError(cause)); }
  };
  const viewFlagEvidence = async (id) => {
    try { const result = await flagApi.evidence(id); window.open(result.url, "_blank", "noopener,noreferrer"); }
    catch (cause) { toast.error(getApiError(cause)); }
  };

  if (loading) return <LoadingState label="Loading your reports and issues" />;
  if (error) return <div role="alert" className="rounded-xl bg-red-50 p-5 text-sm text-red-800">{error}</div>;
  return <section><PageTitle eyebrow="Account" title="My Issues" description="Track complaints, listing reports and post-exchange issues you submitted." />
    <h2 className="mb-3 text-lg font-bold">Complaints</h2>
    {complaints.length === 0 ? <EmptyState title="No complaints yet" detail="Raise a complaint or feedback report whenever you need help." /> : <div className="mb-8 space-y-3">{complaints.map(row => <article key={row.id} className="rounded-xl border border-brand-border bg-white p-4"><div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-semibold">{row.ticketId} · {row.reason}</h3><StatusBadge value={row.status}/></div><p className="mt-2 whitespace-pre-wrap text-sm">{row.description}</p>{row.listingTitle&&<p className="mt-1 text-xs text-brand-muted">Listing: {row.listingTitle}</p>}<p className="mt-2 text-xs text-brand-muted">Submitted {row.createdAt?new Date(row.createdAt).toLocaleString():""}</p>{row.adminReason&&<p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Admin note:</strong> {row.adminReason}</p>}{row.resolutionRemarks&&<p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Resolution:</strong> {row.resolutionRemarks}</p>}</article>)}</div>}
    <h2 className="mb-3 text-lg font-bold">Post-exchange issues</h2>
    {issues.length === 0 ? <EmptyState title="No exchange issues yet" detail="Raise an issue from a completed exchange if something needs administrator review." /> : <div className="mb-8 space-y-3">{issues.map((row) => <article key={row.id} className="rounded-xl border border-brand-border bg-white p-4"><div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-semibold"><Link className="text-brand-action underline" to={`/exchanges/${row.exchangeId}`}>Issue #{row.id} · {row.listingTitle} · {row.issueType.replaceAll("_", " ")}</Link></h3><StatusBadge value={row.status} /></div><p className="mt-2 whitespace-pre-wrap text-sm">{row.description}</p><p className="mt-2 text-xs text-brand-muted">Reported {row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}{row.resolvedAt ? ` · Updated ${new Date(row.resolvedAt).toLocaleString()}` : ""}</p>{row.resolutionRemarks && <p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Admin remarks:</strong> {row.resolutionRemarks}</p>}{row.hasEvidence && <button type="button" onClick={() => viewIssueEvidence(row)} className="mt-3 text-sm font-semibold text-brand-action underline">View private evidence</button>}</article>)}</div>}
    <h2 className="mb-3 text-lg font-bold">Listing reports</h2>
    {flags.length === 0 ? <EmptyState title="No listing reports yet" detail="Reports you submit on marketplace listings will appear here." /> : <div className="space-y-3">{flags.map((row) => <article key={row.id} className="rounded-xl border border-brand-border bg-white p-4"><div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-semibold"><Link className="text-brand-action underline" to={`/marketplace/${row.listingId}`}>Report #{row.id} · {row.listingTitle || `Listing #${row.listingId}`}</Link></h3><StatusBadge value={row.status} /></div><p className="mt-2 text-sm">{row.reason.replaceAll("_", " ")}</p>{row.details && <p className="mt-1 whitespace-pre-wrap text-sm text-brand-muted">{row.details}</p>}<p className="mt-2 text-xs text-brand-muted">Submitted {row.createdAt ? new Date(row.createdAt).toLocaleString() : ""}{row.resolvedAt ? ` · Resolved ${new Date(row.resolvedAt).toLocaleString()}` : ""}</p>{row.resolutionRemarks && <p className="mt-3 rounded-lg bg-brand-page p-3 text-sm"><strong>Admin remarks:</strong> {row.resolutionRemarks}</p>}{row.hasEvidence && <button type="button" onClick={() => viewFlagEvidence(row.id)} className="mt-3 text-sm font-semibold text-brand-action underline">View private evidence</button>}</article>)}</div>}
  </section>;
}
