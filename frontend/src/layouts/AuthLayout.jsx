
import { Link } from "react-router-dom";
import { ArrowLeft } from "lucide-react";

import logo from "../assets/jugaadly-logo.png";
import brandIcon from "../assets/jugaadly-icon.png";

export default function AuthLayout({
  title,
  subtitle,
  children,
}) {
  return (
    <div className="min-h-screen grid lg:grid-cols-2 bg-brand-page">

      {/* Brand panel */}
      <div className="hidden lg:flex flex-col justify-center bg-brand-sand px-14 py-12">

        <Link to="/">
          <img
            src={logo}
            alt="Jugaadly - Buy, Sell, Reuse"
            className="w-full max-w-xl object-contain"
          />
        </Link>

        <div className="max-w-lg mx-auto">

          <h1 className="text-5xl font-bold leading-tight text-brand-ink">
            Don't Waste It.
            <br />
            <span className="text-brand-action">
              Jugaad It.
            </span>
          </h1>

          <p className="text-lg text-brand-muted mt-6 leading-relaxed">
            Discover surplus materials, negotiate exchanges,
            and give reusable resources a second life.
          </p>

        </div>

      </div>

      {/* Authentication form */}
      <div className="flex items-center justify-center p-6 sm:p-12">

        <div className="w-full max-w-md">

          <Link
            to="/"
            className="flex items-center gap-2 text-sm text-brand-action mb-8"
          >
            <ArrowLeft size={16} />
            Back to home
          </Link>

          <div className="bg-brand-surface border border-brand-border rounded-2xl p-6 sm:p-8 shadow-sm">

            <div className="flex items-center gap-3 mb-6">

              <img
                src={brandIcon}
                alt="Jugaadly"
                className="w-12 h-12 rounded-xl"
              />

              <span className="text-xl font-bold tracking-wider text-brand-ink">
                JUGAADLY
              </span>

            </div>

            <h2 className="text-3xl font-bold text-brand-ink">
              {title}
            </h2>

            <p className="text-brand-muted mt-2 mb-8">
              {subtitle}
            </p>

            {children}

          </div>

        </div>

      </div>

    </div>
  );
}
