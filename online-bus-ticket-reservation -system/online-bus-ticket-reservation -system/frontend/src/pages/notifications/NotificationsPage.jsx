// ==========================================
// NOTIFICATIONS PAGE (Kafka Event Log)
// ==========================================
import React, { useEffect, useState } from "react";
import * as ps from "../../services/passengerService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as sb from "../../components/common/StatusBadge.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";

// Displays real-time booking, payment, and cancellation alerts
export function NotificationsPage() {
    var auth = ctx.useAuth();

    var listState = useState([]);
    var notifications = listState[0];
    var setNotifications = listState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    async function loadNotifications() {
        setLoading(true);
        setErrorMsg("");
        try {
            var res = auth.role === "ADMIN"
                ? await ps.fetchAllNotifications()
                : await ps.fetchMyNotifications(auth.user ? auth.user.email : "");
            setNotifications(res.data || []);
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Unable to load notifications."));
        } finally {
            setLoading(false);
        }
    }

    function triggerLoad() {
        loadNotifications();
    }

    useEffect(triggerLoad, []);

    function renderNotificationCard(item) {
        return (
            <div key={item.id} className="card" style={{ padding: "18px" }}>
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: "8px", marginBottom: "6px" }}>
                    <strong>{item.subject}</strong>
                    <div style={{ display: "flex", gap: "6px" }}>
                        <span className="status-badge badge-info">{item.topic}</span>
                        <sb.StatusBadge status={item.status} />
                    </div>
                </div>
                <p style={{ color: "var(--text-secondary)", fontSize: "0.9rem" }}>{item.message}</p>
                <div style={{ marginTop: "8px", fontSize: "0.78rem", color: "var(--text-muted)" }}>
                    Recipient: {item.recipientEmail} &bull; Ref: {item.referenceId || "N/A"} &bull; {item.createdAt}
                </div>
            </div>
        );
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">Notifications &amp; Event Log</h1>
                    <p className="page-subtitle">Booking confirmations, payment receipts, and cancellation alerts</p>
                </div>
                <button type="button" className="btn btn-secondary btn-sm" onClick={triggerLoad}>
                    Refresh
                </button>
            </div>

            <eb.ErrorBanner message={errorMsg} />

            {loading ? (
                <ls.LoadingSpinner message="Fetching alerts..." />
            ) : notifications.length === 0 ? (
                <div className="card empty-state">
                    <h3>No notifications yet</h3>
                    <p style={{ marginTop: "6px" }}>Book or cancel a ticket to see live event notifications here.</p>
                </div>
            ) : (
                <div className="bus-list">{notifications.map(renderNotificationCard)}</div>
            )}
        </div>
    );
}
