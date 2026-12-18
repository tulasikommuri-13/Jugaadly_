import { useCallback, useEffect, useRef, useState } from "react";
import { Link, useParams } from "react-router-dom";
import toast from "react-hot-toast";
import { ArrowLeft, MessageCircle, Send } from "lucide-react";
import { chatApi } from "../../api/chatApi";
import { workflowApi } from "../../api/workflowApi";
import useAuth from "../../hooks/useAuth";
import useRealtimeEvents from "../../hooks/useRealtimeEvents";
import { getApiError } from "../../utils/apiError";
import { EmptyState, LoadingState, PageTitle } from "../../components/common/ApiState";

const isClosed = (status) => ["REJECTED", "CANCELLED"].includes(status);

function ChatWorkspace({ requestId }) {
  const { user } = useAuth();
  const [requests, setRequests] = useState([]);
  const [rows, setRows] = useState([]);
  const [loadingList, setLoadingList] = useState(true);
  const [loadingChat, setLoadingChat] = useState(Boolean(requestId));
  const [hasMore, setHasMore] = useState(false);
  const [messageText, setMessageText] = useState("");
  const [sending, setSending] = useState(false);
  const [error, setError] = useState("");
  const endRef = useRef(null);

  useEffect(() => {
    let active = true;
    Promise.all([workflowApi.sentRequests(), workflowApi.incomingRequests()])
      .then(([sent, incoming]) => {
        if (active) setRequests([...new Map([...sent, ...incoming].map((item) => [String(item.id), item])).values()]);
      })
      .catch((cause) => { if (active) setError(getApiError(cause)); })
      .finally(() => { if (active) setLoadingList(false); });
    return () => { active = false; };
  }, []);

  const loadHistory = useCallback(async (beforeId) => {
    if (!requestId) return;
    if (beforeId) setLoadingChat(true);
    try {
      const page = await chatApi.history(requestId, { limit: 50, ...(beforeId ? { beforeId } : {}) });
      setRows((current) => beforeId ? [...page.rows, ...current] : page.rows);
      setHasMore(page.hasMore);
      setError("");
      if (!beforeId) {
        for (const row of page.rows.filter((item) => String(item.senderId) !== String(user?.id) && !item.read)) {
          void chatApi.markRead(requestId, row.id).catch(() => {});
        }
      }
    } catch (cause) {
      setError(getApiError(cause));
    } finally {
      setLoadingChat(false);
    }
  }, [requestId, user?.id]);

  useEffect(() => {
    if (!requestId) return;
    const timer = window.setTimeout(() => { void loadHistory(); }, 0);
    return () => window.clearTimeout(timer);
  }, [requestId, loadHistory]);

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: "smooth" }); }, [rows.length]);

  const selected = requests.find((item) => String(item.id) === String(requestId));
  const onRealtime = useCallback((event) => {
    if (String(event?.payload?.requestId) !== String(requestId)) return;
    if (event.type === "CHAT_MESSAGE_READ") {
      setRows((current) => current.map((row) => row.id === event.payload.id ? { ...row, read:true, readAt:event.payload.readAt } : row));
      return;
    }
    if (event.type !== "CHAT_MESSAGE_CREATED") return;
    const incoming = event.payload;
    setRows((current) => current.some((row) => row.clientMessageId === incoming.clientMessageId) ? current : [...current, incoming]);
    if (String(incoming.senderId) !== String(user?.id)) {
      void chatApi.markRead(requestId, incoming.id).catch(() => {});
    }
  }, [requestId, user?.id]);
  useRealtimeEvents(onRealtime);

  const send = async (event) => {
    event.preventDefault();
    const text = messageText.trim();
    if (!text || sending) return;
    setSending(true);
    try {
      const saved = await chatApi.send(requestId, text);
      setRows((current) => current.some((row) => row.clientMessageId === saved.clientMessageId) ? current : [...current, saved]);
      setMessageText("");
    } catch (cause) { toast.error(getApiError(cause)); }
    finally { setSending(false); }
  };

  if (loadingList && !requestId) return <LoadingState label="Loading your conversations"/>;
  const conversations = requests.filter((item) => !isClosed(item.status));
  if (!requestId) return <section>
    <PageTitle eyebrow="Messages" title="Your conversations" description="Request-based conversations between buyers and suppliers."/>
    {error ? <p role="alert" className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">{error}</p> : conversations.length === 0 ? <EmptyState title="No open conversations" detail="A conversation becomes available when you send or receive a material request."/> : <div className="grid gap-3 md:grid-cols-2">{conversations.map((item) => {
      const buyer = String(item.buyerId) === String(user?.id);
      return <Link key={item.id} to={`/chat/${item.id}`} className="rounded-xl border border-brand-border bg-white p-5 hover:shadow-sm"><div className="flex items-start justify-between gap-3"><div><p className="text-xs font-semibold uppercase tracking-wide text-brand-action">{buyer ? "Buying from" : "Request from"} {buyer ? item.supplierName : item.buyerName}</p><h2 className="mt-1 font-bold">{item.listingTitle}</h2></div><MessageCircle size={19} className="text-brand-action"/></div><p className="mt-3 text-sm text-brand-muted">Request #{item.id} · {item.status.replaceAll("_", " ")}</p><span className="mt-4 inline-flex text-sm font-semibold text-brand-action">Open conversation →</span></Link>;
    })}</div>}
  </section>;

  return <section className="mx-auto max-w-5xl">
    <Link to="/chat" className="mb-4 inline-flex items-center gap-2 text-sm font-semibold text-brand-action"><ArrowLeft size={16}/>All conversations</Link>
    <PageTitle eyebrow={`Request #${requestId}`} title={selected?.listingTitle || "Conversation"} description={selected ? `${selected.buyerName} · ${selected.supplierName} · ${selected.status.replaceAll("_", " ")}` : "Messages linked to a material request."}/>
    <div className="flex min-h-[55vh] flex-col rounded-xl border border-brand-border bg-white">
      <div className="flex-1 space-y-3 overflow-y-auto p-4 md:p-6">
        {hasMore && <button type="button" onClick={() => rows[0]?.id && loadHistory(rows[0].id)} disabled={loadingChat} className="mx-auto block rounded-lg border border-brand-border-strong px-3 py-2 text-sm font-semibold">{loadingChat ? "Loading…" : "Load older messages"}</button>}
        {loadingChat && rows.length === 0 ? <LoadingState label="Loading messages"/> : null}
        {error && <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-800">{error}</p>}
        {!loadingChat && rows.length === 0 && <p className="py-12 text-center text-sm text-brand-muted">No messages yet. Start the conversation below.</p>}
        {rows.map((row) => {
          const mine = String(row.senderId) === String(user?.id);
          return <div key={row.clientMessageId || row.id} className={`flex ${mine ? "justify-end" : "justify-start"}`}><article className={`max-w-[85%] rounded-2xl px-4 py-3 sm:max-w-[70%] ${mine ? "bg-brand-action text-white" : "bg-brand-page text-brand-ink"}`}><p className="whitespace-pre-wrap break-words text-sm">{row.messageText}</p><p className={`mt-1 text-right text-[11px] ${mine ? "text-white/75" : "text-brand-muted"}`}>{row.createdAt ? new Date(row.createdAt).toLocaleString() : "Sending…"}{mine && row.read ? " · Read" : ""}</p></article></div>;
        })}
        <div ref={endRef}/>
      </div>
      {selected && isClosed(selected.status) ? <p className="border-t border-brand-border p-4 text-sm text-brand-muted">This request is closed, so new messages cannot be sent.</p> : <form onSubmit={send} className="flex gap-2 border-t border-brand-border p-3 md:p-4"><label className="sr-only" htmlFor="chat-message">Message</label><textarea id="chat-message" rows="2" maxLength="2000" required value={messageText} onChange={(event) => setMessageText(event.target.value)} className="min-w-0 flex-1 resize-y rounded-lg border border-brand-border-strong px-3 py-2 text-sm" placeholder="Write a message…"/><button disabled={sending || !messageText.trim()} className="inline-flex items-center gap-2 self-end rounded-lg bg-brand-action px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-50"><Send size={15}/>{sending ? "Sending" : "Send"}</button></form>}
    </div>
  </section>;
}

export default function ChatPage() {
  const { requestId, id } = useParams();
  const selectedRequestId = requestId || id;
  return <ChatWorkspace key={selectedRequestId || "all-conversations"} requestId={selectedRequestId}/>;
}
