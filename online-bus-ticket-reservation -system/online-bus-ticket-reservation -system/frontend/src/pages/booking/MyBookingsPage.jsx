// ==========================================
// MY BOOKINGS HISTORY & CANCELLATION PAGE
// ==========================================
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import * as bks from "../../services/bookingService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as sb from "../../components/common/StatusBadge.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";
import * as fc from "../../utils/formatCurrency.js";

// Lists passenger booking history with e-ticket viewing and cancellation/refund
export function MyBookingsPage() {
    var auth = ctx.useAuth();

    var listState = useState([]);
    var bookings = listState[0];
    var setBookings = listState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    var msgState = useState("");
    var successMsg = msgState[0];
    var setSuccessMsg = msgState[1];

    async function loadBookings() {
        setLoading(true);
        setErrorMsg("");
        try {
            var res = await bks.fetchMyBookings(auth.user ? auth.user.email : "");
            setBookings(res.data || []);
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Unable to fetch booking history."));
        } finally {
            setLoading(false);
        }
    }

    function triggerLoad() {
        loadBookings();
    }

    useEffect(triggerLoad, []);

    async function handleCancel(booking) {
        var confirmed = window.confirm(
            "Cancel ticket " + booking.pnrNumber + " (" + booking.sourceCity + " -> " + booking.destinationCity + ")? Refund will be calculated automatically."
        );
        if (!confirmed) {
            return;
        }
        setErrorMsg("");
        setSuccessMsg("");
        try {
            var res = await bks.cancelBooking(booking.id, "Cancelled by passenger from dashboard");
            setSuccessMsg(res.message || "Booking cancelled and refund initiated.");
            loadBookings();
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Cancellation failed."));
        }
    }

    function renderBookingRow(booking) {
        var seatNumbers = (booking.seats || []).map(function getSeatNum(s) {
            return s.seatNumber;
        }).join(", ");

        function handleCancelClick() {
            handleCancel(booking);
        }

        return (
            <tr key={booking.id}>
                <td><strong>{booking.pnrNumber}</strong></td>
                <td>{booking.sourceCity} &rarr; {booking.destinationCity}</td>
                <td>{booking.busName}</td>
                <td>{booking.travelDate} ({booking.departureTime})</td>
                <td>{seatNumbers}</td>
                <td>{fc.formatCurrency(booking.totalAmount)}</td>
                <td><sb.StatusBadge status={booking.bookingStatus} /></td>
                <td>
                    <div style={{ display: "flex", gap: "6px", flexWrap: "wrap" }}>
                        <Link
                            to={"/ticket/" + booking.pnrNumber}
                            state={{ booking: booking }}
                            className="btn btn-secondary btn-sm"
                        >
                            E-Ticket
                        </Link>
                        {booking.bookingStatus === "CONFIRMED" ? (
                            <button type="button" className="btn btn-danger btn-sm" onClick={handleCancelClick}>
                                Cancel
                            </button>
                        ) : null}
                    </div>
                </td>
            </tr>
        );
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">My Bookings</h1>
                    <p className="page-subtitle">View confirmed e-tickets, download receipts, or cancel reservations</p>
                </div>
                <Link to="/" className="btn btn-primary">Book New Ticket</Link>
            </div>

            {successMsg ? <div className="banner-success">{successMsg}</div> : null}
            <eb.ErrorBanner message={errorMsg} />

            {loading ? (
                <ls.LoadingSpinner message="Loading your booking history..." />
            ) : bookings.length === 0 ? (
                <div className="card empty-state">
                    <h3>No bookings yet</h3>
                    <p style={{ margin: "8px 0 16px" }}>Search for buses from Vijayawada to Hyderabad to book your first ticket.</p>
                    <Link to="/" className="btn btn-primary">Search Buses</Link>
                </div>
            ) : (
                <div className="card data-table-wrap">
                    <table className="data-table">
                        <thead>
                            <tr>
                                <th>PNR</th>
                                <th>Route</th>
                                <th>Bus</th>
                                <th>Journey</th>
                                <th>Seats</th>
                                <th>Fare</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>{bookings.map(renderBookingRow)}</tbody>
                    </table>
                </div>
            )}
        </div>
    );
}
