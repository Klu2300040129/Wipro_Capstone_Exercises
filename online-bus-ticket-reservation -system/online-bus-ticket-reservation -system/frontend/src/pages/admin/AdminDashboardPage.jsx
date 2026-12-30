// ==========================================
// ADMIN OVERVIEW DASHBOARD PAGE (RBAC: ADMIN)
// ==========================================
import React, { useEffect, useState } from "react";
import * as as from "../../services/authService.js";
import * as bks from "../../services/bookingService.js";
import * as bs from "../../services/busService.js";
import * as rs from "../../services/routeService.js";
import * as ac from "../../services/apiClient.js";
import * as sb from "../../components/common/StatusBadge.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";
import * as fc from "../../utils/formatCurrency.js";

// Aggregates live system metrics, users, and recent bookings for administrators
export function AdminDashboardPage() {
    var usersState = useState([]);
    var users = usersState[0];
    var setUsers = usersState[1];

    var bookingsState = useState([]);
    var bookings = bookingsState[0];
    var setBookings = bookingsState[1];

    var busesState = useState([]);
    var buses = busesState[0];
    var setBuses = busesState[1];

    var routesState = useState([]);
    var routes = routesState[0];
    var setRoutes = routesState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    async function loadMetrics() {
        setLoading(true);
        setErrorMsg("");
        try {
            var uRes = await as.fetchAllUsers();
            var bkRes = await bks.fetchAllBookings();
            var busRes = await bs.fetchBuses({ size: 50 });
            var rtRes = await rs.fetchRoutes();
            setUsers(uRes.data || []);
            setBookings(bkRes.data || []);
            setBuses(busRes.data && busRes.data.content ? busRes.data.content : []);
            setRoutes(rtRes.data || []);
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Unable to load admin analytics."));
        } finally {
            setLoading(false);
        }
    }

    function triggerLoad() {
        loadMetrics();
    }

    useEffect(triggerLoad, []);

    function computeRevenue() {
        var total = 0;
        for (var i = 0; i < bookings.length; i++) {
            if (bookings[i].bookingStatus === "CONFIRMED") {
                total += Number(bookings[i].totalAmount || 0);
            }
        }
        return total;
    }

    function renderUserRow(user) {
        return (
            <tr key={user.id}>
                <td>{user.fullName}</td>
                <td>{user.email}</td>
                <td><span className="status-badge badge-info">{user.role}</span></td>
                <td>{user.phone || "-"}</td>
            </tr>
        );
    }

    function renderBookingRow(bk) {
        return (
            <tr key={bk.id}>
                <td><strong>{bk.pnrNumber}</strong></td>
                <td>{bk.passengerEmail}</td>
                <td>{bk.sourceCity} &rarr; {bk.destinationCity}</td>
                <td>{fc.formatCurrency(bk.totalAmount)}</td>
                <td><sb.StatusBadge status={bk.bookingStatus} /></td>
            </tr>
        );
    }

    if (loading) {
        return <ls.LoadingSpinner message="Loading admin analytics..." />;
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Admin Control Center</h1>
                    <p className="page-subtitle">Real-time overview across Auth, Fleet, Route &amp; Booking microservices</p>
                </div>
            </div>

            <eb.ErrorBanner message={errorMsg} />

            <div className="stats-grid">
                <div className="card stat-card">
                    <div className="stat-label">Registered Users</div>
                    <div className="stat-value">{users.length}</div>
                </div>
                <div className="card stat-card">
                    <div className="stat-label">Active Buses</div>
                    <div className="stat-value">{buses.length}</div>
                </div>
                <div className="card stat-card">
                    <div className="stat-label">Configured Routes</div>
                    <div className="stat-value">{routes.length}</div>
                </div>
                <div className="card stat-card">
                    <div className="stat-label">Confirmed Revenue</div>
                    <div className="stat-value" style={{ color: "var(--brand-primary)" }}>
                        {fc.formatCurrency(computeRevenue())}
                    </div>
                </div>
            </div>

            <div className="booking-grid">
                <div className="card data-table-wrap">
                    <div style={{ padding: "14px 16px", fontWeight: 700 }}>All Bookings ({bookings.length})</div>
                    <table className="data-table">
                        <thead>
                            <tr><th>PNR</th><th>Passenger</th><th>Route</th><th>Amount</th><th>Status</th></tr>
                        </thead>
                        <tbody>{bookings.slice(0, 12).map(renderBookingRow)}</tbody>
                    </table>
                </div>

                <div className="card data-table-wrap">
                    <div style={{ padding: "14px 16px", fontWeight: 700 }}>Users ({users.length})</div>
                    <table className="data-table">
                        <thead>
                            <tr><th>Name</th><th>Email</th><th>Role</th><th>Phone</th></tr>
                        </thead>
                        <tbody>{users.map(renderUserRow)}</tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}
