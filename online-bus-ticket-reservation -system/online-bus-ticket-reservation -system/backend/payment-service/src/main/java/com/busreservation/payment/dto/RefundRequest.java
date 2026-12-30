// ==========================================================================
// REFUND REQUEST DTO
// ==========================================================================
package com.busreservation.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public class RefundRequest {

    @NotBlank(message = "PNR number is required")
    private String pnrNumber;

    @NotNull(message = "Refund amount is required")
    @PositiveOrZero(message = "Refund amount cannot be negative")
    private BigDecimal refundAmount;

    private String reason;

    public String getPnrNumber() { return pnrNumber; }
    public void setPnrNumber(String pnrNumber) { this.pnrNumber = pnrNumber; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
