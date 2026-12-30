// ==========================================================================
// PAYMENT SERVICE UNIT TESTS (JUnit 5 + Mockito)
// ==========================================================================
package com.busreservation.payment;

import com.busreservation.payment.dto.PaymentRequest;
import com.busreservation.payment.dto.RefundRequest;
import com.busreservation.payment.kafka.PaymentEventProducer;
import com.busreservation.payment.model.Payment;
import com.busreservation.payment.repository.PaymentRepository;
import com.busreservation.payment.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentEventProducer eventProducer;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void processPaymentCreatesSuccessRecord() {
        PaymentRequest req = new PaymentRequest();
        req.setBookingId(1L);
        req.setPnrNumber("PNR12345678");
        req.setPassengerEmail("ravi@example.com");
        req.setAmount(new BigDecimal("1150.00"));
        req.setPaymentMethod("UPI");

        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment saved = paymentService.processPayment(req);
        assertEquals("SUCCESS", saved.getStatus());
        assertTrue(saved.getTransactionRef().startsWith("TXN-"));
        verify(eventProducer, times(1)).publishPaymentEvent("PAYMENT_SUCCESS", saved);
    }

    @Test
    void processRefundUpdatesStatusToRefunded() {
        Payment existing = new Payment();
        existing.setPnrNumber("PNR12345678");
        existing.setTransactionRef("TXN-ABC");
        existing.setStatus("SUCCESS");

        RefundRequest req = new RefundRequest();
        req.setPnrNumber("PNR12345678");
        req.setRefundAmount(new BigDecimal("900.00"));
        req.setReason("Cancelled");

        when(paymentRepository.findByPnrNumber("PNR12345678")).thenReturn(Optional.of(existing));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment refunded = paymentService.processRefund(req);
        assertEquals("REFUNDED", refunded.getStatus());
        assertEquals(new BigDecimal("900.00"), refunded.getRefundAmount());
        assertTrue(refunded.getRefundRef().startsWith("REF-"));
        verify(eventProducer, times(1)).publishPaymentEvent("PAYMENT_REFUNDED", refunded);
    }
}
