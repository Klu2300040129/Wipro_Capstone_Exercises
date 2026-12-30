// ==========================================================================
// BOOKING REST CONTROLLER & GLOBAL EXCEPTION HANDLER
// ==========================================================================
package com.busreservation.booking.controller;

import com.busreservation.booking.dto.ApiResponse;
import com.busreservation.booking.dto.BookingRequest;
import com.busreservation.booking.model.Booking;
import com.busreservation.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Seat Selection, Ticket Booking, Cancellation, Refund & History")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(summary = "Book bus tickets, process payment, and generate PNR e-ticket")
    public ResponseEntity<ApiResponse<Booking>> createBooking(@Valid @RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Ticket booked successfully! PNR: " + booking.getPnrNumber(), booking));
    }

    @GetMapping
    @Operation(summary = "List all bookings (Admin/Operator)")
    public ResponseEntity<ApiResponse<List<Booking>>> getAllBookings() {
        return ResponseEntity.ok(ApiResponse.ok("Bookings fetched", bookingService.getAllBookings()));
    }

    @GetMapping("/my")
    @Operation(summary = "Get booking history for the authenticated passenger")
    public ResponseEntity<ApiResponse<List<Booking>>> getMyBookings(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(required = false) String fallbackEmail
    ) {
        String lookup = (email != null && !email.isBlank()) ? email : fallbackEmail;
        if (lookup == null || lookup.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "Passenger email is required"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Booking history fetched", bookingService.getBookingsByEmail(lookup)));
    }

    @GetMapping("/pnr/{pnr}")
    @Operation(summary = "Lookup booking e-ticket by PNR")
    public ResponseEntity<ApiResponse<Booking>> getByPnr(@PathVariable String pnr) {
        return ResponseEntity.ok(ApiResponse.ok("Booking fetched", bookingService.getByPnr(pnr)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking details by ID")
    public ResponseEntity<ApiResponse<Booking>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Booking fetched", bookingService.getById(id)));
    }

    @GetMapping("/schedule/{scheduleId}/booked-seats")
    @Operation(summary = "List currently booked seat numbers for a schedule")
    public ResponseEntity<ApiResponse<List<String>>> getBookedSeats(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(ApiResponse.ok("Booked seats fetched",
                bookingService.getBookedSeatsForSchedule(scheduleId)));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel a ticket, release seats, and trigger refund calculation")
    public ResponseEntity<ApiResponse<Booking>> cancelBooking(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String reason = body != null ? body.get("reason") : "Cancelled by passenger";
        Booking cancelled = bookingService.cancelBooking(id, reason);
        return ResponseEntity.ok(ApiResponse.ok(
                "Booking cancelled. Refund Rs." + cancelled.getRefundAmount() + " initiated.", cancelled));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(404, ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(409, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            errors.put(err.getField(), err.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(new ApiResponse<>(400, "Validation failed", errors));
    }
}
