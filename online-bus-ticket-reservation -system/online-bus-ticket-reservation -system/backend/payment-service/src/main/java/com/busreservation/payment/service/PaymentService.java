// ==========================================================================
// PAYMENT BUSINESS SERVICE
// ==========================================================================
package com.busreservation.payment.service;

import com.busreservation.payment.dto.PaymentRequest;
import com.busreservation.payment.dto.RefundRequest;
import com.busreservation.payment.kafka.PaymentEventProducer;
import com.busreservation.payment.model.Payment;
import com.busreservation.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer eventProducer;

    public PaymentService(PaymentRepository paymentRepository, PaymentEventProducer eventProducer) {
        this.paymentRepository = paymentRepository;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        String txnRef = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        Payment payment = new Payment();
        payment.setTransactionRef(txnRef);
        payment.setBookingId(request.getBookingId());
        payment.setPnrNumber(request.getPnrNumber());
        payment.setPassengerEmail(request.getPassengerEmail().trim().toLowerCase());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod().trim().toUpperCase());
        payment.setStatus("SUCCESS");

        Payment saved = paymentRepository.save(payment);
        LOG.info("[PAYMENT] Processed {} for PNR {} ({})", txnRef, saved.getPnrNumber(), saved.getAmount());
        eventProducer.publishPaymentEvent("PAYMENT_SUCCESS", saved);
        return saved;
    }

    @Transactional
    public Payment processRefund(RefundRequest request) {
        Payment payment = paymentRepository.findByPnrNumber(request.getPnrNumber())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for PNR: " + request.getPnrNumber()));

        String refId = "REF-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        payment.setRefundAmount(request.getRefundAmount());
        payment.setRefundRef(refId);
        payment.setRefundReason(request.getReason());
        payment.setStatus("REFUNDED");
        payment.setRefundedAt(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);
        LOG.info("[PAYMENT] Refunded {} for PNR {} ({})", refId, saved.getPnrNumber(), saved.getRefundAmount());
        eventProducer.publishPaymentEvent("PAYMENT_REFUNDED", saved);
        return saved;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getByPnr(String pnr) {
        return paymentRepository.findByPnrNumber(pnr)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for PNR: " + pnr));
    }

    public List<Payment> getByEmail(String email) {
        return paymentRepository.findByPassengerEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }
}
