
import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Eye, EyeOff, LoaderCircle } from "lucide-react";
import { GoogleLogin } from "@react-oauth/google";
import toast from "react-hot-toast";

import AuthLayout from "../../layouts/AuthLayout";
import useAuth from "../../hooks/useAuth";
import { getApiError } from "../../utils/apiError";

export default function Login({ isAdmin = false }) {

  const navigate = useNavigate();
  const location = useLocation();
  const { login, googleLogin, logout } = useAuth();

  const [form, setForm] = useState({
    email: "",
    password: "",
  });

  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {

    e.preventDefault();
    setError("");
    setSubmitting(true);

    try {

      const profile = await login({
        email: form.email.trim(),
        password: form.password,
      });

      const expectedRole = isAdmin ? "ADMIN" : "USER";

      if (profile.role !== expectedRole) {
        logout();

        setError(
          isAdmin
            ? "This account does not have admin access."
            : "Please use the appropriate login portal."
        );

        return;
      }

      toast.success("Login successful");

      navigate(isAdmin ? "/admin" : (location.state?.from || `/${location.search}`), {
        replace: true,
      });

    } catch (err) {

      setError(
        err.isAxiosError
          ? getApiError(err)
          : err.message
      );

    } finally {
      setSubmitting(false);
    }
  };

  const handleGoogleSuccess = async (credentialResponse) => {
    if (!credentialResponse.credential) {
      setError("Google did not return a valid sign-in credential. Please try again.");
      return;
    }

    setError("");
    setSubmitting(true);

    try {
      const profile = await googleLogin(credentialResponse.credential);

      if (profile.role !== "USER") {
        logout();
        setError("Please use the appropriate login portal.");
        return;
      }

      toast.success("Login successful");
      navigate(location.state?.from || `/${location.search}`, { replace: true });
    } catch (err) {
      setError(err.isAxiosError ? getApiError(err) : err.message);
    } finally {
      setSubmitting(false);
    }
  };

  const inputStyle =
    "w-full border border-brand-border-strong rounded-lg px-4 py-3 mt-2 focus:outline-none focus:ring-2 focus:ring-brand-action";

  return (
    <AuthLayout
      title={isAdmin ? "Admin Login" : "Welcome back"}
      subtitle={
        isAdmin
          ? "Sign in to the network verifier portal."
          : "Sign in to continue to Jugaadly."
      }
    >

      <form onSubmit={handleSubmit} className="space-y-5">

        {error && (
          <div role="alert" className="bg-red-50 text-red-700 p-3 rounded-lg text-sm">
            {error}
          </div>
        )}

        <div>

          <label htmlFor="email" className="text-sm font-medium text-brand-ink">
            Email address
          </label>

          <input
            id="email"
            type="email"
            name="email"
            value={form.email}
            onChange={handleChange}
            placeholder="you@example.com"
            autoComplete="email"
            required
            className={inputStyle}
          />

        </div>

        <div>

          <label htmlFor="password" className="text-sm font-medium text-brand-ink">
            Password
          </label>

          <div className="relative">

            <input
              id="password"
              type={showPassword ? "text" : "password"}
              name="password"
              value={form.password}
              onChange={handleChange}
              placeholder="Enter your password"
              autoComplete="current-password"
              required
              className={`${inputStyle} pr-12`}
            />

            <button
              type="button"
              aria-label={showPassword ? "Hide password" : "Show password"}
              onClick={() => setShowPassword(!showPassword)}
              className="absolute right-3 top-6 text-brand-muted"
            >
              {showPassword
                ? <EyeOff size={20} />
                : <Eye size={20} />}
            </button>

          </div>

        </div>

        <button
          type="submit"
          disabled={submitting}
          className="w-full flex justify-center items-center gap-2 bg-brand-action hover:bg-brand-action-hover text-white py-3 rounded-lg font-semibold disabled:opacity-60 transition"
        >
          {submitting && (
            <LoaderCircle className="animate-spin" size={20} />
          )}

          {submitting ? "Signing in..." : "Sign in"}

        </button>

      </form>

      {!isAdmin && import.meta.env.VITE_GOOGLE_CLIENT_ID && (
        <>
          <div className="my-5 flex items-center gap-3 text-xs text-brand-muted" aria-hidden="true">
            <span className="h-px flex-1 bg-brand-border" />
            <span>OR</span>
            <span className="h-px flex-1 bg-brand-border" />
          </div>

          <div className={`flex justify-center ${submitting ? "pointer-events-none opacity-60" : ""}`}>
            <GoogleLogin
              onSuccess={handleGoogleSuccess}
              onError={() => setError("Google sign-in could not start. Please try again.")}
              onNonOAuthError={(googleError) => {
                setError(googleError.type === "popup_closed"
                  ? "Google sign-in was cancelled. You can try again."
                  : "Google sign-in could not be completed. Please try again.");
              }}
              text="continue_with"
              shape="rectangular"
              theme="outline"
              size="large"
              width="360"
            />
          </div>
          {submitting && (
            <p role="status" className="mt-3 flex items-center justify-center gap-2 text-sm text-brand-muted">
              <LoaderCircle className="animate-spin" size={16} />
              Signing in with Google...
            </p>
          )}
        </>
      )}

      {!isAdmin && (
        <p className="text-center text-sm text-brand-muted mt-6">
          New to Jugaadly?{" "}

          <Link to={`/register${location.search}`} className="text-brand-action font-semibold">
            Create an account
          </Link>
        </p>
      )}

    </AuthLayout>
  );
}
