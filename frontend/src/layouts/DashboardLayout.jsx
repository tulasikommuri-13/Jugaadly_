import { Outlet } from "react-router-dom";
import MarketplaceHeader from "../components/common/MarketplaceHeader";
import ReviewPrompt from "../components/ReviewPrompt";

export default function DashboardLayout() {
  return <div className="min-h-screen bg-brand-page text-brand-ink">
    <MarketplaceHeader/>
    <ReviewPrompt/>
    <main className="mx-auto min-h-[70vh] w-full max-w-7xl px-5 py-8 md:px-8 md:py-10">
      <Outlet/>
    </main>
    <footer className="border-t border-brand-border bg-brand-sand px-5 py-6 text-center text-xs text-brand-muted">
      Jugaadly · Don't Waste It. Jugaad It.
    </footer>
  </div>;
}
