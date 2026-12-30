// ==========================================
// APPLICATION ROOT & ROUTE REGISTRY
// ==========================================
import React from "react";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import * as ctx from "./context/authContext.jsx";
import * as hd from "./components/layout/Header.jsx";
import * as ft from "./components/layout/Footer.jsx";
import * as pr from "./components/layout/ProtectedRoute.jsx";
import * as hp from "./pages/home/HomePage.jsx";
import * as lp from "./pages/auth/LoginPage.jsx";
import * as rp from "./pages/auth/RegisterPage.jsx";
import * as sr from "./pages/search/SearchResultsPage.jsx";
import * as ss from "./pages/booking/SeatSelectionPage.jsx";
import * as tp from "./pages/booking/TicketPage.jsx";
import * as mb from "./pages/booking/MyBookingsPage.jsx";
import * as pp from "./pages/profile/ProfilePage.jsx";
import * as np from "./pages/notifications/NotificationsPage.jsx";
import * as od from "./pages/operator/OperatorDashboardPage.jsx";
import * as ad from "./pages/admin/AdminDashboardPage.jsx";

// Top-level application component defining public and RBAC-protected routes
export function App() {
    return (
        <ctx.AuthProvider>
            <BrowserRouter>
                <div className="app-shell">
                    <hd.Header />
                    <main className="main-content">
                        <Routes>
                            <Route path="/" element={<hp.HomePage />} />
                            <Route path="/search" element={<sr.SearchResultsPage />} />
                            <Route path="/login" element={<lp.LoginPage />} />
                            <Route path="/register" element={<rp.RegisterPage />} />
                            <Route path="/booking/:scheduleId" element={<ss.SeatSelectionPage />} />
                            <Route path="/ticket/:pnr" element={<tp.TicketPage />} />
                            <Route
                                path="/my-bookings"
                                element={
                                    <pr.ProtectedRoute>
                                        <mb.MyBookingsPage />
                                    </pr.ProtectedRoute>
                                }
                            />
                            <Route
                                path="/profile"
                                element={
                                    <pr.ProtectedRoute>
                                        <pp.ProfilePage />
                                    </pr.ProtectedRoute>
                                }
                            />
                            <Route
                                path="/notifications"
                                element={
                                    <pr.ProtectedRoute>
                                        <np.NotificationsPage />
                                    </pr.ProtectedRoute>
                                }
                            />
                            <Route
                                path="/operator"
                                element={
                                    <pr.ProtectedRoute allowedRoles={["OPERATOR", "ADMIN"]}>
                                        <od.OperatorDashboardPage />
                                    </pr.ProtectedRoute>
                                }
                            />
                            <Route
                                path="/admin"
                                element={
                                    <pr.ProtectedRoute allowedRoles={["ADMIN"]}>
                                        <ad.AdminDashboardPage />
                                    </pr.ProtectedRoute>
                                }
                            />
                        </Routes>
                    </main>
                    <ft.Footer />
                </div>
            </BrowserRouter>
        </ctx.AuthProvider>
    );
}

export default App;
