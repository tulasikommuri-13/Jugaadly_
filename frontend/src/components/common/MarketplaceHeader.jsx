import { useEffect, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { Bell, CircleUserRound, LogOut, Menu, PackagePlus, X } from "lucide-react";
import useAuth from "../../hooks/useAuth";
import { notificationApi } from "../../api/notificationApi";
import useRealtimeEvents from "../../hooks/useRealtimeEvents";
import brandIcon from "../../assets/jugaadly-icon.png";

const accountLinks = [
  ["My Profile", "/profile"], ["My Listings", "/my-listings"],
  ["My Purchase Requests", "/negotiations?view=buy"], ["Incoming Requests", "/incoming-requests"],
  ["Accepted Orders", "/exchanges?view=accepted"], ["Pending Orders", "/incoming-requests?view=pending"],
  ["Pickup Schedule", "/exchanges?view=pickup"], ["Messages", "/chat"],
  ["Notifications", "/notifications"], ["Exchange History", "/exchanges?view=history"],
  ["Reviews", "/reviews"], ["My Issues", "/issues"], ["Raise a Complaint / Feedback", "/complaints/new"],
];

export default function MarketplaceHeader() {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const [unread, setUnread] = useState(0);
  const refreshNotifications = () => notificationApi.mine()
    .then((rows) => setUnread(rows.filter((row) => !row.read).length))
    .catch(() => setUnread(0));
  useRealtimeEvents((event) => {
    if (event?.type === "NOTIFICATION_CREATED" || event?.type === "CHAT_MESSAGE_CREATED") {
      void refreshNotifications();
    }
  });
  useEffect(() => {
    if (!isAuthenticated) return;
    let active = true;
    const refresh = () => notificationApi.mine().then((rows) => { if (active) setUnread(rows.filter((row) => !row.read).length); }).catch(() => { if (active) setUnread(0); });
    void refresh();
    const timer = window.setInterval(refresh, 30000);
    return () => { active = false; window.clearInterval(timer); };
  }, [isAuthenticated]);
  const signOut = () => { logout(); navigate("/", { replace: true }); };
  return <header className="sticky top-0 z-50 border-b border-brand-border bg-brand-sand">
    <div className="relative mx-auto flex max-w-7xl items-center justify-between gap-3 px-5 py-4 md:px-8">
      <Link to="/" aria-label="Jugaadly home" className="flex shrink-0 items-center gap-3"><img src={brandIcon} alt="" className="brand-icon rounded-lg"/><span><strong className="block text-xl tracking-wider">JUGAADLY</strong><span className="block text-xs text-brand-muted">Buy · Sell · Reuse</span></span></Link>
      <nav className={`${mobileOpen ? "flex" : "hidden"} absolute inset-x-0 top-full z-40 flex-col gap-1 border-b border-brand-border bg-brand-sand px-5 py-3 text-sm font-medium shadow-md md:static md:flex md:flex-row md:items-center md:gap-7 md:border-0 md:bg-transparent md:p-0 md:shadow-none`} aria-label="Main navigation">
        <NavLink to="/" className="rounded px-2 py-2 hover:text-brand-action" onClick={() => setMobileOpen(false)}>Home</NavLink><NavLink to="/marketplace" className="rounded px-2 py-2 hover:text-brand-action" onClick={() => setMobileOpen(false)}>Materials</NavLink><Link to="/#how-it-works" className="rounded px-2 py-2 hover:text-brand-action" onClick={() => setMobileOpen(false)}>How it works</Link>
      </nav>
      <div className="flex shrink-0 items-center gap-2">
        <button type="button" className="rounded-lg p-2 hover:bg-white/60 md:hidden" aria-label={mobileOpen ? "Close navigation" : "Open navigation"} aria-expanded={mobileOpen} onClick={() => setMobileOpen((value) => !value)}>{mobileOpen ? <X size={21}/> : <Menu size={21}/>}</button>
        {isAuthenticated ? <>
          <Link to="/list-materials" className="inline-flex items-center gap-2 rounded-lg bg-brand-action px-3 py-2.5 text-sm font-semibold text-white hover:bg-brand-action-hover sm:px-4"><PackagePlus size={16}/><span>Post</span></Link>
          <Link to="/notifications" aria-label={`Notifications${unread ? `, ${unread} unread` : ""}`} className="relative rounded-lg p-2 hover:bg-white/60"><Bell size={20}/>{unread>0&&<span className="absolute -right-1 -top-1 min-w-5 rounded-full bg-red-600 px-1 text-center text-[10px] font-bold leading-5 text-white">{unread>99?"99+":unread}</span>}</Link>
          <div className="relative"><button type="button" onClick={()=>setOpen((value)=>!value)} aria-expanded={open} aria-haspopup="menu" className="flex items-center gap-2 rounded-lg border border-brand-border-strong bg-white/60 px-2.5 py-2 hover:bg-white"><CircleUserRound size={20}/><span className="hidden max-w-32 truncate text-sm font-semibold sm:block">{user?.name||"Account"}</span></button>
            {open&&<><button aria-label="Close account menu" className="fixed inset-0 z-40 cursor-default" onClick={()=>setOpen(false)}/><div role="menu" className="absolute right-0 z-50 mt-2 max-h-[75vh] w-64 overflow-y-auto rounded-xl border border-brand-border bg-white p-2 shadow-lg"><p className="px-3 py-2 text-xs font-semibold text-brand-muted">ACCOUNT</p>{accountLinks.map(([label,to])=><Link key={label} role="menuitem" to={to} onClick={()=>setOpen(false)} className="block rounded-lg px-3 py-2 text-sm hover:bg-brand-page">{label}</Link>)}{user?.role==="ADMIN"&&<Link role="menuitem" to="/admin" onClick={()=>setOpen(false)} className="block rounded-lg px-3 py-2 text-sm hover:bg-brand-page">Admin</Link>}<button role="menuitem" onClick={signOut} className="mt-2 flex w-full items-center gap-2 border-t border-brand-border px-3 py-3 text-left text-sm font-semibold text-red-700"><LogOut size={16}/>Logout</button></div></>}</div>
        </> : <><Link to="/login" className="px-2 py-2 text-sm font-semibold hover:text-brand-action">Sign in</Link><Link to="/register" className="rounded-lg bg-brand-action px-3 py-2.5 text-sm font-semibold text-white hover:bg-brand-action-hover sm:px-4">Register</Link></>}
      </div>
    </div>
  </header>;
}
