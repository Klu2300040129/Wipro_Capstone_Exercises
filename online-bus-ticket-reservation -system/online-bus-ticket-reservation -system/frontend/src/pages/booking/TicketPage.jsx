// ==========================================
// E-TICKET VIEW & DOWNLOAD PAGE
// ==========================================
import React, { useEffect, useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import * as bks from "../../services/bookingService.js";
import * as ac from "../../services/apiClient.js";
import * as tc from "../../components/booking/ETicketCard.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";

// Displays a confirmed or cancelled ticket loaded by PNR
export function TicketPage() {
    var params = useParams();
    var pnr = params.pnr;
    var location = useLocation();

    var bookingState = useState(location.state ? location.state.booking : null);
    var booking = bookingState[0];
    var setBooking = bookingState[1];

    var loadState = useState(!booking);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    function loadTicket() {
        if (booking && booking.pnrNumber === pnr) {
            return;
        }
        async function fetchTicket() {
            setLoading(true);
            setErrorMsg("");
            try {
                var res = await bks.fetchBookingByPnr(pnr);
                setBooking(res.data);
            } catch (err) {
                setErrorMsg(ac.extractApiError(err, "Unable to locate ticket for PNR " + pnr));
            } finally {
                setLoading(false);
            }
        }
        fetchTicket();
    }

    useEffect(loadTicket, [pnr]);

    if (loading) {
        return <ls.LoadingSpinner message="Loading e-ticket..." />;
    }

    return (
        <div className="container page-section">
            <div className="no-print page-header">
                <div>
                    <h1 className="page-title">Your E-Ticket</h1>
                    <p className="page-subtitle">Present this PNR while boarding your bus</p>
                </div>
                <Link to="/my-bookings" className="btn btn-secondary">
                    View All Bookings
                </Link>
            </div>

            <eb.ErrorBanner message={errorMsg} />
            <tc.ETicketCard booking={booking} />
        </div>
    );
}
