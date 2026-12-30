// ==========================================
// E-TICKET TEXT DOWNLOAD UTILITY
// ==========================================

// Downloads a clean printable text copy of a confirmed e-ticket
export function downloadTicketFile(booking) {
    if (!booking) {
        return;
    }
    var seatLines = (booking.seats || []).map(formatSeatLine).join("\n");
    var lines = [
        "==========================================",
        "         BUSRESERVE E-TICKET              ",
        "==========================================",
        "PNR Number      : " + (booking.pnrNumber || ""),
        "Booking Status  : " + (booking.bookingStatus || ""),
        "Payment Ref     : " + (booking.paymentReference || ""),
        "Operator        : " + (booking.operatorName || ""),
        "Bus             : " + (booking.busName || "") + " (" + (booking.busNumber || "") + ")",
        "Route           : " + (booking.sourceCity || "") + " -> " + (booking.destinationCity || ""),
        "Travel Date     : " + (booking.travelDate || ""),
        "Departure       : " + (booking.departureTime || ""),
        "Arrival         : " + (booking.arrivalTime || ""),
        "Boarding Point  : " + (booking.boardingPoint || "Main Bus Station"),
        "Dropping Point  : " + (booking.droppingPoint || "Central Stop"),
        "------------------------------------------",
        "PASSENGERS & SEATS",
        seatLines,
        "------------------------------------------",
        "Total Fare      : Rs. " + (booking.totalAmount || 0),
        "Refund Amount   : Rs. " + (booking.refundAmount || 0),
        "=========================================="
    ];
    var blob = new Blob([lines.join("\n")], { type: "text/plain;charset=utf-8" });
    var url = URL.createObjectURL(blob);
    var anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = "BusReserve-" + (booking.pnrNumber || "ticket") + ".txt";
    document.body.appendChild(anchor);
    anchor.click();
    document.body.removeChild(anchor);
    URL.revokeObjectURL(url);
}

// Formats a single passenger seat entry for the ticket file
function formatSeatLine(seat) {
    return "  Seat " + seat.seatNumber + " | " + seat.passengerName + " | Age " + seat.passengerAge + " | " + seat.passengerGender + " | Rs. " + seat.seatFare;
}
