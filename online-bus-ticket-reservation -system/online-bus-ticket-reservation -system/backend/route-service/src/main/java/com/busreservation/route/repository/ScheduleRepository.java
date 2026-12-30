// ==========================================================================
// SCHEDULE REPOSITORY
// Custom JPQL search across cities, date, and seat availability
// ==========================================================================
package com.busreservation.route.repository;

import com.busreservation.route.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s "
         + "WHERE LOWER(s.route.sourceCity) LIKE LOWER(CONCAT('%', :source, '%')) "
         + "AND LOWER(s.route.destinationCity) LIKE LOWER(CONCAT('%', :destination, '%')) "
         + "AND s.travelDate = :travelDate "
         + "AND s.status = 'SCHEDULED' "
         + "ORDER BY s.departureTime ASC")
    List<Schedule> searchSchedules(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("travelDate") LocalDate travelDate
    );

    @Query("SELECT s FROM Schedule s "
         + "WHERE LOWER(s.route.sourceCity) LIKE LOWER(CONCAT('%', :source, '%')) "
         + "AND LOWER(s.route.destinationCity) LIKE LOWER(CONCAT('%', :destination, '%')) "
         + "AND s.status = 'SCHEDULED' "
         + "ORDER BY s.travelDate ASC, s.departureTime ASC")
    List<Schedule> searchSchedulesByCities(
            @Param("source") String source,
            @Param("destination") String destination
    );

    List<Schedule> findByRouteIdAndTravelDate(Long routeId, LocalDate travelDate);
}
