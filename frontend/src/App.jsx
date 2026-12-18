
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { Toaster } from "react-hot-toast";
import ProtectedRoute from "./routes/ProtectedRoute";
import DashboardLayout from "./layouts/DashboardLayout";
import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";
import Home from "./pages/marketplace/Home";

function PagePreview({ title }) {
  return (
    <div className="bg-white border border-stone-200 rounded-xl p-8">
      <h1 className="text-3xl font-bold text-green-950">
        {title}
      </h1>
      <p className="text-stone-500 mt-3">
        This module is under development.
      </p>
    </div>
  );
}

export default function App() {

  return (
    <BrowserRouter>

      <Toaster position="top-right" />

      <Routes>

        {/* Public routes */}
        <Route path="/" element={<Home />} />

        <Route path="/login" element={<Login />} />

        <Route path="/register" element={<Register />} />

        <Route path="/admin/login" element={<Login isAdmin />} />


        {/* Common user routes */}
        <Route element={<ProtectedRoute allowedRoles={["USER"]} />}>

          <Route element={<DashboardLayout />}>

            <Route path="/dashboard"
              element={<PagePreview title="Dashboard" />} />

            <Route path="/marketplace"
              element={<PagePreview title="Marketplace" />} />

            <Route path="/marketplace/:id"
              element={<PagePreview title="Material Details" />} />

            <Route path="/list-materials"
              element={<PagePreview title="List Materials" />} />

            <Route path="/my-listings"
              element={<PagePreview title="My Listings" />} />

            <Route path="/my-listings/:id/edit"
              element={<PagePreview title="Edit Listing" />} />

            <Route path="/negotiations"
              element={<PagePreview title="Negotiations" />} />

            <Route path="/negotiations/:requestId"
              element={<PagePreview title="Negotiation Chat" />} />

            <Route path="/exchanges"
              element={<PagePreview title="My Exchanges" />} />

            <Route path="/notifications"
              element={<PagePreview title="Notifications" />} />

            <Route path="/profile"
              element={<PagePreview title="My Profile" />} />

          </Route>

        </Route>


        {/* Admin routes */}
        <Route element={<ProtectedRoute allowedRoles={["ADMIN"]} />}>

          <Route element={<DashboardLayout />}>

            <Route path="/admin"
              element={<PagePreview title="Admin Dashboard" />} />

            <Route path="/admin/flags"
              element={<PagePreview title="Flagged Listings" />} />

            <Route path="/admin/disputes"
              element={<PagePreview title="Disputed Exchanges" />} />

            <Route path="/admin/reports"
              element={<PagePreview title="Circularity Reports" />} />

          </Route>

        </Route>

        <Route path="/unauthorized"
          element={<PagePreview title="Access Denied" />} />

        <Route path="*"
          element={<PagePreview title="404 - Page Not Found" />} />

      </Routes>

    </BrowserRouter>
  );
}
