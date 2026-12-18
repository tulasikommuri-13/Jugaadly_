
import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { LoaderCircle } from "lucide-react";
import toast from "react-hot-toast";

import AuthLayout from "../../layouts/AuthLayout";
import useAuth from "../../hooks/useAuth";
import { getApiError } from "../../utils/apiError";

export default function Register() {

  const navigate = useNavigate();
  const location = useLocation();
  const { register } = useAuth();

  const [form, setForm] = useState({
    name: "",
    email: "",
    phone: "",
    password: "",
    confirmPassword: "",
  });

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

    if (!form.name.trim()) {
      setError("Please enter your full name.");
      return;
    }

    if (form.password !== form.confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    if (form.password.length < 8) {
      setError("Password must contain at least 8 characters.");
      return;
    }

    setSubmitting(true);

    try {

      const payload = {
        name: form.name.trim(),
        email: form.email.trim(),
        password: form.password,
      };

      if (form.phone.trim()) {
        payload.phone = form.phone.trim();
      }

      await register(payload);

      toast.success("Account created successfully");

      navigate(`/login${location.search}`, { replace: true });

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

  const fields = [
    { name: "name", label: "Full name", type: "text", autoComplete: "name", required: true },
    { name: "email", label: "Email address", type: "email", autoComplete: "email", required: true },
    { name: "phone", label: "Phone number (optional)", type: "tel", autoComplete: "tel", required: false },
    { name: "password", label: "Password", type: "password", autoComplete: "new-password", required: true },
    { name: "confirmPassword", label: "Confirm password", type: "password", autoComplete: "new-password", required: true },
  ];

  return (
    <AuthLayout
      title="Create your account"
      subtitle="Start discovering and exchanging reusable materials."
    >

      <form onSubmit={handleSubmit} className="space-y-4">

        {error && (
          <div role="alert" className="bg-red-50 text-red-700 rounded-lg p-3 text-sm">
            {error}
          </div>
        )}

        {fields.map((field) => (

          <div key={field.name}>

            <label
              htmlFor={field.name}
              className="text-sm font-medium text-brand-ink"
            >
              {field.label}
            </label>

            <input
              id={field.name}
              name={field.name}
              type={field.type}
              value={form[field.name]}
              onChange={handleChange}
              autoComplete={field.autoComplete}
              required={field.required}
              className="w-full mt-2 border border-brand-border-strong rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-brand-action"
            />

          </div>

        ))}

        <button
          type="submit"
          disabled={submitting}
          className="w-full flex items-center justify-center gap-2 bg-brand-action hover:bg-brand-action-hover text-white py-3 rounded-lg font-semibold disabled:opacity-60 transition"
        >

          {submitting && (
            <LoaderCircle className="animate-spin" size={20} />
          )}

          {submitting ? "Creating account..." : "Create account"}

        </button>

      </form>

      <p className="text-center text-sm text-brand-muted mt-6">
        Already have an account?{" "}

        <Link to="/login" className="text-brand-action font-semibold">
          Sign in
        </Link>
      </p>

    </AuthLayout>
  );
}
