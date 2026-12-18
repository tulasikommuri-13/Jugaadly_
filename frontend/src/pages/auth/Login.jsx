
import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Eye, EyeOff, LoaderCircle } from "lucide-react";
import toast from "react-hot-toast";

import AuthLayout from "../../layouts/AuthLayout";
import useAuth from "../../hooks/useAuth";
import { getApiError } from "../../utils/apiError";

export default function Login({ isAdmin = false }) {

  const navigate = useNavigate();
  const location = useLocation();
  const { login, logout } = useAuth();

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
