// ==========================================
// INTERACTIVE SEAT LAYOUT GRID COMPONENT
// Separates Lower and Upper decks and disables booked seats
// ==========================================
import React from "react";
import * as fc from "../../utils/formatCurrency.js";

// Renders interactive seat buttons for selecting up to 6 seats
export function SeatLayoutGrid(props) {
    var seats = props.seats || [];
    var bookedSet = props.bookedSet || {};
    var selectedSeats = props.selectedSeats || [];
    var baseFare = Number(props.baseFare || 0);

    var lowerSeats = seats.filter(isLowerDeck);
    var upperSeats = seats.filter(isUpperDeck);

    function isLowerDeck(seat) {
        return seat.deck !== "UPPER";
    }

    function isUpperDeck(seat) {
        return seat.deck === "UPPER";
    }

    function isSeatSelected(seatNumber) {
        for (var i = 0; i < selectedSeats.length; i++) {
            if (selectedSeats[i].seatNumber === seatNumber) {
                return true;
            }
        }
        return false;
    }

    function computeSeatFare(seat) {
        var mult = Number(seat.priceMultiplier || 1);
        return Math.round(baseFare * mult);
    }

    function renderSeatButton(seat) {
        var isBooked = Boolean(bookedSet[seat.seatNumber]);
        var isSelected = isSeatSelected(seat.seatNumber);
        var fare = computeSeatFare(seat);
        var className = "seat-btn";
        if (isBooked) {
            className += " booked";
        } else if (isSelected) {
            className += " selected";
        }

        function handleSeatClick() {
            if (!isBooked && props.onToggleSeat) {
                props.onToggleSeat(seat, fare);
            }
        }

        return (
            <button
                key={seat.seatNumber}
                type="button"
                className={className}
                disabled={isBooked}
                onClick={handleSeatClick}
                title={seat.seatNumber + " - " + fc.formatCurrency(fare)}
            >
                <span>{seat.seatNumber}</span>
                <span className="seat-price-tag">{fc.formatCurrency(fare)}</span>
            </button>
        );
    }

    return (
        <div>
            <div className="seat-legend">
                <span className="legend-item">
                    <span className="legend-box" style={{ background: "#ffffff" }} />
                    Available
                </span>
                <span className="legend-item">
                    <span className="legend-box" style={{ background: "var(--brand-primary)", borderColor: "var(--brand-primary-dark)" }} />
                    Selected
                </span>
                <span className="legend-item">
                    <span className="legend-box" style={{ background: "#e2e8f0" }} />
                    Booked
                </span>
            </div>

            {lowerSeats.length > 0 ? (
                <div className="deck-card">
                    <div className="deck-title">Lower Deck ({lowerSeats.length} seats)</div>
                    <div className="seat-grid">{lowerSeats.map(renderSeatButton)}</div>
                </div>
            ) : null}

            {upperSeats.length > 0 ? (
                <div className="deck-card">
                    <div className="deck-title">Upper Deck ({upperSeats.length} berths)</div>
                    <div className="seat-grid">{upperSeats.map(renderSeatButton)}</div>
                </div>
            ) : null}
        </div>
    );
}
