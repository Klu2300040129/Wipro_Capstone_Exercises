// ==========================================
// BOOKING, PASSENGER & NOTIFICATION API SERVICES
// ==========================================
import * as ac from "./apiClient.js";

export async function fetchBookedSeats(scheduleId) {
    var response = await ac.getApiClient().get("/bookings/schedule/" + scheduleId + "/booked-seats");
    return response.data;
}

export async function createBooking(payload) {
    var response = await ac.getApiClient().post("/bookings", payload);
    return response.data;
}

export async function fetchMyBookings(fallbackEmail) {
    var response = await ac.getApiClient().get("/bookings/my", {
        params: { fallbackEmail: fallbackEmail }
    });
    return response.data;
}

export async function fetchAllBookings() {
    var response = await ac.getApiClient().get("/bookings");
    return response.data;
}

export async function fetchBookingByPnr(pnr) {
    var response = await ac.getApiClient().get("/bookings/pnr/" + pnr);
    return response.data;
}

export async function cancelBooking(bookingId, reason) {
    var response = await ac.getApiClient().put("/bookings/" + bookingId + "/cancel", {
        reason: reason
    });
    return response.data;
}
