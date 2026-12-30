// ==========================================
// BUS RESULT CARD COMPONENT
// Displays schedule timing, operator, seats left, and fare
// ==========================================
import React from "react";
import { ArrowRight, Clock, MapPin } from "lucide-react";
import * as fc from "../../utils/formatCurrency.js";
import * as fd from "../../utils/formatDate.js";
import * as sb from "../common/StatusBadge.jsx";

// Renders a single bus search result card with Select Seats action
export function BusResultCard(props) {
    var schedule = props.schedule;
    var route = schedule.route || {};
    var dep = String(schedule.departureTime || "").slice(0, 5);
    var arr = String(schedule.arrivalTime || "").slice(0, 5);

    function handleSelectSeats() {
        if (props.onSelect) {
            props.onSelect(schedule);
        }
    }

    return (
        <article className="card bus-card">
            <div>
                <div style={{ display: "flex", alignItems: "center", gap: "8px", marginBottom: "4px" }}>
                    <strong style={{ fontSize: "1.06rem" }}>{schedule.operatorName}</strong>
                    <sb.StatusBadge status={schedule.availableSeats > 0 ? "SCHEDULED" : "CANCELLED"} />
                </div>
                <div style={{ fontSize: "0.86rem", color: "var(--text-secondary)", marginBottom: "6px" }}>
                    {schedule.busName} &bull; {schedule.busType} &bull; {schedule.busNumber}
                </div>
                <div style={{ fontSize: "0.8rem", color: "var(--text-muted)", display: "flex", alignItems: "center", gap: "6px" }}>
                    <MapPin size={13} />
                    <span>{route.sourceCity} &rarr; {route.destinationCity} ({route.distanceKm} km)</span>
                </div>
            </div>

            <div>
                <div className="bus-time-row">
                    <div>
                        <div className="time-value">{dep}</div>
                        <div style={{ fontSize: "0.78rem", color: "var(--text-muted)" }}>{route.sourceCity}</div>
                    </div>
                    <ArrowRight size={18} color="#94a3b8" />
                    <div>
                        <div className="time-value">{arr}</div>
                        <div style={{ fontSize: "0.78rem", color: "var(--text-muted)" }}>{route.destinationCity}</div>
                    </div>
                </div>
                <div style={{ fontSize: "0.78rem", color: "var(--text-secondary)", marginTop: "6px", display: "flex", alignItems: "center", gap: "6px" }}>
                    <Clock size={13} />
                    <span>{fd.formatDuration(route.estimatedDurationMinutes)} &bull; {schedule.travelDate}</span>
                </div>
            </div>

            <div className="fare-col">
                <div className="fare-amount">{fc.formatCurrency(schedule.fare)}</div>
                <div style={{ fontSize: "0.8rem", color: schedule.availableSeats <= 5 ? "var(--brand-danger)" : "var(--brand-success)", fontWeight: 600 }}>
                    {schedule.availableSeats} / {schedule.totalSeats} seats left
                </div>
                <button
                    type="button"
                    className="btn btn-primary btn-sm"
                    disabled={schedule.availableSeats <= 0}
                    onClick={handleSelectSeats}
                >
                    Select Seats
                </button>
            </div>
        </article>
    );
}
