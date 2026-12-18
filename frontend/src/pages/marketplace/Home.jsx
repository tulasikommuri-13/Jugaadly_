
import { useEffect, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";

import {
  ArrowRight,
  ArrowUpRight,
  TreePine,
  Layers,
  Package,
  Shirt,
  Armchair,
  Wrench,
  Boxes,
  Building2,
  CalendarDays,
  Box,
  MessageSquare,
  ClipboardCheck,
  PackagePlus,
  Search,
} from "lucide-react";

import brandIcon from "../../assets/jugaadly-icon.png";
import logo from "../../assets/jugaadly-logo.png";
import useAuth from "../../hooks/useAuth";
import { listingApi } from "../../api/listingApi";
import { getApiError } from "../../utils/apiError";
import MarketplaceHeader from "../../components/common/MarketplaceHeader";

const categoryIcons = [TreePine, Layers, Boxes, Package, Building2, Armchair, Wrench, CalendarDays, Shirt, Box];

const steps = [
  {
    title: "List or discover",
    description:
      "Publish surplus reusable materials or find suitable materials from other users.",
    icon: Search,
  },
  {
    title: "Request and negotiate",
    description:
      "Request quantities and negotiate offers through our real-time conversation workspace.",
    icon: MessageSquare,
  },
  {
    title: "Schedule and exchange",
    description:
      "Agree on terms, reserve materials and coordinate collection.",
    icon: CalendarDays,
  },
  {
    title: "Confirm handover",
    description:
      "Both participants confirm actual quantities for accountable material reuse.",
    icon: ClipboardCheck,
  },
];

export default function Home() {

  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [categoryError, setCategoryError] = useState("");

  useEffect(() => {
    listingApi.categories()
      .then(setCategories)
      .catch((error) => setCategoryError(getApiError(error)));
  }, []);

  useEffect(() => {
    const resumeCategory = params.get("resumeCategory");
    if (isAuthenticated && resumeCategory) {
      navigate(`/marketplace?categoryId=${encodeURIComponent(resumeCategory)}`, { replace: true });
    }
  }, [isAuthenticated, navigate, params]);

  const chooseCategory = (id) => {
    if (isAuthenticated) {
      navigate(`/marketplace?categoryId=${id}`);
      return;
    }
    navigate(`/login?resumeCategory=${encodeURIComponent(id)}`);
  };

  const dashboardPath = "/marketplace";

  return (

    <div className="min-h-screen bg-brand-page text-brand-ink">

      <MarketplaceHeader/>


      {/* Hero section */}

      <section className="bg-brand-sand">

        <div className="max-w-7xl mx-auto grid lg:grid-cols-2 gap-10 items-center px-6 md:px-8 py-20 lg:py-28">

          <div>

            <p className="text-brand-action font-semibold tracking-widest uppercase text-sm mb-5">
              A marketplace for reusable materials
            </p>

            <h2 className="text-5xl md:text-6xl lg:text-7xl font-bold leading-tight">

              Don't Waste It.
              <br />

              <span className="text-brand-action">
                Jugaad It.
              </span>

            </h2>

            <p className="mt-6 max-w-xl text-lg leading-relaxed text-brand-muted">

              Connect with businesses and communities to discover,
              negotiate and exchange reusable surplus materials.

            </p>

            <div className="flex flex-wrap gap-4 mt-9">

              <Link
                to="/marketplace"
                className="flex items-center gap-3 bg-brand-action hover:bg-brand-action-hover text-white px-6 py-4 rounded-xl font-semibold transition"
              >
                Explore materials
                <ArrowRight size={20} />
              </Link>

              <Link
                to="/list-materials"
                className="flex items-center gap-2 border-2 border-brand-ink hover:bg-brand-ink hover:text-white px-6 py-4 rounded-xl font-semibold transition"
              >
                <PackagePlus size={20} />
                List materials
              </Link>

            </div>

          </div>

          <div className="hidden lg:flex items-center justify-center">

            <img
              src={logo}
              alt="Jugaadly - Buy, Sell, Reuse"
              className="brand-wordmark"
            />

          </div>

        </div>

      </section>


      {/* Material categories */}

      <section
        id="materials"
        className="max-w-7xl mx-auto px-6 md:px-8 py-20 scroll-mt-24"
      >

        <div className="flex flex-wrap justify-between items-end gap-4 mb-10">

          <div>

            <h2 className="text-3xl md:text-4xl font-bold">
              Explore by category
            </h2>

            <p className="text-brand-muted mt-3">
              Find reusable materials for your next project.
            </p>

          </div>

          <Link
            to="/marketplace"
            className="flex items-center gap-2 text-brand-action font-semibold"
          >
            View marketplace
            <ArrowRight size={18} />
          </Link>

        </div>

        {categoryError ? (
          <p role="status" className="rounded-xl border border-brand-border bg-white p-5 text-sm text-brand-muted">
            Material categories are temporarily unavailable. {categoryError}
          </p>
        ) : categories.length === 0 ? (
          <p role="status" className="rounded-xl border border-brand-border bg-white p-5 text-sm text-brand-muted">
            Loading categories from the marketplace…
          </p>
        ) : <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">

          {categories.map(({ id, name }, index) => {
            const Icon = categoryIcons[index % categoryIcons.length];
            return (

            <button
              key={id}
              type="button"
              onClick={() => chooseCategory(id)}
              className="group bg-brand-surface border border-brand-border rounded-2xl p-5 text-left hover:border-brand-action hover:shadow-md transition"
            >

              <div className="w-14 h-14 rounded-xl bg-brand-sand flex items-center justify-center mb-5">

                <Icon size={28} className="text-brand-action" />

              </div>

              <div className="flex justify-between items-center gap-2">

                <h3 className="font-semibold leading-snug">
                  {name}
                </h3>

                <ArrowUpRight
                  size={16}
                  className="shrink-0 text-brand-muted group-hover:text-brand-action"
                />

              </div>

            </button>

          );})}

        </div>}

      </section>


      {/* Workflow */}

      <section
        id="how-it-works"
        className="bg-brand-sand py-20 scroll-mt-24"
      >

        <div className="max-w-7xl mx-auto px-6 md:px-8">

          <div className="text-center mb-12">

            <h2 className="text-3xl md:text-4xl font-bold">
              How Jugaadly works
            </h2>

            <p className="text-brand-muted mt-3">
              From surplus materials to verified exchanges.
            </p>

          </div>

          <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-6">

            {steps.map(({ title, description, icon: Icon }) => (

              <article
                key={title}
                className="bg-brand-surface border border-brand-border p-6 rounded-2xl"
              >

                <div className="w-12 h-12 bg-brand-orange/10 text-brand-action rounded-xl flex items-center justify-center mb-5">

                  <Icon size={26} />

                </div>

                <h3 className="font-bold text-lg mb-3">
                  {title}
                </h3>

                <p className="text-brand-muted text-sm leading-relaxed">
                  {description}
                </p>

              </article>

            ))}

          </div>

        </div>

      </section>


      {/* Call to action */}

      <section className="bg-brand-ink text-white py-16">

        <div className="max-w-7xl mx-auto px-6 md:px-8 flex flex-wrap items-center justify-between gap-8">

          <div>

            <h2 className="text-3xl font-bold">
              Give surplus materials a second life.
            </h2>

            <p className="text-brand-sand mt-3">
              Join a community committed to responsible material reuse.
            </p>

          </div>

          <Link
            to={isAuthenticated ? dashboardPath : "/register"}
            className="bg-brand-action hover:bg-brand-action-hover text-white px-7 py-4 rounded-xl font-semibold"
          >
            {isAuthenticated ? "Browse materials" : "Join Jugaadly"}
          </Link>

        </div>

      </section>


      {/* Footer */}

      <footer className="bg-brand-page border-t border-brand-border">

        <div className="max-w-7xl mx-auto px-6 md:px-8 py-8 flex flex-wrap justify-between items-center gap-6">

          <div className="flex items-center gap-3">

            <img
              src={brandIcon}
              alt="Jugaadly"
              className="brand-icon rounded-lg"
            />

            <div>

              <p className="font-bold tracking-wider">
                JUGAADLY
              </p>

              <p className="text-brand-muted text-xs">
                Buy · Sell · Reuse
              </p>

            </div>

          </div>

          <p className="text-sm text-brand-muted">
            Supporting SDG 12 and SDG 9
          </p>

          <Link
            to="/admin/login"
            className="text-sm text-brand-muted hover:text-brand-action"
          >
            Admin portal
          </Link>

        </div>

      </footer>

    </div>
  );
}
