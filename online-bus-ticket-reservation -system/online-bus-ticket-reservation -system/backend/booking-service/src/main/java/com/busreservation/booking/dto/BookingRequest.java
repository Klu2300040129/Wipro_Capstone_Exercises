// ==========================================================================
// BOOKING REQUEST DTO
// ==========================================================================
package com.busreservation.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class BookingRequest {

    private Long passengerId;

    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    @NotBlank(message = "Passenger email is required")
    @Email(message = "Email must be valid")
    private String passengerEmail;

    @NotBlank(message = "Passenger phone is required")
    private String passengerPhone;

    @NotNull(message = "Schedule ID is required")
    private Long scheduleId;

    @NotNull(message = "Bus ID is required")
    private Long busId;

    private String busName;
    private String busNumber;
    private String operatorName;

    @NotBlank(message = "Source city is required")
    private String sourceCity;

    @NotBlank(message = "Destination city is required")
    private String destinationCity;

    @NotNull(message = "Travel date is required")
    private LocalDate travelDate;

    private String departureTime;
    private String arrivalTime;
    private String boardingPoint;
    private String droppingPoint;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    @NotEmpty(message = "At least one seat must be selected")
    @Valid
    private List<SeatSelection> seats;

    public static class SeatSelection {
        @NotBlank(message = "Seat number is required")
        private String seatNumber;

        @NotBlank(message = "Traveller name is required")
        private String passengerName;

        @NotNull(message = "Age is required")
        @Min(value = 1, message = "Age must be at least 1")
        @Max(value = 120, message = "Age must be valid")
        private Integer passengerAge;

        @NotBlank(message = "Gender is required")
        private String passengerGender;

        @NotNull(message = "Seat fare is required")
        @Positive(message = "Seat fare must be positive")
        private BigDecimal seatFare;

        public String getSeatNumber() { return seatNumber; }
        public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
        public String getPassengerName() { return passengerName; }
        public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
        public Integer getPassengerAge() { return passengerAge; }
        public void setPassengerAge(Integer passengerAge) { this.passengerAge = passengerAge; }
        public String getPassengerGender() { return passengerGender; }
        public void setPassengerGender(String passengerGender) { this.passengerGender = passengerGender; }
        public BigDecimal getSeatFare() { return seatFare; }
        public void setSeatFare(BigDecimal seatFare) { this.seatFare = seatFare; }
    }

    public Long getPassengerId() { return passengerId; }
    public void setPassengerId(Long passengerId) { this.passengerId = passengerId; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }
    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }
    public Long getScheduleId() { return scheduleId; }
    public void setScheduleId(Long scheduleId) { this.scheduleId = scheduleId; }
    public Long getBusId() { return busId; }
    public void setBusId(Long busId) { this.busId = busId; }
    public String getBusName() { return busName; }
    public void setBusName(String busName) { this.busName = busName; }
    public String getBusNumber() { return busNumber; }
    public void setBusNumber(String busNumber) { this.busNumber = busNumber; }
    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }
    public String getSourceCity() { return sourceCity; }
    public void setSourceCity(String sourceCity) { this.sourceCity = sourceCity; }
    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }
    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    public String getBoardingPoint() { return boardingPoint; }
    public void setBoardingPoint(String boardingPoint) { this.boardingPoint = boardingPoint; }
    public String getDroppingPoint() { return droppingPoint; }
    public void setDroppingPoint(String droppingPoint) { this.droppingPoint = droppingPoint; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public List<SeatSelection> getSeats() { return seats; }
    public void setSeats(List<SeatSelection> seats) { this.seats = seats; }
}
