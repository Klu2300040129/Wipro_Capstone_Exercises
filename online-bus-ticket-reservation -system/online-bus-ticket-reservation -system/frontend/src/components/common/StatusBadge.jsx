// ==========================================
// STATUS BADGE COMPONENT (Data-Driven Lookup)
// ==========================================
import React from "react";

var STATUS_CLASS_MAP = {
    CONFIRMED: "badge-success",
    SUCCESS: "badge-success",
    PAID: "badge-success",
    DELIVERED: "badge-success",
    SCHEDULED: "badge-info",
    REFUNDED: "badge-warning",
    PENDING: "badge-warning",
    CANCELLED: "badge-danger",
    FAILED: "badge-danger"
};

// Renders a color-coded status pill for bookings, payments, and schedules
export function StatusBadge(props) {
    var label = String(props.status || "UNKNOWN").toUpperCase();
    var variant = STATUS_CLASS_MAP[label] || "badge-info";
    return <span className={"status-badge " + variant}>{label}</span>;
}
