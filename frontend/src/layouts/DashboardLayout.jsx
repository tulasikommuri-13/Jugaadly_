
import { NavLink, Outlet, useNavigate } from "react-router-dom";

import {
  LayoutDashboard,
  Store,
  PackagePlus,
  Boxes,
  MessagesSquare,
  ArrowLeftRight,
  Bell,
  UserRound,
  LogOut,
  Flag,
  ShieldCheck,
  ChartNoAxesCombined,
} from "lucide-react";

import useAuth from "../hooks/useAuth";
import brandIcon from "../assets/jugaadly-icon.png";

const userLinks = [
  { name: "Dashboard", path: "/dashboard", icon: LayoutDashboard },
  { name: "Marketplace", path: "/marketplace", icon: Store },
  { name: "List Materials", path: "/list-materials", icon: PackagePlus },
  { name: "My Listings", path: "/my-listings", icon: Boxes },
  { name: "Negotiations", path: "/negotiations", icon: MessagesSquare },
  { name: "My Exchanges", path: "/exchanges", icon: ArrowLeftRight },
  { name: "Notifications", path: "/notifications", icon: Bell },
  { name: "My Profile", path: "/profile", icon: UserRound },
];

const adminLinks = [
  { name: "Dashboard", path: "/admin", icon: LayoutDashboard },
  { name: "Flagged Listings", path: "/admin/flags", icon: Flag },
  { name: "Disputed Exchanges", path: "/admin/disputes", icon: ShieldCheck },
  { name: "Circularity Reports", path: "/admin/reports", icon: ChartNoAxesCombined },
];

export default function DashboardLayout() {

  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const isAdmin = user?.role === "ADMIN";
  const links = isAdmin ? adminLinks : userLinks;

  const handleLogout = () => {
    logout();

    navigate(isAdmin ? "/admin/login" : "/login", {
      replace: true,
    });
  };

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-brand-page">

      <aside className="w-full md:w-64 bg-brand-ink text-brand-sand p-5 flex flex-col md:sticky md:top-0 md:h-screen md:overflow-y-auto">

        <div className="flex items-center gap-3 mb-10">

          <img
            src={brandIcon}
            alt="Jugaadly"
            className="w-11 h-11 rounded-lg"
          />

          <div>
            <h1 className="text-xl font-bold tracking-wider text-white">
              JUGAADLY
            </h1>

            <p className="text-xs text-brand-sand">
              Buy · Sell · Reuse
            </p>
          </div>

        </div>

        <nav className="flex-1 space-y-2">

          {links.map(({ name, path, icon: Icon }) => (

            <NavLink
              key={path}
              to={path}
              end={path === "/admin"}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-3 rounded-lg transition
                ${isActive
                  ? "bg-brand-action text-white"
                  : "text-brand-sand hover:bg-white/10"}`
              }
            >

              <Icon size={20} />

              <span>{name}</span>

            </NavLink>

          ))}

        </nav>

        <button
          onClick={handleLogout}
          className="flex items-center gap-3 px-4 py-3 mt-6 border-t border-white/20 hover:bg-white/10 rounded-lg"
        >
          <LogOut size={20} />
          Logout
        </button>

      </aside>

      <div className="flex-1 min-w-0">

        <header className="bg-brand-sand border-b border-brand-border px-6 py-4 flex justify-between items-center">

          <h2 className="font-semibold text-brand-ink">
            {isAdmin ? "Network Verifier" : "Jugaadly Workspace"}
          </h2>

          <span className="text-sm text-brand-muted">
            {user?.name || user?.email || "Account"}
          </span>

        </header>

        <main className="p-6">
          <Outlet />
        </main>

      </div>

    </div>
  );
}
