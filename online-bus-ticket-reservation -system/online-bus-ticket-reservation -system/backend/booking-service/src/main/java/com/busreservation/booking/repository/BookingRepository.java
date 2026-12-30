// ==========================================================================
// BOOKING REPOSITORY
// ==========================================================================
package com.busreservation.booking.repository;

import com.busreservation.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnrNumber(String pnrNumber);

    List<Booking> findByPassengerEmailIgnoreCaseOrderByBookedAtDesc(String passengerEmail);

    List<Booking> findAllByOrderByBookedAtDesc();

    // Return all currently booked seat numbers for a schedule (excluding cancelled tickets)
    @Query("SELECT bs.seatNumber FROM BookingSeat bs "
         + "WHERE bs.booking.scheduleId = :scheduleId "
         + "AND bs.booking.bookingStatus <> 'CANCELLED'")
    List<String> findBookedSeatNumbersByScheduleId(@Param("scheduleId") Long scheduleId);
}
