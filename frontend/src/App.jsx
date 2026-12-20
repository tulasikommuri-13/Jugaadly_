import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { Toaster } from "react-hot-toast";
import ProtectedRoute from "./routes/ProtectedRoute";
import DashboardLayout from "./layouts/DashboardLayout";
import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";
import Home from "./pages/marketplace/Home";
import Marketplace from "./pages/marketplace/Marketplace";
import ListingDetails from "./pages/marketplace/ListingDetails";
import ListingFormPage from "./pages/workspace/ListingFormPage";
import { RequestDetailsPage, RequestsPage } from "./pages/workspace/RequestsPages";
import ExchangeListPage from "./pages/workspace/ExchangeListPage";
import ReviewsPage from "./pages/workspace/ReviewsPage";
import MyIssuesPage from "./pages/workspace/MyIssuesPage";
import RaiseComplaintPage from "./pages/workspace/RaiseComplaintPage";
import AdminDashboardPage from "./pages/workspace/AdminDashboard";
import MyListingsPage from "./pages/workspace/MyListingsPage";
import ChatPage from "./pages/workspace/ChatPage";
import { AdminDisputesPage, AdminListingsPage, AdminReportsPage } from "./pages/workspace/AdminPages";
import {
  AdminUsersPage,
  BusinessProfilePage,
  DashboardPage,
  ExchangeDetailsPage,
  ProfilePage,
  NotificationsPage,
  UnavailableModulePage,
} from "./pages/workspace/WorkspacePages";

function Page({ title, detail, endpoint }) {
  return <UnavailableModulePage title={title} detail={detail} endpoint={endpoint}/>;
}

export default function App() {
  return <BrowserRouter><Toaster position="top-right"/><Routes>
    <Route path="/" element={<Home/>}/>
    <Route path="/marketplace" element={<Marketplace/>}/>
    <Route path="/marketplace/:id" element={<ListingDetails/>}/>
    <Route path="/login" element={<Login/>}/>
    <Route path="/register" element={<Register/>}/>
    <Route path="/admin/login" element={<Login isAdmin/>}/>
    <Route path="/unauthorized" element={<main className="mx-auto max-w-2xl p-8"><Page title="Access denied" detail="Your account role does not have access to this area."/></main>}/>

    <Route element={<ProtectedRoute allowedRoles={["USER"]}/> }>
      <Route element={<DashboardLayout/>}>
        <Route path="/dashboard" element={<DashboardPage/>}/>
        <Route path="/list-materials" element={<ListingFormPage/>}/>
        <Route path="/my-listings" element={<MyListingsPage/>}/>
        <Route path="/my-listings/:id/edit" element={<ListingFormPage/>}/>
        <Route path="/negotiations" element={<RequestsPage/>}/>
        <Route path="/incoming-requests" element={<RequestsPage incoming/>}/>
        <Route path="/negotiations/:id" element={<RequestDetailsPage/>}/>
        <Route path="/exchanges" element={<ExchangeListPage/>}/>
        <Route path="/exchanges/:id" element={<ExchangeDetailsPage/>}/>
        <Route path="/profile" element={<ProfilePage/>}/>
        <Route path="/business-profile" element={<BusinessProfilePage/>}/>
        <Route path="/notifications" element={<NotificationsPage/>}/>
        <Route path="/chat" element={<ChatPage/>}/>
        <Route path="/chat/:requestId" element={<ChatPage/>}/>
        <Route path="/negotiations/:id/chat" element={<ChatPage/>}/>
        <Route path="/reviews" element={<ReviewsPage/>}/>
        <Route path="/issues" element={<MyIssuesPage/>}/>
        <Route path="/complaints/new" element={<RaiseComplaintPage/>}/>
      </Route>
    </Route>

    <Route element={<ProtectedRoute allowedRoles={["ADMIN"]}/> }>
      <Route element={<DashboardLayout/>}>
        <Route path="/admin" element={<AdminDashboardPage/>}/>
        <Route path="/admin/users" element={<AdminUsersPage/>}/>
        <Route path="/admin/listings" element={<AdminListingsPage/>}/>
        <Route path="/admin/flags" element={<AdminDashboardPage initialTab="flags"/>}/>
        <Route path="/admin/disputes" element={<AdminDashboardPage initialTab="disputes"/>}/>
        <Route path="/admin/exchange-verifications" element={<AdminDisputesPage/>}/>
        <Route path="/admin/reports" element={<AdminReportsPage/>}/>
      </Route>
    </Route>

    <Route path="*" element={<Navigate to="/" replace/>}/>
  </Routes></BrowserRouter>;
}
