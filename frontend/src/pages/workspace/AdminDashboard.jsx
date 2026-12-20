import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { adminApi } from "../../api/adminApi";
import { getApiError } from "../../utils/apiError";
import { ErrorState, LoadingState, PageTitle } from "../../components/common/ApiState";
import { AdminUsersPage } from "./WorkspacePages";
import { AdminFlagsPage } from "./AdminPages";
import AdminExchangeIssues from "./AdminExchangeIssues";
import AdminComplaints from "./AdminComplaints";

const tabs = [
  ["overview", "Overview"], ["users", "Users"], ["flags", "Listing Flags"],
  ["disputes", "Exchange Disputes"], ["complaints", "Complaints"], ["resolved", "Resolved Issues"],
];

export default function AdminDashboardPage({ initialTab = "overview" }) {
  const [tab, setTab] = useState(initialTab);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const reload = () => {
    setLoading(true); setError("");
    adminApi.overview().then(setStats).catch((cause) => setError(getApiError(cause)))
      .finally(() => setLoading(false));
  };
  useEffect(() => {
    if (tab !== "overview") return undefined;
    let active = true;
    adminApi.overview().then((data) => { if (active) setStats(data); })
      .catch((cause) => { if (active) setError(getApiError(cause)); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [tab]);

  return <section><PageTitle eyebrow="Administration" title="Jugaadly admin dashboard" description="Review marketplace reports, participant issues and resolution history." />
    <div role="tablist" aria-label="Admin dashboard sections" className="mb-6 flex flex-wrap gap-2">{tabs.map(([key, label]) => <button key={key} type="button" role="tab" aria-selected={tab === key} onClick={() => setTab(key)} className={`rounded-lg border px-4 py-2 text-sm font-semibold ${tab === key ? "border-brand-action bg-brand-action text-white" : "border-brand-border-strong bg-white text-brand-ink"}`}>{label}</button>)}</div>
    {tab === "overview" && (loading ? <LoadingState label="Loading admin overview" /> : error ? <ErrorState message={error} onRetry={reload} /> : <><div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">{[["Users", stats.totalUsers], ["Open listing flags", stats.pendingFlags], ["Active exchange issues", stats.activeExchangeIssues], ["Exchange verifications", stats.openExchangeVerifications], ["Resolved listing reports", stats.resolvedFlags], ["Resolved exchange issues", stats.resolvedExchangeIssues]].map(([label, value]) => <article key={label} className="rounded-xl border border-brand-border bg-white p-5"><p className="text-sm text-brand-muted">{label}</p><p className="mt-2 text-3xl font-bold">{value}</p></article>)}</div><p className="mt-5 text-sm text-brand-muted">Counts are read from the current database. Existing handover verification disputes remain available at <Link className="font-semibold text-brand-action underline" to="/admin/exchange-verifications">exchange verification</Link>.</p></>)}
    {tab === "users" && <AdminUsersPage />}
    {tab === "flags" && <AdminFlagsPage />}
    {tab === "disputes" && <AdminExchangeIssues />}
    {tab === "complaints" && <AdminComplaints />}
    {tab === "resolved" && <><AdminExchangeIssues resolved /><div className="mt-8"><AdminFlagsPage resolved /></div></>}
  </section>;
}
