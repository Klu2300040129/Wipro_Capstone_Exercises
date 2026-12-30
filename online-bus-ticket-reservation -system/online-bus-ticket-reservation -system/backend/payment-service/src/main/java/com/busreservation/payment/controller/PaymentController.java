// ==========================================================================
// PAYMENT REST CONTROLLER & GLOBAL EXCEPTION HANDLER
// ==========================================================================
package com.busreservation.payment.controller;

import com.busreservation.payment.dto.ApiResponse;
import com.busreservation.payment.dto.PaymentRequest;
import com.busreservation.payment.dto.RefundRequest;
import com.busreservation.payment.model.Payment;
import com.busreservation.payment.service.PaymentService;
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

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Ticket Payment Processing & Refunds")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/process")
    @Operation(summary = "Process an online payment for a booking")
    public ResponseEntity<ApiResponse<Payment>> process(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Payment successful", paymentService.processPayment(request)));
    }

    @PostMapping("/refund")
    @Operation(summary = "Process refund for a cancelled booking")
    public ResponseEntity<ApiResponse<Payment>> refund(@Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Refund processed", paymentService.processRefund(request)));
    }

    @GetMapping
    @Operation(summary = "List all payment records")
    public ResponseEntity<ApiResponse<List<Payment>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok("Payments fetched", paymentService.getAllPayments()));
    }

    @GetMapping("/pnr/{pnr}")
    @Operation(summary = "Get payment record by booking PNR")
    public ResponseEntity<ApiResponse<Payment>> getByPnr(@PathVariable String pnr) {
        return ResponseEntity.ok(ApiResponse.ok("Payment fetched", paymentService.getByPnr(pnr)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get payments for current passenger")
    public ResponseEntity<ApiResponse<List<Payment>>> getMine(
            @RequestHeader(value = "X-User-Email", required = false) String email,
            @RequestParam(required = false) String fallbackEmail
    ) {
        String lookup = (email != null && !email.isBlank()) ? email : fallbackEmail;
        if (lookup == null || lookup.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "Email is required"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Payments fetched", paymentService.getByEmail(lookup)));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(404, ex.getMessage()));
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
