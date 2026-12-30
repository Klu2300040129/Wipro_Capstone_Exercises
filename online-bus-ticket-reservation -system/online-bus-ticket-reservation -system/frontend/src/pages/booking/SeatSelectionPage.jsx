// ==========================================
// SEAT SELECTION & CHECKOUT PAGE
// Integrates RouteService, BusService, and BookingService end-to-end
// ==========================================
import React, { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import * as rs from "../../services/routeService.js";
import * as bs from "../../services/busService.js";
import * as bks from "../../services/bookingService.js";
import * as ac from "../../services/apiClient.js";
import * as ctx from "../../context/authContext.jsx";
import * as slg from "../../components/bus/SeatLayoutGrid.jsx";
import * as ls from "../../components/common/LoadingSpinner.jsx";
import * as eb from "../../components/common/ErrorBanner.jsx";
import * as fc from "../../utils/formatCurrency.js";

// Generates fallback seat list if BusService is unreachable
function buildFallbackSeats(totalSeats, busType) {
    var list = [];
    var isSleeper = String(busType || "").toUpperCase().indexOf("SLEEPER") !== -1
        && String(busType || "").toUpperCase().indexOf("SEMI") === -1;
    var count = Number(totalSeats || 30);
    if (isSleeper) {
        var half = Math.floor(count / 2);
        for (var i = 1; i <= half; i++) {
            list.push({ seatNumber: "L" + String(i).padStart(2, "0"), deck: "LOWER", priceMultiplier: 1 });
        }
        for (var j = 1; j <= count - half; j++) {
            list.push({ seatNumber: "U" + String(j).padStart(2, "0"), deck: "UPPER", priceMultiplier: 0.95 });
        }
    } else {
        var cols = ["A", "B", "C", "D"];
        var made = 0;
        var row = 1;
        while (made < count) {
            for (var c = 0; c < cols.length && made < count; c++) {
                list.push({ seatNumber: row + cols[c], deck: "LOWER", priceMultiplier: 1 });
                made++;
            }
            row++;
        }
    }
    return list;
}

// Allows passenger to pick seats, boarding/dropping points, enter traveller details, and pay
export function SeatSelectionPage() {
    var params = useParams();
    var scheduleId = params.scheduleId;
    var location = useLocation();
    var navigate = useNavigate();
    var auth = ctx.useAuth();

    var schedState = useState(location.state ? location.state.schedule : null);
    var schedule = schedState[0];
    var setSchedule = schedState[1];

    var seatsState = useState([]);
    var seats = seatsState[0];
    var setSeats = seatsState[1];

    var bookedState = useState({});
    var bookedSet = bookedState[0];
    var setBookedSet = bookedState[1];

    var selectedState = useState([]);
    var selectedSeats = selectedState[0];
    var setSelectedSeats = selectedState[1];

    var boardingState = useState("");
    var boardingPoint = boardingState[0];
    var setBoardingPoint = boardingState[1];

    var droppingState = useState("");
    var droppingPoint = droppingState[0];
    var setDroppingPoint = droppingState[1];

    var payMethodState = useState("UPI");
    var paymentMethod = payMethodState[0];
    var setPaymentMethod = payMethodState[1];

    var phoneState = useState(auth.user && auth.user.phone ? auth.user.phone : "9876543212");
    var contactPhone = phoneState[0];
    var setContactPhone = phoneState[1];

    var loadState = useState(true);
    var loading = loadState[0];
    var setLoading = loadState[1];

    var submitState = useState(false);
    var submitting = submitState[0];
    var setSubmitting = submitState[1];

    var errState = useState("");
    var errorMsg = errState[0];
    var setErrorMsg = errState[1];

    function loadDetails() {
        var cancelled = false;
        async function fetchAll() {
            setLoading(true);
            setErrorMsg("");
            try {
                var schedData = schedule;
                if (!schedData) {
                    var schedRes = await rs.fetchScheduleById(scheduleId);
                    schedData = schedRes.data;
                    if (!cancelled) {
                        setSchedule(schedData);
                    }
                }
                var routeStops = schedData.route && schedData.route.stops ? schedData.route.stops : [];
                var bPoints = routeStops.filter(isBoardingStop);
                var dPoints = routeStops.filter(isDroppingStop);
                if (!cancelled) {
                    setBoardingPoint(bPoints.length > 0 ? bPoints[0].stopName : schedData.route.sourceCity + " Bus Stand");
                    setDroppingPoint(dPoints.length > 0 ? dPoints[0].stopName : schedData.route.destinationCity + " Central");
                }

                // Fetch live seat layout from BusService (fallback cleanly if unavailable)
                try {
                    var busRes = await bs.fetchBusById(schedData.busId);
                    if (!cancelled && busRes.data && busRes.data.seats && busRes.data.seats.length > 0) {
                        setSeats(busRes.data.seats);
                    } else if (!cancelled) {
                        setSeats(buildFallbackSeats(schedData.totalSeats, schedData.busType));
                    }
                } catch (busErr) {
                    if (!cancelled) {
                        setSeats(buildFallbackSeats(schedData.totalSeats, schedData.busType));
                    }
                }

                // Fetch booked seats for this schedule
                try {
                    var bookedRes = await bks.fetchBookedSeats(scheduleId);
                    var map = {};
                    var list = bookedRes.data || [];
                    for (var i = 0; i < list.length; i++) {
                        map[list[i]] = true;
                    }
                    if (!cancelled) {
                        setBookedSet(map);
                    }
                } catch (bkErr) {
                    console.warn("[BOOKING] Unable to load booked seats:", bkErr);
                }
            } catch (err) {
                if (!cancelled) {
                    setErrorMsg(ac.extractApiError(err, "Unable to load schedule details."));
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }
        fetchAll();
        function cleanup() {
            cancelled = true;
        }
        return cleanup;
    }

    useEffect(loadDetails, [scheduleId]);

    function isBoardingStop(stop) {
        return stop.stopType === "BOARDING";
    }

    function isDroppingStop(stop) {
        return stop.stopType === "DROPPING";
    }

    function handleToggleSeat(seat, fare) {
        var existsIndex = -1;
        for (var i = 0; i < selectedSeats.length; i++) {
            if (selectedSeats[i].seatNumber === seat.seatNumber) {
                existsIndex = i;
                break;
            }
        }
        if (existsIndex >= 0) {
            var removed = selectedSeats.filter(function keepOther(item) {
                return item.seatNumber !== seat.seatNumber;
            });
            setSelectedSeats(removed);
            return;
        }
        if (selectedSeats.length >= 6) {
            setErrorMsg("You can book a maximum of 6 seats per ticket.");
            return;
        }
        setErrorMsg("");
        var next = selectedSeats.concat([{
            seatNumber: seat.seatNumber,
            seatFare: fare,
            passengerName: auth.user ? auth.user.fullName : "",
            passengerAge: 28,
            passengerGender: "MALE"
        }]);
        setSelectedSeats(next);
    }

    function updatePassengerField(seatNumber, field, value) {
        var next = selectedSeats.map(function updateItem(item) {
            if (item.seatNumber !== seatNumber) {
                return item;
            }
            var copy = Object.assign({}, item);
            copy[field] = value;
            return copy;
        });
        setSelectedSeats(next);
    }

    function computeTotalFare() {
        var sum = 0;
        for (var i = 0; i < selectedSeats.length; i++) {
            sum += Number(selectedSeats[i].seatFare || 0);
        }
        return sum;
    }

    async function handleConfirmBooking(event) {
        event.preventDefault();
        if (!auth.isAuthenticated) {
            navigate("/login", { state: { from: "/booking/" + scheduleId } });
            return;
        }
        if (selectedSeats.length === 0) {
            setErrorMsg("Please select at least one seat.");
            return;
        }
        for (var i = 0; i < selectedSeats.length; i++) {
            if (!selectedSeats[i].passengerName.trim()) {
                setErrorMsg("Enter passenger name for seat " + selectedSeats[i].seatNumber);
                return;
            }
        }
        setSubmitting(true);
        setErrorMsg("");
        try {
            var payload = {
                passengerId: auth.user.id,
                passengerName: auth.user.fullName,
                passengerEmail: auth.user.email,
                passengerPhone: contactPhone,
                scheduleId: schedule.id,
                busId: schedule.busId,
                busName: schedule.busName,
                busNumber: schedule.busNumber,
                operatorName: schedule.operatorName,
                sourceCity: schedule.route.sourceCity,
                destinationCity: schedule.route.destinationCity,
                travelDate: schedule.travelDate,
                departureTime: String(schedule.departureTime).slice(0, 5),
                arrivalTime: String(schedule.arrivalTime).slice(0, 5),
                boardingPoint: boardingPoint,
                droppingPoint: droppingPoint,
                paymentMethod: paymentMethod,
                seats: selectedSeats
            };
            var res = await bks.createBooking(payload);
            var booking = res.data;
            navigate("/ticket/" + booking.pnrNumber, { state: { booking: booking } });
        } catch (err) {
            setErrorMsg(ac.extractApiError(err, "Booking failed. Please verify seats and try again."));
        } finally {
            setSubmitting(false);
        }
    }

    function renderSelectedPassengerRow(seat) {
        function handleNameChange(event) {
            updatePassengerField(seat.seatNumber, "passengerName", event.target.value);
        }
        function handleAgeChange(event) {
            updatePassengerField(seat.seatNumber, "passengerAge", Number(event.target.value));
        }
        function handleGenderChange(event) {
            updatePassengerField(seat.seatNumber, "passengerGender", event.target.value);
        }

        return (
            <div key={seat.seatNumber} className="deck-card" style={{ marginBottom: "10px", padding: "12px" }}>
                <div style={{ display: "flex", justifyContent: "space-between", marginBottom: "8px", fontSize: "0.86rem" }}>
                    <strong>Seat {seat.seatNumber}</strong>
                    <strong style={{ color: "var(--brand-primary)" }}>{fc.formatCurrency(seat.seatFare)}</strong>
                </div>
                <div style={{ display: "grid", gridTemplateColumns: "1.6fr 0.7fr 1fr", gap: "8px" }}>
                    <input
                        className="field-input"
                        placeholder="Passenger Name"
                        value={seat.passengerName}
                        onChange={handleNameChange}
                        required
                    />
                    <input
                        type="number"
                        min="1"
                        max="120"
                        className="field-input"
                        value={seat.passengerAge}
                        onChange={handleAgeChange}
                        required
                    />
                    <select className="field-input" value={seat.passengerGender} onChange={handleGenderChange}>
                        <option value="MALE">Male</option>
                        <option value="FEMALE">Female</option>
                        <option value="OTHER">Other</option>
                    </select>
                </div>
            </div>
        );
    }

    if (loading) {
        return <ls.LoadingSpinner message="Loading live seat layout..." />;
    }

    if (!schedule) {
        return (
            <div className="container page-section">
                <eb.ErrorBanner message={errorMsg || "Schedule not found."} />
            </div>
        );
    }

    var stops = schedule.route && schedule.route.stops ? schedule.route.stops : [];
    var boardingOptions = stops.filter(isBoardingStop);
    var droppingOptions = stops.filter(isDroppingStop);

    function renderStopOption(stop) {
        return <option key={stop.id || stop.stopName} value={stop.stopName}>{stop.stopName}</option>;
    }

    function handleBoardingChange(event) {
        setBoardingPoint(event.target.value);
    }

    function handleDroppingChange(event) {
        setDroppingPoint(event.target.value);
    }

    function handlePhoneChange(event) {
        setContactPhone(event.target.value);
    }

    function handlePayMethodChange(event) {
        setPaymentMethod(event.target.value);
    }

    function handleDismissError() {
        setErrorMsg("");
    }

    return (
        <div className="container page-section">
            <div className="page-header">
                <div>
                    <h1 className="page-title">
                        {schedule.route.sourceCity} &rarr; {schedule.route.destinationCity}
                    </h1>
                    <p className="page-subtitle">
                        {schedule.operatorName} &bull; {schedule.busName} ({schedule.busType}) &bull; {schedule.travelDate} &bull;{" "}
                        {String(schedule.departureTime).slice(0, 5)} - {String(schedule.arrivalTime).slice(0, 5)}
                    </p>
                </div>
            </div>

            <eb.ErrorBanner message={errorMsg} onDismiss={handleDismissError} />

            <div className="booking-grid">
                <div className="card" style={{ padding: "22px" }}>
                    <h3 style={{ fontSize: "1.05rem", fontWeight: 700, marginBottom: "14px" }}>
                        1. Choose Your Seats (Max 6)
                    </h3>
                    <slg.SeatLayoutGrid
                        seats={seats}
                        bookedSet={bookedSet}
                        selectedSeats={selectedSeats}
                        baseFare={schedule.fare}
                        onToggleSeat={handleToggleSeat}
                    />
                </div>

                <form className="card" style={{ padding: "22px" }} onSubmit={handleConfirmBooking}>
                    <h3 style={{ fontSize: "1.05rem", fontWeight: 700, marginBottom: "14px" }}>
                        2. Traveller Details &amp; Payment
                    </h3>

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px", marginBottom: "14px" }}>
                        <div className="field-group">
                            <label htmlFor="boarding-select">Boarding Point</label>
                            <select id="boarding-select" className="field-input" value={boardingPoint} onChange={handleBoardingChange}>
                                {boardingOptions.length > 0
                                    ? boardingOptions.map(renderStopOption)
                                    : <option value={boardingPoint}>{boardingPoint}</option>}
                            </select>
                        </div>
                        <div className="field-group">
                            <label htmlFor="dropping-select">Dropping Point</label>
                            <select id="dropping-select" className="field-input" value={droppingPoint} onChange={handleDroppingChange}>
                                {droppingOptions.length > 0
                                    ? droppingOptions.map(renderStopOption)
                                    : <option value={droppingPoint}>{droppingPoint}</option>}
                            </select>
                        </div>
                    </div>

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "12px", marginBottom: "16px" }}>
                        <div className="field-group">
                            <label htmlFor="contact-phone">Contact Phone</label>
                            <input
                                id="contact-phone"
                                className="field-input"
                                value={contactPhone}
                                onChange={handlePhoneChange}
                                required
                            />
                        </div>
                        <div className="field-group">
                            <label htmlFor="payment-method">Payment Method</label>
                            <select id="payment-method" className="field-input" value={paymentMethod} onChange={handlePayMethodChange}>
                                <option value="UPI">UPI (GPay / PhonePe)</option>
                                <option value="CARD">Credit / Debit Card</option>
                                <option value="NET_BANKING">Net Banking</option>
                                <option value="WALLET">Digital Wallet</option>
                            </select>
                        </div>
                    </div>

                    {selectedSeats.length === 0 ? (
                        <div className="deck-card" style={{ textAlign: "center", color: "var(--text-muted)", fontSize: "0.88rem" }}>
                            Select one or more seats on the left to enter passenger details.
                        </div>
                    ) : (
                        selectedSeats.map(renderSelectedPassengerRow)
                    )}

                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", margin: "18px 0 14px", paddingTop: "14px", borderTop: "1px solid var(--border-light)" }}>
                        <div>
                            <div style={{ fontSize: "0.82rem", color: "var(--text-muted)" }}>
                                Total ({selectedSeats.length} seat{selectedSeats.length === 1 ? "" : "s"})
                            </div>
                            <div style={{ fontSize: "1.55rem", fontWeight: 800, color: "var(--brand-primary)" }}>
                                {fc.formatCurrency(computeTotalFare())}
                            </div>
                        </div>
                        <button type="submit" className="btn btn-primary" disabled={submitting || selectedSeats.length === 0}>
                            {submitting ? "Processing Payment..." : auth.isAuthenticated ? "Pay & Book Ticket" : "Login to Pay"}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
}
