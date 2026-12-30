// ==========================================
// E-TICKET CARD COMPONENT
// Printable and downloadable confirmed bus reservation ticket
// ==========================================
import React from "react";
import { Download, Printer, Bus } from "lucide-react";
import * as fc from "../../utils/formatCurrency.js";
import * as dt from "../../utils/downloadTicket.js";
import * as sb from "../common/StatusBadge.jsx";

// Renders a printable e-ticket summary card with download action
export function ETicketCard(props) {
    var booking = props.booking;
    if (!booking) {
        return null;
    }

    function handleDownload() {
        dt.downloadTicketFile(booking);
    }

    function handlePrint() {
        window.print();
    }

    function renderSeatRow(seat) {
        return (
            <tr key={seat.seatNumber}>
                <td><strong>{seat.seatNumber}</strong></td>
                <td>{seat.passengerName}</td>
                <td>{seat.passengerAge}</td>
                <td>{seat.passengerGender}</td>
                <td>{fc.formatCurrency(seat.seatFare)}</td>
            </tr>
        );
    }

    return (
        <div className="card ticket-sheet">
            <div className="ticket-banner">
                <div>
                    <div style={{ display: "flex", alignItems: "center", gap: "8px", opacity: 0.9, fontSize: "0.82rem" }}>
                        <Bus size={16} />
                        <span>BUSRESERVE OFFICIAL E-TICKET</span>
                    </div>
                    <h2 style={{ fontSize: "1.6rem", marginTop: "4px" }}>
                        {booking.sourceCity} &rarr; {booking.destinationCity}
                    </h2>
                    <div style={{ fontSize: "0.88rem", opacity: 0.92 }}>
                        {booking.operatorName} &bull; {booking.busName} ({booking.busNumber})
                    </div>
                </div>
                <div style={{ textAlign: "right" }}>
                    <div style={{ fontSize: "0.75rem", opacity: 0.8 }}>PNR NUMBER</div>
                    <div style={{ fontSize: "1.35rem", fontWeight: 800, letterSpacing: "0.06em" }}>
                        {booking.pnrNumber}
                    </div>
                    <div style={{ marginTop: "6px" }}>
                        <sb.StatusBadge status={booking.bookingStatus} />
                    </div>
                </div>
            </div>

            <div className="ticket-body">
                <div className="ticket-info-grid">
                    <div>
                        <div className="ticket-label">Travel Date</div>
                        <div className="ticket-value">{booking.travelDate}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Departure</div>
                        <div className="ticket-value">{booking.departureTime}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Arrival</div>
                        <div className="ticket-value">{booking.arrivalTime}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Payment Ref</div>
                        <div className="ticket-value">{booking.paymentReference || "PAID"}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Boarding Point</div>
                        <div className="ticket-value">{booking.boardingPoint || "Main Bus Station"}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Dropping Point</div>
                        <div className="ticket-value">{booking.droppingPoint || "Central Stop"}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Contact</div>
                        <div className="ticket-value">{booking.passengerEmail}</div>
                    </div>
                    <div>
                        <div className="ticket-label">Total Fare</div>
                        <div className="ticket-value" style={{ color: "var(--brand-primary)" }}>
                            {fc.formatCurrency(booking.totalAmount)}
                        </div>
                    </div>
                </div>

                <h4 style={{ fontSize: "0.86rem", textTransform: "uppercase", marginBottom: "10px", color: "var(--text-secondary)" }}>
                    Passenger &amp; Seat Details
                </h4>
                <div className="data-table-wrap">
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>Seat</th>
                                <th>Passenger Name</th>
                                <th>Age</th>
                                <th>Gender</th>
                                <th>Fare</th>
                            </tr>
                        </thead>
                        <tbody>
                            {(booking.seats || []).map(renderSeatRow)}
                        </tbody>
                    </table>
                </div>

                {booking.bookingStatus === "CANCELLED" ? (
                    <div className="banner-error" style={{ marginTop: "18px", marginBottom: 0 }}>
                        <span>
                            Cancelled: {booking.cancellationReason || "By passenger"} &bull; Refund Initiated:{" "}
                            <strong>{fc.formatCurrency(booking.refundAmount)}</strong>
                        </span>
                    </div>
                ) : null}

                <div className="no-print" style={{ display: "flex", gap: "10px", marginTop: "22px", flexWrap: "wrap" }}>
                    <button type="button" className="btn btn-primary" onClick={handleDownload}>
                        <Download size={16} />
                        Download E-Ticket
                    </button>
                    <button type="button" className="btn btn-secondary" onClick={handlePrint}>
                        <Printer size={16} />
                        Print Ticket
                    </button>
                </div>
            </div>
        </div>
    );
}
